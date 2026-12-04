package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class AtualizarFuncionarioUseCase {

    private final UsuarioService usuarioService;

    public AtualizarFuncionarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public void executar(Long id, br.com.tonspersonalizados.dto.usuarios.FuncionarioAtualizarRequestDto dto) {
        usuarioService.atualizarFuncionario(id, dto);
    }
}
