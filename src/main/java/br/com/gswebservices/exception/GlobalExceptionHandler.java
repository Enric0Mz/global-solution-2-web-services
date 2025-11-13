package br.com.gswebservices.exception;

import br.com.gswebservices.dto.exception.ErrorResponseDTO;
import jakarta.persistence.EntityNotFoundException; // <-- Import Adicionado
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * CORRIGIDO: Agora verifica se a causa ou a mensagem são nulas
     * antes de tentar acessá-las, evitando um NullPointerException.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String message = "Erro de integridade dos dados. O e-mail já pode estar em uso.";
        
        if (e.getMostSpecificCause() != null && e.getMostSpecificCause().getMessage() != null) {
            String causeMessage = e.getMostSpecificCause().getMessage().toLowerCase();
            if (causeMessage.contains("uc_users_email")) {
                message = "Este e-mail já está cadastrado.";
            }
        }
        
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Conflict",
                message,
                HttpStatus.CONFLICT.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDTO> handleBadCredentials(BadCredentialsException e) {
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Unauthorized",
                "Credenciais inválidas. Verifique seu e-mail e senha.",
                HttpStatus.UNAUTHORIZED.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationErrors(MethodArgumentNotValidException e) {
        String message = "Erro de validação: Dados inválidos.";
        
        if (e.getBindingResult() != null && e.getBindingResult().getFieldError() != null) {
             message = e.getBindingResult().getFieldError().getDefaultMessage();
        }
        
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Bad Request",
                message,
                HttpStatus.BAD_REQUEST.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * NOVO: Captura o erro "Candidato não encontrado" e retorna 404.
     * Isso impede que o erro 500 genérico seja disparado.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleEntityNotFound(EntityNotFoundException e) {
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Not Found",
                e.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * MANTIDO: Deve ser o último handler, para capturar
     * qualquer outra exceção não tratada.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception e) {
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Internal Server Error",
                "Ocorreu um erro inesperado: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}