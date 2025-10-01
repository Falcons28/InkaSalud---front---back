package org.inkasalud.persistence;

import java.util.Optional;

import org.inkasalud.entity.bean.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	  Optional<Usuario> findByUsernameAndPassword(String username, String password);
}
