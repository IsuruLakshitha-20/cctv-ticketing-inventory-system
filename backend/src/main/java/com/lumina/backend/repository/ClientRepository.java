package com.lumina.backend.repository;

import com.lumina.backend.model.ClientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<ClientProfile, Long> {
}
