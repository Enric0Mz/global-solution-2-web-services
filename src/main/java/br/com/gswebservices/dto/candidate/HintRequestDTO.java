package br.com.gswebservices.dto.candidate;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HintRequestDTO {
    @NotBlank
    private String question;
    
    private String currentCode;
}