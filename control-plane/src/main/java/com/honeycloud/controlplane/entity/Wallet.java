package com.honeycloud.controlplane.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "wallets")
@Data
public class Wallet {
    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "balance_paise", nullable = false)
    private Long balancePaise = 0L;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}