package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class AtualizarUsuarioUseCase {

    private final UsuarioService usuarioService;

    public AtualizarUsuarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public void executar(Long id, br.com.tonspersonalizados.dto.usuarios.UsuarioAtualizarRequestDto dto) {
        usuarioService.atualizar(id, dto);
    }
}
