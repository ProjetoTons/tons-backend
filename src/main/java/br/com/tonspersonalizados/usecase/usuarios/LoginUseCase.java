package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.AutenticacaoService;

@Component
public class LoginUseCase {

    private final AutenticacaoService autenticacaoService;

    public LoginUseCase(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    public br.com.tonspersonalizados.dto.usuarios.UsuarioTokenDto executar(br.com.tonspersonalizados.dto.usuarios.LoginRequestDto loginDto) {
        return autenticacaoService.login(loginDto);
    }
}
