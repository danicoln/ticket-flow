package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.UsuarioResponse;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.exception.ResourceNotFoundException;
import br.com.estudo.ticket_flow.mapper.UsuarioMapper;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.service.UsuarioService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado para o id " + id));

        return usuarioMapper.toResponse(usuario);
    }
}
