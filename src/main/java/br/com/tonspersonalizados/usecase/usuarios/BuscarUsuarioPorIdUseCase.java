package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class BuscarUsuarioPorIdUseCase {

    private final UsuarioService usuarioService;

    public BuscarUsuarioPorIdUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public br.com.tonspersonalizados.dto.usuarios.UsuarioResponseDto executar(Long id) {
        return usuarioService.buscarPorIdDto(id);
    }
}
