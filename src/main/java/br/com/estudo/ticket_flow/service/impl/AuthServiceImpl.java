package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.config.JwtProperties;
import br.com.estudo.ticket_flow.dto.LoginRequest;
import br.com.estudo.ticket_flow.dto.LoginResponse;
import br.com.estudo.ticket_flow.security.JwtService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import br.com.estudo.ticket_flow.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        TicketFlowUserDetails userDetails = (TicketFlowUserDetails) authentication.getPrincipal();
        String token = jwtService.gerarToken(userDetails);

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.expirationSeconds())
                .build();
    }
}
