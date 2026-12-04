package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class ListarFuncionariosUseCase {

    private final UsuarioService usuarioService;

    public ListarFuncionariosUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.usuarios.FuncionarioResponseDto> executar() {
        return usuarioService.listarFuncionarios();
    }
}
