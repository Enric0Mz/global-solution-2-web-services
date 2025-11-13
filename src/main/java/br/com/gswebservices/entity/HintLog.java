package br.com.gswebservices.entity;

import br.com.gswebservices.enums.HintType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "hint_log")
public class HintLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(columnDefinition = "TEXT")
    private String perguntaCandidato;

    @Column(columnDefinition = "TEXT")
    private String respostaIa;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private HintType tipoDica;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}