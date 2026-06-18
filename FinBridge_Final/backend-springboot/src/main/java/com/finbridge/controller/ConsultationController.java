package com.finbridge.controller;

import com.finbridge.entity.Consultation;
import com.finbridge.entity.User;
import com.finbridge.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
public class ConsultationController {
    private final ConsultationService consultationService;

    @GetMapping
    public ResponseEntity<List<Consultation>> getAll(@AuthenticationPrincipal User user) {
        List<Consultation> list = user.getRole().equals("consultant")
                ? consultationService.getByConsultant(user.getId())
                : consultationService.getByClient(user.getId());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Consultation> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(consultationService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Consultation> create(@RequestBody Consultation consultation,
                                                @AuthenticationPrincipal User user) {
        consultation.setClient(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.create(consultation));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Consultation> update(@PathVariable UUID id, @RequestBody Consultation patch) {
        return ResponseEntity.ok(consultationService.update(id, patch));
    }
}
