package com.lumina.backend.repository;

import com.lumina.backend.model.CustomerAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerAssetRepository extends JpaRepository<CustomerAsset, Long> {
    List<CustomerAsset> findByClientId(String clientId);
}
