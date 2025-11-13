package br.com.gswebservices.dto.candidate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HintResponseDTO {
    private String hint;
    private String timestamp;
}