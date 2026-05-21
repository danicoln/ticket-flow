package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ChamadoCreateRequest;
import br.com.estudo.ticket_flow.dto.ChamadoResponse;
import br.com.estudo.ticket_flow.dto.ChamadoUpdateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.ResourceNotFoundException;
import br.com.estudo.ticket_flow.mapper.ChamadoMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.service.ChamadoService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ChamadoServiceImpl implements ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChamadoMapper chamadoMapper;

    public ChamadoServiceImpl(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            ChamadoMapper chamadoMapper
    ) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.chamadoMapper = chamadoMapper;
    }

    @Override
    @Transactional
    public ChamadoResponse criar(ChamadoCreateRequest request) {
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
        return chamadoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(chamadoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChamadoResponse buscarPorId(Long id) {
        return chamadoMapper.toResponse(buscarChamado(id));
    }

    @Override
    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoUpdateRequest request) {
        Chamado chamado = buscarChamado(id);

        chamadoMapper.updateEntity(chamado, request);

        if (request.getResponsavelId() != null) {
            chamado.setResponsavel(buscarUsuario(request.getResponsavelId()));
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
}
