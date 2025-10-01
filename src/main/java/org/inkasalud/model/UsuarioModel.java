package org.inkasalud.model;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Usuario;
import org.inkasalud.entity.dto.UsuarioRequestDTO;
import org.inkasalud.persistence.ClienteRepository;
import org.inkasalud.persistence.UsuarioRepository;
import org.inkasalud.usecase.UsuarioUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
public class UsuarioModel implements UsuarioUseCase {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Optional<Usuario> login(String username, String password) {
        return usuarioRepository.findByUsernameAndPassword(username, password);
    }
}
