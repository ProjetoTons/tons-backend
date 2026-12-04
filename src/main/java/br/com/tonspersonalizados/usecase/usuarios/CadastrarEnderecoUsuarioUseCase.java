package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class CadastrarEnderecoUsuarioUseCase {

    private final UsuarioService usuarioService;

    public CadastrarEnderecoUsuarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Endereco executar(br.com.tonspersonalizados.dto.usuarios.EnderecoRequestDto dto, Long id) {
        return usuarioService.cadastrarEnderecoUsuario(dto, id);
    }
}
