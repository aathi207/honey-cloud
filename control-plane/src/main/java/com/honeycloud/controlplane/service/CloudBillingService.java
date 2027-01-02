package com.honeycloud.controlplane.service;

import com.honeycloud.controlplane.entity.*;
import com.honeycloud.controlplane.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudBillingService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final DigitalOceanService digitaloceanService;
    private final InstanceRepository instanceRepository;

    @Transactional
    public User registerUser(String email, String fullName, String passwordHash) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(passwordHash);
        user = userRepository.save(user);

        Wallet wallet = new Wallet();
        wallet.setUserId(user.getId());
        wallet.setBalancePaise(0L);
        walletRepository.save(wallet);

        return user;
    }

    @Transactional
    public Wallet topUpWallet(UUID userId, long amountPaise, String referenceId) {
        if (amountPaise <= 0) throw new IllegalArgumentException("Amount must be positive");

        Wallet wallet = walletRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalancePaise(wallet.getBalancePaise() + amountPaise);
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setUserId(userId);
        tx.setAmountPaise(amountPaise);
        tx.setType("TOPUP");
        tx.setReferenceId(referenceId);
        transactionRepository.save(tx);

        return wallet;
    }

    @Transactional
    public Instance launchInstance(UUID userId, String name, String planCode, long hourlyRatePaise) {
        Wallet wallet = walletRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalancePaise() < hourlyRatePaise) {
            throw new RuntimeException("Insufficient wallet balance to launch instance");
        }

        wallet.setBalancePaise(wallet.getBalancePaise() - hourlyRatePaise);
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletRepository.save(wallet);

        Instance instance = new Instance();
        instance.setUserId(userId);
        instance.setName(name);
        instance.setPlanCode(planCode);
        instance.setHourlyRatePaise(hourlyRatePaise);
        instance.setStatus("provisioning");
        Long dropletId = digitaloceanService.createDroplet(name, planCode);
        instance.setProviderDropletId(dropletId);
        instance = instanceRepository.save(instance);

        WalletTransaction tx = new WalletTransaction();
        tx.setUserId(userId);
        tx.setAmountPaise(-hourlyRatePaise);
        tx.setType("USAGE_CHARGE");
        tx.setReferenceId("instance:" + instance.getId());
        transactionRepository.save(tx);
        return instance;
    }

    @Transactional
    public void billOrAutoStopInstance(UUID instanceId) {
        Instance instance = instanceRepository.findById(instanceId).orElse(null);
        if (instance == null || !"running".equals(instance.getStatus())) {
            return;
        }

        Wallet wallet = walletRepository.findByIdForUpdate(instance.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        long rate = instance.getHourlyRatePaise();

        if (wallet.getBalancePaise() < rate) {
            instance.setStatus("stopped");
            instanceRepository.save(instance);
            System.out.println("[AUTO-STOP] Instance " + instance.getName() + " stopped due to low balance.");
            return;
        }

        wallet.setBalancePaise(wallet.getBalancePaise() - rate);
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setUserId(instance.getUserId());
        tx.setAmountPaise(-rate);
        tx.setType("USAGE_CHARGE");
        tx.setReferenceId("hourly-meter:" + instance.getId());
        transactionRepository.save(tx);

        System.out.println("[METERED] Charged " + rate + " paise for instance " + instance.getName());
    }
@Transactional
    public void markProvisionedInstancesRunning() {
        for (Instance inst : instanceRepository.findByStatus("provisioning")) {
            String publicIp = digitaloceanService.fetchPublicIpv4(inst.getProviderDropletId());
            if (publicIp != null) {
                inst.setStatus("running");
                inst.setIpAddress(publicIp);
                instanceRepository.save(inst);
                System.out.println("[PROVISIONED] Instance " + inst.getName() + " is now RUNNING at " + publicIp);
            }
        }
    }
    @Transactional
    public Instance stopInstance(UUID instanceId) {
        Instance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Instance not found"));

        if (!"running".equals(instance.getStatus())) {
            throw new RuntimeException("Only running instances can be stopped");
        }

        instance.setStatus("stopped");
        return instanceRepository.save(instance);
    }

    @Transactional
    public Instance startInstance(UUID instanceId) {
        Instance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Instance not found"));

        if (!"stopped".equals(instance.getStatus())) {
            throw new RuntimeException("Only stopped instances can be started");
        }

        Wallet wallet = walletRepository.findByIdForUpdate(instance.getUserId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        long rate = instance.getHourlyRatePaise();
        if (wallet.getBalancePaise() < rate) {
            throw new RuntimeException("Insufficient wallet balance to start instance");
        }

        wallet.setBalancePaise(wallet.getBalancePaise() - rate);
        wallet.setUpdatedAt(OffsetDateTime.now());
        walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setUserId(instance.getUserId());
        tx.setAmountPaise(-rate);
        tx.setType("USAGE_CHARGE");
        tx.setReferenceId("restart:" + instance.getId());
        transactionRepository.save(tx);

        instance.setStatus("running");
        return instanceRepository.save(instance);
    }

    @Transactional
    public Instance terminateInstance(UUID instanceId) {
        Instance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Instance not found"));

        if ("terminated".equals(instance.getStatus())) {
            throw new RuntimeException("Instance is already terminated");
        }

        instance.setStatus("terminated");
        instance.setIpAddress(null);
        return instanceRepository.save(instance);
    }
}