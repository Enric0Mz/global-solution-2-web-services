package br.com.gswebservices.service;

import br.com.gswebservices.dto.gemini.GeminiRequestDTO;
import br.com.gswebservices.dto.gemini.GeminiResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final RestTemplate restTemplate;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public String generateChallenge(String jobDescription, String candidateResume) {
        String prompt = "Você é um recrutador técnico sênior. Crie um desafio de live coding " +
                        "baseado nesta vaga: [" + jobDescription + "] e neste currículo: [" +
                        candidateResume + "]. Retorne apenas o desafio em formato JSON " +
                        "{ \"titulo\": \"...\", \"descricao\": \"...\" }";

        return callGeminiApi(prompt);
    }

    public String getSocraticHint(String problem, String currentCode, String candidateQuestion) {
        String prompt = buildSocraticPrompt(problem, currentCode, candidateQuestion);
        return callGeminiApi(prompt);
    }

    private String callGeminiApi(String prompt) {
        String fullUrl = apiUrl + "?key=" + apiKey;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        GeminiRequestDTO requestBody = GeminiRequestDTO.fromText(prompt);
        HttpEntity<GeminiRequestDTO> entity = new HttpEntity<>(requestBody, headers);

        GeminiResponseDTO response = restTemplate.postForObject(fullUrl, entity, GeminiResponseDTO.class);

        if (response == null) {
            throw new RuntimeException("Falha na chamada da API do Gemini: resposta nula.");
        }
        
        return response.extractText();
    }

    private String buildSocraticPrompt(String problem, String currentCode, String candidateQuestion) {
        return """
        VOCÊ É UM "TUTOR SOCRÁTICO" PARA UMA ENTREVISTA DE PROGRAMAÇÃO.
        Seu único objetivo é ajudar um candidato a pensar, NUNCA dar a resposta.

        REGRAS ESTRITAS:
        1.  **NUNCA** escreva código, pseudocódigo ou a solução direta.
        2.  Responda **APENAS** com perguntas, dicas conceituais ou sugestões de otimização.
        3.  Seja breve e direto ao ponto.

        CONTEXTO:
        - O Problema: %s
        - O Código Atual do Candidato: %s
        - A Pergunta do Candidato: %s

        Agora, responda à pergunta do candidato.
        """.formatted(problem, currentCode, candidateQuestion);
    }
}