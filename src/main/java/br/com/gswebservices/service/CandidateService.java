package br.com.gswebservices.service;

import br.com.gswebservices.dto.candidate.HintRequestDTO;
import br.com.gswebservices.dto.candidate.HintResponseDTO;
import br.com.gswebservices.dto.recruiter.SessionResponseDTO;
import br.com.gswebservices.entity.HintLog;
import br.com.gswebservices.entity.InterviewSession;
import br.com.gswebservices.entity.User;
import br.com.gswebservices.enums.HintType;
import br.com.gswebservices.enums.SessionStatus;
import br.com.gswebservices.repository.HintLogRepository;
import br.com.gswebservices.repository.InterviewSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final InterviewSessionRepository sessionRepository;
    private final HintLogRepository hintLogRepository;
    private final GeminiService geminiService;

    public SessionResponseDTO getMySession(User candidate) {
        InterviewSession session = sessionRepository.findByCandidatoIdAndStatus(candidate.getId(), SessionStatus.PENDING)
                .or(() -> sessionRepository.findByCandidatoIdAndStatus(candidate.getId(), SessionStatus.IN_PROGRESS))
                .orElseThrow(() -> new EntityNotFoundException("Nenhuma sessão ativa encontrada para este candidato."));

        return new SessionResponseDTO(session);
    }

    @Transactional
    public HintResponseDTO askForHint(Long sessionId, HintRequestDTO request, User candidate) {

        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Sessão não encontrada"));

        if (!session.getCandidato().getId().equals(candidate.getId())) {
            throw new SecurityException("Esta sessão não pertence a você.");
        }

        if (session.getStatus() == SessionStatus.PENDING) {
            session.setStatus(SessionStatus.IN_PROGRESS);
            sessionRepository.save(session);
        }

        String aiHint = geminiService.getSocraticHint(
                session.getChallenge().getTitulo(),
                session.getChallenge().getDescricao(),
                request.getQuestion(),
                request.getCurrentCode()
        );

        HintLog log = HintLog.builder()
                .session(session)
                .perguntaCandidato(request.getQuestion())
                .respostaIa(aiHint)
                .tipoDica(HintType.CONCEPTUAL)
                .timestamp(LocalDateTime.now())
                .build();

        hintLogRepository.save(log);

        return new HintResponseDTO(aiHint, LocalDateTime.now().toString());
    }
}