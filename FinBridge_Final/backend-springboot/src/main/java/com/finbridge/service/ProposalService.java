package com.finbridge.service;

import com.finbridge.dto.ProposalRequest;
import com.finbridge.entity.Proposal;
import com.finbridge.entity.User;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.ProposalRepository;
import com.finbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProposalService {
    private final ProposalRepository proposalRepository;
    private final UserRepository userRepository;

    public Page<Proposal> getAll(User user, Pageable pageable) {
        return switch (user.getRole()) {
            case "consultant" -> proposalRepository.findByConsultantIdAndActiveTrue(user.getId(), pageable);
            default          -> proposalRepository.findByClientIdAndActiveTrue(user.getId(), pageable);
        };
    }

    public List<Proposal> getByClient(UUID clientId) { return proposalRepository.findByClientIdAndActiveTrue(clientId); }
    public List<Proposal> getByConsultant(UUID consultantId) { return proposalRepository.findByConsultantIdAndActiveTrue(consultantId); }

    public Proposal getById(UUID id) {
        return proposalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found: " + id));
    }

    @Transactional
    public Proposal create(ProposalRequest r, User currentUser) {
        Proposal p = new Proposal();
        p.setConsultant(currentUser);
        if (r.clientId() != null) userRepository.findById(r.clientId()).ifPresent(p::setClient);
        p.setDepartment(r.department());
        p.setTitle(r.title());
        p.setSummary(r.summary());
        p.setDetails(r.details());
        p.setValidUntil(r.validUntil());
        return proposalRepository.save(p);
    }

    @Transactional
    public Proposal create(Proposal proposal) { return proposalRepository.save(proposal); }

    @Transactional
    public Proposal update(UUID id, ProposalRequest r) {
        Proposal p = getById(id);
        if (r.title() != null) p.setTitle(r.title());
        if (r.summary() != null) p.setSummary(r.summary());
        if (r.details() != null) p.setDetails(r.details());
        if (r.validUntil() != null) p.setValidUntil(r.validUntil());
        return proposalRepository.save(p);
    }

    @Transactional
    public Proposal update(UUID id, Proposal patch) {
        Proposal p = getById(id);
        if (patch.getTitle() != null) p.setTitle(patch.getTitle());
        if (patch.getSummary() != null) p.setSummary(patch.getSummary());
        if (patch.getDetails() != null) p.setDetails(patch.getDetails());
        if (patch.getStatus() != null) p.setStatus(patch.getStatus());
        if (patch.getValidUntil() != null) p.setValidUntil(patch.getValidUntil());
        return proposalRepository.save(p);
    }

    @Transactional
    public Proposal updateStatus(UUID id, String status, String feedback) {
        Proposal p = getById(id);
        p.setStatus(status);
        if (feedback != null) p.setClientFeedback(feedback);
        return proposalRepository.save(p);
    }
}
