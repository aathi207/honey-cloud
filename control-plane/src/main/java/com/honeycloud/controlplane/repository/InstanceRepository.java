package com.honeycloud.controlplane.repository;

import com.honeycloud.controlplane.entity.Instance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InstanceRepository extends JpaRepository<Instance, UUID> {
    List<Instance> findByUserId(UUID userId);
    List<Instance> findByStatus(String status);
}
