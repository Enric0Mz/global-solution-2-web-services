package br.com.gswebservices.dto.gemini;

import java.util.List;

public record GeminiResponseDTO(List<CandidateDTO> candidates) {
    
    public record CandidateDTO(ContentDTO content) {}
    public record ContentDTO(List<PartDTO> parts) {}
    public record PartDTO(String text) {}

    public String extractText() {
        try {
            return this.candidates.get(0).content().parts().get(0).text();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao extrair texto da resposta da IA", e);
        }
    }
}