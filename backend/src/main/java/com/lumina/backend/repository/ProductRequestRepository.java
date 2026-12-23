package com.lumina.backend.repository;

import com.lumina.backend.model.ProductRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRequestRepository extends JpaRepository<ProductRequest, Long> {
    Optional<ProductRequest> findByRequestNumber(String requestNumber);
    List<ProductRequest> findByRequesterId(String requesterId);
    List<ProductRequest> findByStatus(String status);
}
