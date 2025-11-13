package br.com.gswebservices.dto.gemini;

import java.util.List;

public record GeminiRequestDTO(List<ContentDTO> contents) {
    
    public record ContentDTO(List<PartDTO> parts) {}
    public record PartDTO(String text) {}

    public static GeminiRequestDTO fromText(String text) {
        PartDTO part = new PartDTO(text);
        ContentDTO content = new ContentDTO(List.of(part));
        return new GeminiRequestDTO(List.of(content));
    }
}