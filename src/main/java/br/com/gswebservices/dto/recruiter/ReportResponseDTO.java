package br.com.gswebservices.dto.recruiter;

import br.com.gswebservices.entity.HintLog;
import br.com.gswebservices.entity.InterviewSession;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class ReportResponseDTO {

    private String candidateName;
    private String challengeTitle;
    private String status;
    private List<LogItemDTO> history;

    public ReportResponseDTO(InterviewSession session, List<HintLog> logs) {
        this.candidateName = session.getCandidato().getNome();
        this.challengeTitle = session.getChallenge().getTitulo();
        this.status = session.getStatus().name();
        this.history = logs.stream().map(LogItemDTO::new).collect(Collectors.toList());
    }

    @Data
    public static class LogItemDTO {
        private String timestamp;
        private String candidateQuestion;
        private String aiHint;
        private String hintType;

        public LogItemDTO(HintLog log) {
            this.timestamp = log.getTimestamp().toString();
            this.candidateQuestion = log.getPerguntaCandidato();
            this.aiHint = log.getRespostaIa();
            this.hintType = log.getTipoDica().name();
        }
    }
}