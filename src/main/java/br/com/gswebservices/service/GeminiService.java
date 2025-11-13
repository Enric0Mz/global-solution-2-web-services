package br.com.gswebservices.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    // Modelo estável e rápido
    private static final String GEMINI_MODEL = "gemini-2.5-flash";

    public String generateChallenge(String jobDescription, String candidateResume) {
        String prompt = "Você é um recrutador técnico sênior. Crie um desafio de live coding " +
                        "baseado nesta vaga: [" + jobDescription + "] e neste currículo: [" +
                        candidateResume + "]. Retorne APENAS o desafio em formato JSON " +
                        "sem formatação markdown (sem ```json ... ```), apenas o objeto cru: " +
                        "{ \"titulo\": \"...\", \"descricao\": \"...\" }";

        return callGeminiSdk(prompt);
    }
    
    public String getSocraticHint(String challengeTitle, String challengeDescription, String candidateQuestion, String currentCode) {
        String prompt = """
            ATUE COMO UM MENTOR SOCRÁTICO EM UMA ENTREVISTA TÉCNICA.
            Contexto do Desafio:
            Título: %s
            Descrição: %s
            
            O Código atual do candidato:
            %s
            
            A Pergunta do candidato:
            "%s"
            
            REGRAS:
            1. NÃO dê a resposta pronta.
            2. Responda com uma pergunta que guie o candidato ou uma dica conceitual.
            3. Seja curto e encorajador.
            """.formatted(challengeTitle, challengeDescription, currentCode != null ? currentCode : "Nenhum código ainda.", candidateQuestion);

        return callGeminiSdk(prompt);
    }

    public String getSocraticHint(String problem, String currentCode, String candidateQuestion) {
        String prompt = buildSocraticPrompt(problem, currentCode, candidateQuestion);
        return callGeminiSdk(prompt);
    }

    private String callGeminiSdk(String prompt) {
        try {
            // Instancia o Client oficial passando a API Key
            Client client = Client.builder()
                    .apiKey(apiKey)
                    .build();

            // Faz a chamada direta usando o modelo escolhido
            GenerateContentResponse response = client.models.generateContent(
                    GEMINI_MODEL,
                    prompt,
                    null
            );

            // Retorna o texto da resposta
            return response.text();

        } catch (Exception e) {
            // O GlobalExceptionHandler irá capturar esta RuntimeException
            throw new RuntimeException("Erro ao comunicar com o Google Gemini SDK: " + e.getMessage(), e);
        }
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