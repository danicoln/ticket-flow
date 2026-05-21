package br.com.estudo.ticket_flow.security;

import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class TicketFlowUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final PerfilUsuario perfil;
    private final boolean ativo;

    public TicketFlowUserDetails(Long id, String username, String password, PerfilUsuario perfil, boolean ativo) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.perfil = perfil;
        this.ativo = ativo;
    }

    public static TicketFlowUserDetails fromUsuario(Usuario usuario) {
        return new TicketFlowUserDetails(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getSenha(),
                usuario.getPerfil(),
                Boolean.TRUE.equals(usuario.getAtivo())
        );
    }

    public Long getId() {
        return id;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }
}
