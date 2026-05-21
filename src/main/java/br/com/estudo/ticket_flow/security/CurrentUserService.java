package br.com.estudo.ticket_flow.security;

import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public TicketFlowUserDetails getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof TicketFlowUserDetails userDetails)) {
            throw new BusinessException("Usuario autenticado nao encontrado", HttpStatus.UNAUTHORIZED);
        }

        return userDetails;
    }

    public boolean isCliente() {
        return getAuthenticatedUser().getPerfil() == PerfilUsuario.CLIENTE;
    }

    public boolean hasPerfil(PerfilUsuario perfilUsuario) {
        return getAuthenticatedUser().getPerfil() == perfilUsuario;
    }
}
