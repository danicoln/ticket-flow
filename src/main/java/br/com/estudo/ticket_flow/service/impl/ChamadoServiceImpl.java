package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ChamadoCreateRequest;
import br.com.estudo.ticket_flow.dto.ChamadoResponse;
import br.com.estudo.ticket_flow.dto.ChamadoUpdateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.BusinessException;
import br.com.estudo.ticket_flow.exception.ResourceNotFoundException;
import br.com.estudo.ticket_flow.mapper.ChamadoMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.security.CurrentUserService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import br.com.estudo.ticket_flow.service.ChamadoService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ChamadoServiceImpl implements ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChamadoMapper chamadoMapper;
    private final CurrentUserService currentUserService;

    public ChamadoServiceImpl(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            ChamadoMapper chamadoMapper,
            CurrentUserService currentUserService
    ) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.chamadoMapper = chamadoMapper;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public ChamadoResponse criar(ChamadoCreateRequest request) {
        validarSolicitanteAutenticado(request.getUsuarioSolicitanteId());

        Usuario usuarioSolicitante = buscarUsuario(request.getUsuarioSolicitanteId());

        Chamado chamado = chamadoMapper.toEntity(request);
        OffsetDateTime now = OffsetDateTime.now();

        chamado.setUsuarioSolicitante(usuarioSolicitante);
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setCreatedAt(now);
        chamado.setUpdatedAt(now);

        return chamadoMapper.toResponse(chamadoRepository.save(chamado));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar() {
        return chamadoRepository.findAll(filtroPorVisibilidade(), Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(chamadoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChamadoResponse buscarPorId(Long id) {
        Chamado chamado = buscarChamado(id);
        validarVisibilidade(chamado);
        return chamadoMapper.toResponse(chamado);
    }

    @Override
    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoUpdateRequest request) {
        Chamado chamado = buscarChamado(id);
        validarVisibilidade(chamado);
        validarPermissaoDeAtualizacao(request);

        chamadoMapper.updateEntity(chamado, request);

        if (request.getResponsavelId() != null) {
            chamado.setResponsavel(buscarUsuario(request.getResponsavelId()));
        }

        if (request.getStatus() == StatusChamado.RESOLVIDO) {
            chamado.setDataConclusao(OffsetDateTime.now());
        }

        chamado.setUpdatedAt(OffsetDateTime.now());

        return chamadoMapper.toResponse(chamadoRepository.save(chamado));
    }

    private Chamado buscarChamado(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chamado nao encontrado para o id " + id));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado para o id " + id));
    }

    private Specification<Chamado> filtroPorVisibilidade() {
        TicketFlowUserDetails usuarioAutenticado = currentUserService.getAuthenticatedUser();

        if (usuarioAutenticado.getPerfil() != PerfilUsuario.CLIENTE) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }

        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
                root.get("usuarioSolicitante").get("id"),
                usuarioAutenticado.getId()
        );
    }

    private void validarVisibilidade(Chamado chamado) {
        TicketFlowUserDetails usuarioAutenticado = currentUserService.getAuthenticatedUser();

        if (usuarioAutenticado.getPerfil() == PerfilUsuario.CLIENTE
                && !chamado.getUsuarioSolicitante().getId().equals(usuarioAutenticado.getId())) {
            throw new BusinessException("Usuario sem permissao para acessar este chamado", HttpStatus.FORBIDDEN);
        }
    }

    private void validarSolicitanteAutenticado(Long usuarioSolicitanteId) {
        TicketFlowUserDetails usuarioAutenticado = currentUserService.getAuthenticatedUser();

        if (usuarioAutenticado.getPerfil() == PerfilUsuario.CLIENTE
                && !usuarioAutenticado.getId().equals(usuarioSolicitanteId)) {
            throw new BusinessException("Cliente so pode criar chamado para si mesmo", HttpStatus.FORBIDDEN);
        }
    }

    private void validarPermissaoDeAtualizacao(ChamadoUpdateRequest request) {
        if (currentUserService.isCliente() && (request.getStatus() != null || request.getResponsavelId() != null)) {
            throw new BusinessException(
                    "Cliente nao pode alterar status nem atribuir responsavel",
                    HttpStatus.FORBIDDEN
            );
        }
    }
}
