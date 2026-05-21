package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.dto.ComentarioResponse;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.exception.ResourceNotFoundException;
import br.com.estudo.ticket_flow.mapper.ComentarioMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.ComentarioRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.service.ComentarioService;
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

    public ComentarioServiceImpl(
            ComentarioRepository comentarioRepository,
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            ComentarioMapper comentarioMapper
    ) {
        this.comentarioRepository = comentarioRepository;
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.comentarioMapper = comentarioMapper;
    }

    @Override
    @Transactional
    public ComentarioResponse criar(Long chamadoId, ComentarioCreateRequest request) {
        Chamado chamado = buscarChamado(chamadoId);
        Usuario autor = buscarUsuario(request.getAutorId());

        Comentario comentario = comentarioMapper.toEntity(request);
        comentario.setChamado(chamado);
        comentario.setAutor(autor);
        comentario.setCreatedAt(OffsetDateTime.now());

        return comentarioMapper.toResponse(comentarioRepository.save(comentario));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarPorChamadoId(Long chamadoId) {
        if (!chamadoRepository.existsById(chamadoId)) {
            throw new ResourceNotFoundException("Chamado nao encontrado para o id " + chamadoId);
        }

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
}
