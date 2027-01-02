package com.honeycloud.controlplane.controller;

import com.honeycloud.controlplane.entity.*;
import com.honeycloud.controlplane.repository.*;
import com.honeycloud.controlplane.service.CloudBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CloudController {

    private final CloudBillingService billingService;
    private final WalletRepository walletRepository;
    private final InstanceRepository instanceRepository;
    private final WalletTransactionRepository transactionRepository;

    @PostMapping("/users")
    public User createUser(@RequestBody Map<String, String> body) {
        return billingService.registerUser(
                body.get("email"),
                body.get("fullName"),
                body.get("password")
        );
    }

    @PostMapping("/users/{userId}/topup")
    public Wallet topUp(@PathVariable UUID userId, @RequestBody Map<String, Object> body) {
        long amountPaise = Long.parseLong(body.get("amountPaise").toString());
        return billingService.topUpWallet(userId, amountPaise, "DASHBOARD_TOPUP");
    }

    @GetMapping("/users/{userId}/wallet")
    public Wallet getWallet(@PathVariable UUID userId) {
        return walletRepository.findById(userId).orElseThrow();
    }

    @GetMapping("/users/{userId}/transactions")
    public List<WalletTransaction> getTransactions(@PathVariable UUID userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/users/{userId}/instances")
    public Instance createInstance(@PathVariable UUID userId, @RequestBody Map<String, Object> body) {
        return billingService.launchInstance(
                userId,
                body.get("name").toString(),
                body.getOrDefault("planCode", "micro-1vcpu-1gb").toString(),
                Long.parseLong(body.getOrDefault("hourlyRatePaise", "500").toString())
        );
    }

    @GetMapping("/users/{userId}/instances")
    public List<Instance> listInstances(@PathVariable UUID userId) {
        return instanceRepository.findByUserId(userId);
    }

    @PostMapping("/instances/{instanceId}/stop")
    public Instance stopInstance(@PathVariable UUID instanceId) {
        return billingService.stopInstance(instanceId);
    }

    @PostMapping("/instances/{instanceId}/start")
    public Instance startInstance(@PathVariable UUID instanceId) {
        return billingService.startInstance(instanceId);
    }

    @DeleteMapping("/instances/{instanceId}")
    public Instance terminateInstance(@PathVariable UUID instanceId) {
        return billingService.terminateInstance(instanceId);
    }
}