package br.com.gswebservices.controller;

import br.com.gswebservices.dto.candidate.HintRequestDTO;
import br.com.gswebservices.dto.candidate.HintResponseDTO;
import br.com.gswebservices.dto.recruiter.SessionResponseDTO;
import br.com.gswebservices.entity.User;
import br.com.gswebservices.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping("/session")
    @PreAuthorize("hasRole('ROLE_CANDIDATE')")
    public ResponseEntity<SessionResponseDTO> getMySession(@AuthenticationPrincipal User candidate) {
        return ResponseEntity.ok(candidateService.getMySession(candidate));
    }

    @PostMapping("/session/{sessionId}/hint")
    @PreAuthorize("hasRole('ROLE_CANDIDATE')")
    public ResponseEntity<HintResponseDTO> askForHint(
            @PathVariable Long sessionId,
            @Valid @RequestBody HintRequestDTO request,
            @AuthenticationPrincipal User candidate
    ) {
        return ResponseEntity.ok(candidateService.askForHint(sessionId, request, candidate));
    }
}