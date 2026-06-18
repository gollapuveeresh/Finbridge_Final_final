package com.finbridge.service;

import com.finbridge.entity.Proposal;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.ProposalRepository;
import com.finbridge.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProposalServiceTest {

    @Mock ProposalRepository proposalRepository;
    @Mock UserRepository userRepository;
    @InjectMocks ProposalService proposalService;

    private Proposal proposal;

    @BeforeEach
    void setUp() {
        proposal = new Proposal();
        proposal.setId(UUID.randomUUID());
        proposal.setTitle("Home Loan Proposal");
        proposal.setDepartment("loans");
        proposal.setStatus("draft");
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(proposalRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proposalService.getById(id))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_shouldChangeStatusAndFeedback() {
        when(proposalRepository.findById(proposal.getId())).thenReturn(Optional.of(proposal));
        when(proposalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Proposal result = proposalService.updateStatus(proposal.getId(), "approved", "Looks good");

        assertThat(result.getStatus()).isEqualTo("approved");
        assertThat(result.getClientFeedback()).isEqualTo("Looks good");
    }

    @Test
    void updateStatus_shouldHandleNullFeedback() {
        when(proposalRepository.findById(proposal.getId())).thenReturn(Optional.of(proposal));
        when(proposalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Proposal result = proposalService.updateStatus(proposal.getId(), "rejected", null);

        assertThat(result.getStatus()).isEqualTo("rejected");
        assertThat(result.getClientFeedback()).isNull();
    }
}
