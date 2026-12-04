package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.AutenticacaoService;

@Component
public class EnviarEmailResetSenhaUseCase {

    private final AutenticacaoService autenticacaoService;

    public EnviarEmailResetSenhaUseCase(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    public void executar(String email) {
        autenticacaoService.enviarEmailResetSenha(email);
    }
}
