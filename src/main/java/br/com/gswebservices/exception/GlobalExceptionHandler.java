package br.com.gswebservices.exception;

import br.com.gswebservices.dto.exception.ErrorResponseDTO;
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String message = "Erro de integridade dos dados. O e-mail já pode estar em uso.";
        if (e.getMostSpecificCause().getMessage().contains("uc_users_email")) {
            message = "Este e-mail já está cadastrado.";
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
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "Bad Request",
                "Erro de validação: " + message,
                HttpStatus.BAD_REQUEST.value(),
                Instant.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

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