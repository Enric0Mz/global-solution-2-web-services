package br.com.gswebservices.service;

import br.com.gswebservices.dto.auth.JwtResponseDTO;
import br.com.gswebservices.dto.auth.LoginRequestDTO;
import br.com.gswebservices.dto.auth.RegisterRequestDTO;
import br.com.gswebservices.entity.User;
import br.com.gswebservices.repository.UserRepository;
import br.com.gswebservices.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public JwtResponseDTO register(RegisterRequestDTO request) {
        User user = User.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .senha(passwordEncoder.encode(request.getSenha()))
                .role(request.getRole())
                .build();

        userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);
        return new JwtResponseDTO(jwtToken);
    }

    public JwtResponseDTO login(LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getSenha()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String jwtToken = jwtService.generateToken(user);
        return new JwtResponseDTO(jwtToken);
    }
}