package com.finbridge.service;

import com.finbridge.entity.Lead;
import com.finbridge.entity.LeadNote;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeadService {
    private final LeadRepository leadRepository;

    public List<Lead> getAll() { return leadRepository.findByActiveTrueOrderByCreatedAtDesc(); }
    public List<Lead> getByDepartment(String dept) { return leadRepository.findByDepartmentAndActiveTrue(dept); }

    public Page<Lead> getAll(String department, String status, Pageable pageable) {
        if (department != null && status != null)
            return leadRepository.findByDepartmentAndStatusAndActiveTrue(department, status, pageable);
        if (department != null)
            return leadRepository.findByDepartmentAndActiveTrue(department, pageable);
        if (status != null)
            return leadRepository.findByStatusAndActiveTrue(status, pageable);
        return leadRepository.findByActiveTrue(pageable);
    }

    public Lead getById(UUID id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
    }

    @Transactional
    public Lead create(Lead lead) {
        long count = leadRepository.count();
        lead.setLeadId("LEAD-" + String.format("%05d", count + 1));
        lead.setScore(calculateScore(lead));
        lead.setPriority(scoreToPriority(lead.getScore()));
        Lead saved = leadRepository.save(lead);
        log.info("Lead created: {} score={} priority={}", saved.getLeadId(), saved.getScore(), saved.getPriority());
        return saved;
    }

    @Transactional
    public Lead update(UUID id, Lead patch) {
        Lead lead = getById(id);
        if (patch.getName() != null) lead.setName(patch.getName());
        if (patch.getEmail() != null) lead.setEmail(patch.getEmail());
        if (patch.getPhone() != null) lead.setPhone(patch.getPhone());
        if (patch.getStatus() != null) lead.setStatus(patch.getStatus());
        if (patch.getDepartment() != null) lead.setDepartment(patch.getDepartment());
        if (patch.getPriority() != null) lead.setPriority(patch.getPriority());
        if (patch.getAssignedConsultant() != null) lead.setAssignedConsultant(patch.getAssignedConsultant());
        if (patch.getFollowUpDate() != null) lead.setFollowUpDate(patch.getFollowUpDate());
        return leadRepository.save(lead);
    }

    @Transactional
    public Lead addNote(UUID id, String text, String addedBy) {
        Lead lead = getById(id);
        LeadNote note = new LeadNote();
        note.setLead(lead);
        note.setText(text);
        note.setAddedBy(addedBy);
        note.setAddedAt(Instant.now());
        lead.getNotes().add(note);
        return leadRepository.save(lead);
    }

    @Transactional
    public Lead convertToClient(UUID id) {
        Lead lead = getById(id);
        lead.setStatus("won");
        return leadRepository.save(lead);
    }

    public Map<String, Long> getStats() {
        return Map.of(
            "total",     leadRepository.countActive(),
            "new",       leadRepository.countByStatus("new"),
            "contacted", leadRepository.countByStatus("contacted"),
            "qualified", leadRepository.countByStatus("qualified"),
            "won",       leadRepository.countByStatus("won"),
            "lost",      leadRepository.countByStatus("lost")
        );
    }

    private int calculateScore(Lead lead) {
        int score = 0;
        if (lead.getIncome() != null) {
            double income = lead.getIncome().doubleValue();
            if (income >= 1500000) score += 35;
            else if (income >= 600000) score += 20;
        }
        if (lead.getBudget() != null) {
            double budget = lead.getBudget().doubleValue();
            if (budget >= 10000000) score += 35;
            else if (budget >= 3000000) score += 20;
        }
        if (lead.getRequirement() != null && !lead.getRequirement().isBlank()) score += 15;
        if (lead.getPhone() != null && !lead.getPhone().isBlank()) score += 10;
        if (lead.getEmail() != null && !lead.getEmail().isBlank()) score += 5;
        return Math.min(score, 100);
    }

    private String scoreToPriority(int score) {
        if (score >= 65) return "hot";
        if (score >= 35) return "warm";
        return "cold";
    }
}
