package com.finbridge.service;

import com.finbridge.entity.Lead;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.LeadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeadServiceTest {

    @Mock LeadRepository leadRepository;
    @InjectMocks LeadService leadService;

    private Lead lead;

    @BeforeEach
    void setUp() {
        lead = new Lead();
        lead.setId(UUID.randomUUID());
        lead.setName("John Doe");
        lead.setEmail("john@example.com");
        lead.setPhone("9999999999");
        lead.setIncome(new BigDecimal("1800000"));
        lead.setBudget(new BigDecimal("12000000"));
        lead.setRequirement("Home Loan");
    }

    @Test
    void create_shouldSetLeadIdAndScore() {
        when(leadRepository.count()).thenReturn(0L);
        when(leadRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Lead result = leadService.create(lead);

        assertThat(result.getLeadId()).isEqualTo("LEAD-00001");
        assertThat(result.getScore()).isGreaterThan(0);
        assertThat(result.getPriority()).isEqualTo("hot");
    }

    @Test
    void create_shouldScoreHotWhenHighIncomeAndBudget() {
        when(leadRepository.count()).thenReturn(0L);
        when(leadRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Lead result = leadService.create(lead);

        // income>=15L(+35) + budget>=1Cr(+35) + requirement(+15) + phone(+10) + email(+5) = 100
        assertThat(result.getScore()).isEqualTo(100);
        assertThat(result.getPriority()).isEqualTo("hot");
    }

    @Test
    void create_shouldScoreColdWhenNoData() {
        when(leadRepository.count()).thenReturn(0L);
        when(leadRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Lead cold = new Lead();
        cold.setName("Jane");
        cold.setEmail("jane@example.com");

        Lead result = leadService.create(cold);

        assertThat(result.getScore()).isLessThan(35);
        assertThat(result.getPriority()).isEqualTo("cold");
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(leadRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leadService.getById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Lead not found");
    }

    @Test
    void getById_shouldReturnLeadWhenFound() {
        when(leadRepository.findById(lead.getId())).thenReturn(Optional.of(lead));

        Lead result = leadService.getById(lead.getId());

        assertThat(result.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void convertToClient_shouldSetStatusWon() {
        when(leadRepository.findById(lead.getId())).thenReturn(Optional.of(lead));
        when(leadRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Lead result = leadService.convertToClient(lead.getId());

        assertThat(result.getStatus()).isEqualTo("won");
    }
}
