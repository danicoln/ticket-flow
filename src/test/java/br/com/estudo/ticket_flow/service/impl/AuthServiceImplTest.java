package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.config.JwtProperties;
import br.com.estudo.ticket_flow.dto.LoginRequest;
import br.com.estudo.ticket_flow.dto.LoginResponse;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.security.JwtService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                authenticationManager,
                jwtService,
                new JwtProperties("12345678901234567890123456789012", 3600)
        );
    }

    @Test
    void deveRealizarLoginComSucesso() {
        TicketFlowUserDetails userDetails = new TicketFlowUserDetails(
                1L,
                "admin@ticketflow.com",
                "hash",
                PerfilUsuario.ADMIN,
                true
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.gerarToken(userDetails)).thenReturn("jwt-token");

        LoginResponse response = authService.login(LoginRequest.builder()
                .email("admin@ticketflow.com")
                .senha("123456")
                .build());

        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600, response.getExpiresIn());
    }

    @Test
    void deveFalharQuandoCredenciaisForemInvalidas() {
        LoginRequest request = LoginRequest.builder()
                .email("admin@ticketflow.com")
                .senha("senha-invalida")
                .build();

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Credenciais invalidas"));

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
