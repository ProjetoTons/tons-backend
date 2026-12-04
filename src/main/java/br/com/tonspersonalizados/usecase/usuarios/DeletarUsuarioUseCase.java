package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class DeletarUsuarioUseCase {

    private final UsuarioService usuarioService;

    public DeletarUsuarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public void executar(Long id) {
        usuarioService.deletar(id);
    }
}
