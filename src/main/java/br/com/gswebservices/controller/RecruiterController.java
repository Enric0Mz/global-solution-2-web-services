package br.com.gswebservices.controller;

import br.com.gswebservices.dto.recruiter.ChallengeCreateRequestDTO;
import br.com.gswebservices.dto.recruiter.SessionResponseDTO;
import br.com.gswebservices.entity.User;
import br.com.gswebservices.service.RecruiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import br.com.gswebservices.dto.recruiter.ReportResponseDTO;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterController {

    private final RecruiterService recruiterService;

        @PostMapping("/challenge")
        @PreAuthorize("hasRole('ROLE_RECRUITER')")
    public ResponseEntity<SessionResponseDTO> createChallenge(
            @Valid @RequestBody ChallengeCreateRequestDTO request,
            @AuthenticationPrincipal User recruiter
    ) {
        SessionResponseDTO response = recruiterService.createAndAssignChallenge(request, recruiter);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/session/{sessionId}/report")
    @PreAuthorize("hasRole('ROLE_RECRUITER')")
    public ResponseEntity<ReportResponseDTO> getSessionReport(@PathVariable Long sessionId) {
        return ResponseEntity.ok(recruiterService.getSessionReport(sessionId));
    }
}