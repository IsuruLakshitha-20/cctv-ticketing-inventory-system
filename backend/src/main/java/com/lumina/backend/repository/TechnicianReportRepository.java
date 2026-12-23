package com.lumina.backend.repository;

import com.lumina.backend.model.TechnicianReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechnicianReportRepository extends JpaRepository<TechnicianReport, Long> {
    List<TechnicianReport> findByTechnicianId(String technicianId);
    List<TechnicianReport> findByTicketNumber(String ticketNumber);
}
