package com.lumina.backend.repository;

import com.lumina.backend.model.ServiceTicket;
import com.lumina.backend.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<ServiceTicket, Long> {
    Optional<ServiceTicket> findByTicketNumber(String ticketNumber);
    List<ServiceTicket> findByClientId(String clientId);
    List<ServiceTicket> findByAssignedTechnicianId(String technicianId);
    List<ServiceTicket> findByStatus(TicketStatus status);
}
