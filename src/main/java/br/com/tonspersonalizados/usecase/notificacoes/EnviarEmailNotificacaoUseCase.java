package br.com.tonspersonalizados.usecase.notificacoes;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.notificacoes.NotificacaoService;

@Component
public class EnviarEmailNotificacaoUseCase {

    private final NotificacaoService notificacaoService;

    public EnviarEmailNotificacaoUseCase(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    public void executar(br.com.tonspersonalizados.dto.notificacoes.NotificacaoDto dto) {
        notificacaoService.enviarEmail(dto);
    }
}
