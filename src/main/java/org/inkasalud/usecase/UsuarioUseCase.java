package org.inkasalud.usecase;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Usuario;
import org.inkasalud.entity.dto.UsuarioRequestDTO;
import org.springframework.stereotype.Component;

@Component
public interface UsuarioUseCase {

	  Optional<Usuario> login(String username, String password);
}
