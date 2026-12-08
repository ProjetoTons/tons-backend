package br.com.tonspersonalizados.repository.usuarios;

import br.com.tonspersonalizados.dto.usuarios.FuncionarioResponseDto;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "acessos")
    Optional<Usuario> findByLoginEmail(String loginEmail);

    @EntityGraph(attributePaths = "acessos")
    Optional<Usuario> findWithAcessosById(Long id);

    boolean existsByIdAndVersaoTermosAceitaAndTermosAceitosEmIsNotNull(Long id, String versaoTermosAceita);

    List<Usuario> findAllByIsFuncionarioIsTrueAndDataDeDeletadoIsNull();

    List<Usuario> findAllByIsFuncionarioIsFalseAndDataDeDeletadoIsNull();

    Optional<Usuario> findByCpfAndIsFuncionarioIsFalseAndDataDeDeletadoIsNull(String cpf);

}
