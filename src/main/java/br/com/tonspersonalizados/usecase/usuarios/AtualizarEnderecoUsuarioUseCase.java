package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.UsuarioService;

@Component
public class AtualizarEnderecoUsuarioUseCase {

    private final UsuarioService usuarioService;

    public AtualizarEnderecoUsuarioUseCase(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Endereco executar(br.com.tonspersonalizados.dto.usuarios.EnderecoRequestDto dto, Long id) {
        return usuarioService.atualizarEndereco(dto, id);
    }
}
