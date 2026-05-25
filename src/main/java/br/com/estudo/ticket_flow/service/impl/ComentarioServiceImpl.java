package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.dto.ComentarioResponse;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.BusinessException;
import br.com.estudo.ticket_flow.exception.ResourceNotFoundException;
import br.com.estudo.ticket_flow.integration.AfterCommitExecutor;
import br.com.estudo.ticket_flow.integration.notification.NotificationIntegrationService;
import br.com.estudo.ticket_flow.mapper.ComentarioMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.ComentarioRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.security.CurrentUserService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import br.com.estudo.ticket_flow.service.ComentarioService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ComentarioServiceImpl implements ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ComentarioMapper comentarioMapper;
    private final CurrentUserService currentUserService;
    private final NotificationIntegrationService notificationIntegrationService;
    private final AfterCommitExecutor afterCommitExecutor;

    public ComentarioServiceImpl(
            ComentarioRepository comentarioRepository,
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            ComentarioMapper comentarioMapper,
            CurrentUserService currentUserService,
            NotificationIntegrationService notificationIntegrationService,
            AfterCommitExecutor afterCommitExecutor
    ) {
        this.comentarioRepository = comentarioRepository;
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.comentarioMapper = comentarioMapper;
        this.currentUserService = currentUserService;
        this.notificationIntegrationService = notificationIntegrationService;
        this.afterCommitExecutor = afterCommitExecutor;
    }

    @Override
    @Transactional
    public ComentarioResponse criar(Long chamadoId, ComentarioCreateRequest request) {
        Chamado chamado = buscarChamado(chamadoId);
        validarVisibilidade(chamado);
        validarAutorAutenticado(request.getAutorId());

        if (chamado.getStatus() == StatusChamado.CANCELADO) {
            throw new BusinessException("Nao e permitido comentar em chamado cancelado");
        }

        Usuario autor = buscarUsuario(request.getAutorId());

        Comentario comentario = comentarioMapper.toEntity(request);
        comentario.setChamado(chamado);
        comentario.setAutor(autor);
        comentario.setCreatedAt(OffsetDateTime.now());

        Comentario savedComentario = comentarioRepository.save(comentario);
        afterCommitExecutor.execute(() -> notificationIntegrationService.notificarComentarioAdicionado(savedComentario));
        return comentarioMapper.toResponse(savedComentario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarPorChamadoId(Long chamadoId) {
        Chamado chamado = buscarChamado(chamadoId);
        validarVisibilidade(chamado);

        return comentarioRepository.findByChamadoIdOrderByCreatedAtAsc(chamadoId)
                .stream()
                .map(comentarioMapper::toResponse)
                .toList();
    }

    private Chamado buscarChamado(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chamado nao encontrado para o id " + id));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado para o id " + id));
    }

    private void validarVisibilidade(Chamado chamado) {
        TicketFlowUserDetails usuarioAutenticado = currentUserService.getAuthenticatedUser();

        if (usuarioAutenticado.getPerfil() == PerfilUsuario.CLIENTE
                && !chamado.getUsuarioSolicitante().getId().equals(usuarioAutenticado.getId())) {
            throw new BusinessException("Usuario sem permissao para acessar este chamado", HttpStatus.FORBIDDEN);
        }
    }

    private void validarAutorAutenticado(Long autorId) {
        TicketFlowUserDetails usuarioAutenticado = currentUserService.getAuthenticatedUser();

        if (usuarioAutenticado.getPerfil() == PerfilUsuario.CLIENTE
                && !usuarioAutenticado.getId().equals(autorId)) {
            throw new BusinessException("Cliente so pode comentar em seu proprio nome", HttpStatus.FORBIDDEN);
        }
    }
}
