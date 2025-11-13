CREATE TABLE challenge (
    id BIGINT GENERATED ALWAYS AS IDENTITY NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT NOT NULL,
    recrutador_id BIGINT NOT NULL,
    CONSTRAINT pk_challenge PRIMARY KEY (id),
    CONSTRAINT fk_challenge_on_recrutador FOREIGN KEY (recrutador_id) REFERENCES users (id)
);

CREATE TABLE interview_session (
    id BIGINT GENERATED ALWAYS AS IDENTITY NOT NULL,
    candidato_id BIGINT NOT NULL,
    challenge_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    codigo_submetido TEXT,
    CONSTRAINT pk_interview_session PRIMARY KEY (id),
    CONSTRAINT fk_interviewsession_on_candidato FOREIGN KEY (candidato_id) REFERENCES users (id),
    CONSTRAINT fk_interviewsession_on_challenge FOREIGN KEY (challenge_id) REFERENCES challenge (id)
);

CREATE TABLE hint_log (
    id BIGINT GENERATED ALWAYS AS IDENTITY NOT NULL,
    session_id BIGINT NOT NULL,
    pergunta_candidato TEXT,
    resposta_ia TEXT,
    tipo_dica VARCHAR(50) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    CONSTRAINT pk_hint_log PRIMARY KEY (id),
    CONSTRAINT fk_hintlog_on_session FOREIGN KEY (session_id) REFERENCES interview_session (id)
);