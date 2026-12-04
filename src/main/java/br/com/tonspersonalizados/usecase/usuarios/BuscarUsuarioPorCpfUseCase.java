package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class BuscarUsuarioPorCpfUseCase {

    private final UsuarioService usuarioService;

    public BuscarUsuarioPorCpfUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public br.com.tonspersonalizados.dto.usuarios.UsuarioResponseDto executar(String cpf) {
        return usuarioService.buscarPorCpf(cpf);
    }
}
