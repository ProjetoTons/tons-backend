package br.com.tonspersonalizados.controller.notificacoes;

import br.com.tonspersonalizados.dto.notificacoes.NotificacaoDto;
import br.com.tonspersonalizados.usecase.notificacoes.EnviarEmailNotificacaoUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoControllerTest {

    @Mock
    private EnviarEmailNotificacaoUseCase enviarEmailNotificacaoUseCase;

    @InjectMocks
    private NotificacaoController controller;

    @Nested
    @DisplayName("enviarEmail")
    class EnviarEmailTest {

        @Test
        @DisplayName("Deve retornar 200 quando solicitação for enfileirada")
        void deveRetornarOkQuandoSolicitacaoForEnfileirada() {
            NotificacaoDto dto = new NotificacaoDto();

            doNothing().when(enviarEmailNotificacaoUseCase).executar(dto);

            ResponseEntity<String> resposta = controller.enviarEmail(dto);

            assertEquals(200, resposta.getStatusCode().value());
            assertEquals("Solicitação de envio de e-mail enfileirada.", resposta.getBody());

            verify(enviarEmailNotificacaoUseCase).executar(dto);
        }

        @Test
        @DisplayName("Deve retornar 500 quando ocorrer erro ao enviar e-mail")
        void deveRetornarErroQuandoFalharAoEnviarEmail() {
            NotificacaoDto dto = new NotificacaoDto();

            doThrow(new RuntimeException("SMTP indisponível"))
                    .when(enviarEmailNotificacaoUseCase)
                    .executar(dto);

            ResponseEntity<String> resposta = controller.enviarEmail(dto);

            assertEquals(500, resposta.getStatusCode().value());
            assertEquals("Nao foi possivel enviar o e-mail", resposta.getBody());

            verify(enviarEmailNotificacaoUseCase).executar(dto);
        }
    }
}