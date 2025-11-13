package br.com.gswebservices.service;

import br.com.gswebservices.dto.recruiter.ChallengeCreateRequestDTO;
import br.com.gswebservices.dto.recruiter.SessionResponseDTO;
import br.com.gswebservices.entity.Challenge;
import br.com.gswebservices.entity.InterviewSession;
import br.com.gswebservices.entity.User;
import br.com.gswebservices.enums.SessionStatus;
import br.com.gswebservices.repository.ChallengeRepository;
import br.com.gswebservices.repository.InterviewSessionRepository;
import br.com.gswebservices.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecruiterService {

    private final GeminiService geminiService;
    private final UserRepository userRepository;
    private final ChallengeRepository challengeRepository;
    private final InterviewSessionRepository interviewSessionRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public SessionResponseDTO createAndAssignChallenge(ChallengeCreateRequestDTO dto, User recruiter) {
        
        User candidate = userRepository.findByEmail(dto.getCandidateEmail())
                .orElseThrow(() -> new EntityNotFoundException("Candidato não encontrado"));

        String aiResponseJson = geminiService.generateChallenge(
                dto.getJobDescription(), 
                dto.getCandidateResume()
        );

        Challenge challenge = parseAndSaveChallenge(aiResponseJson, recruiter);

        InterviewSession session = InterviewSession.builder()
                .candidato(candidate)
                .challenge(challenge)
                .status(SessionStatus.PENDING)
                .build();
        
        interviewSessionRepository.save(session);

        return new SessionResponseDTO(session);
    }

    private Challenge parseAndSaveChallenge(String aiResponseJson, User recruiter) {
        try {
            JsonNode root = objectMapper.readTree(aiResponseJson);
            Challenge challenge = Challenge.builder()
                    .titulo(root.get("titulo").asText())
                    .descricao(root.get("descricao").asText())
                    .recrutador(recruiter)
                    .build();
            return challengeRepository.save(challenge);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao processar resposta da IA para o desafio", e);
        }
    }
}