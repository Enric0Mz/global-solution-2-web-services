package br.com.gswebservices.dto.recruiter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChallengeCreateRequestDTO {
    
    @NotBlank
    private String jobDescription;
    
    @NotBlank
    private String candidateResume;
    
    @NotBlank
    @Email
    private String candidateEmail;
}