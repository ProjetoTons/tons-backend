package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class ListarClientesUseCase {

    private final UsuarioService usuarioService;

    public ListarClientesUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.usuarios.ClienteResponseDto> executar() {
        return usuarioService.listarClientes();
    }
}
