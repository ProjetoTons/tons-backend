package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.AutenticacaoService;

@Component
public class ResetarSenhaUseCase {

    private final AutenticacaoService autenticacaoService;

    public ResetarSenhaUseCase(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    public void executar(String token, String novaSenha) {
        autenticacaoService.resetarSenha(token, novaSenha);
    }
}
