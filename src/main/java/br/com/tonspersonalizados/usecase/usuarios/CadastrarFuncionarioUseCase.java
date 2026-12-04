package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class CadastrarFuncionarioUseCase {

    private final UsuarioService usuarioService;

    public CadastrarFuncionarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public void executar(br.com.tonspersonalizados.dto.usuarios.FuncionarioRequestDto dto) {
        usuarioService.cadastrarFuncionario(dto);
    }
}
