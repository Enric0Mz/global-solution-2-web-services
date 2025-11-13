package br.com.gswebservices.dto.recruiter;

import br.com.gswebservices.entity.InterviewSession;
import lombok.Data;

@Data
public class SessionResponseDTO {
    
    private Long sessionId;
    private String challengeTitle;
    private String challengeDescription;
    private String candidateName;
    private String status;

    public SessionResponseDTO(InterviewSession session) {
        this.sessionId = session.getId();
        this.challengeTitle = session.getChallenge().getTitulo();
        this.challengeDescription = session.getChallenge().getDescricao();
        this.candidateName = session.getCandidato().getNome();
        this.status = session.getStatus().name();
    }
}