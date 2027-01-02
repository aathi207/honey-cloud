package com.honeycloud.controlplane.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "instances")
@Data
public class Instance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String name;

    @Column(name = "plan_code", nullable = false)
    private String planCode;

    @Column(name = "hourly_rate_paise", nullable = false)
    private Long hourlyRatePaise;

   @Column(nullable = false)
    private String status = "provisioning";

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "provider_droplet_id")
    private Long providerDropletId;
}
