package br.com.gswebservices.repository;

import br.com.gswebservices.entity.InterviewSession;
import br.com.gswebservices.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Optional<InterviewSession> findByCandidatoIdAndStatus(Long candidatoId, SessionStatus status);
}