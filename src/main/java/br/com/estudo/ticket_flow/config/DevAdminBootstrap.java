package br.com.estudo.ticket_flow.config;

import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;

@Configuration
@Profile("dev")
public class DevAdminBootstrap {

    private static final Logger LOGGER = LoggerFactory.getLogger(DevAdminBootstrap.class);

    @Bean
    ApplicationRunner bootstrapAdminRunner(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${bootstrap.admin.name:}") String adminName,
            @Value("${bootstrap.admin.email:}") String adminEmail,
            @Value("${bootstrap.admin.password:}") String adminPassword
    ) {
        return arguments -> {
            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                LOGGER.info("Bootstrap de ADMIN ignorado: email ou senha nao informados");
                return;
            }

            if (usuarioRepository.findByEmail(adminEmail).isPresent()) {
                LOGGER.info("Bootstrap de ADMIN ignorado: usuario {} ja existe", adminEmail);
                return;
            }

            OffsetDateTime now = OffsetDateTime.now();

            Usuario usuario = new Usuario();
            usuario.setNome(adminName.isBlank() ? "Administrador Local" : adminName);
            usuario.setEmail(adminEmail);
            usuario.setSenha(passwordEncoder.encode(adminPassword));
            usuario.setPerfil(PerfilUsuario.ADMIN);
            usuario.setAtivo(true);
            usuario.setCreatedAt(now);
            usuario.setUpdatedAt(now);

            usuarioRepository.save(usuario);
            LOGGER.info("Usuario ADMIN bootstrap criado com sucesso para o email {}", adminEmail);
        };
    }
}
