package com.finbridge.repository;

import com.finbridge.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    List<Invoice> findByClientIdAndActiveTrueOrderByCreatedAtDesc(UUID clientId);
    List<Invoice> findByConsultantIdAndActiveTrueOrderByCreatedAtDesc(UUID consultantId);
    long countByActiveTrue();
}
