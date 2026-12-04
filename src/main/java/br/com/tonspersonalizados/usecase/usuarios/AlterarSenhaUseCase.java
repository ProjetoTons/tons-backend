package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.AutenticacaoService;

@Component
public class AlterarSenhaUseCase {

    private final AutenticacaoService autenticacaoService;

    public AlterarSenhaUseCase(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    public void executar(Long userId, String senhaAtual, String novaSenha) {
        autenticacaoService.alterarSenha(userId, senhaAtual, novaSenha);
    }
}
