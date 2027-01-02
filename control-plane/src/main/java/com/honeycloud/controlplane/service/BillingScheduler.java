package com.honeycloud.controlplane.service;

import com.honeycloud.controlplane.entity.Instance;
import com.honeycloud.controlplane.repository.InstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BillingScheduler {

    private final InstanceRepository instanceRepository;
    private final CloudBillingService billingService;

    @Scheduled(fixedRate = 10000)
    public void provisionPendingInstances() {
        billingService.markProvisionedInstancesRunning();
    }

    @Scheduled(fixedRate = 3600000, initialDelay = 15000)
    public void runHourlyUsageMetering() {
        System.out.println("--- Running Honey Cloud Usage Metering ---");
        for (Instance instance : instanceRepository.findByStatus("running")) {
            billingService.billOrAutoStopInstance(instance.getId());
        }
    }
}
