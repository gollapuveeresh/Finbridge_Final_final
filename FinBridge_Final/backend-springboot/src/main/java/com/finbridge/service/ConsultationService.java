package com.finbridge.service;

import com.finbridge.entity.Consultation;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.ConsultationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import org.springframework.lang.NonNull;

@Service
@RequiredArgsConstructor
public class ConsultationService {
    private final ConsultationRepository consultationRepository;

    public List<Consultation> getByClient(@NonNull UUID clientId) { return consultationRepository.findByClientIdOrderByCreatedAtDesc(clientId); }
    public List<Consultation> getByConsultant(@NonNull UUID consultantId) { return consultationRepository.findByConsultantIdOrderByCreatedAtDesc(consultantId); }

    public Consultation getById(@NonNull UUID id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation not found: " + id));
    }

    @Transactional
    public Consultation create(Consultation c) { return consultationRepository.save(c); }

    @Transactional
    public Consultation update(@NonNull UUID id, Consultation patch) {
        Consultation c = getById(id);
        if (patch.getStatus() != null) c.setStatus(patch.getStatus());
        if (patch.getConfirmedDate() != null) c.setConfirmedDate(patch.getConfirmedDate());
        if (patch.getConfirmedTime() != null) c.setConfirmedTime(patch.getConfirmedTime());
        if (patch.getMeetingLink() != null) c.setMeetingLink(patch.getMeetingLink());
        if (patch.getConsultant() != null) c.setConsultant(patch.getConsultant());
        return consultationRepository.save(c);
    }
}
