package br.com.tonspersonalizados.event;

import br.com.tonspersonalizados.dto.notificacoes.NotificacaoDto;
import br.com.tonspersonalizados.entity.pedidos.Pedido;
import br.com.tonspersonalizados.entity.usuarios.Login;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import br.com.tonspersonalizados.service.notificacoes.NotificacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PedidoNotificacaoListener")
class PedidoNotificacaoListenerTest {

    @Mock private NotificacaoService notificacaoService;
    private PedidoNotificacaoListener listener;

    @BeforeEach
    void setUp() {
        listener = new PedidoNotificacaoListener(
                notificacaoService, "https://tons.example.com");
    }

    private EtapaAvancadaEvent criarEvento(String email) {
        Usuario cliente = new Usuario();
        cliente.setNome("João");
        if (email != null) {
            Login login = new Login();
            login.setEmail(email);
            cliente.setLogin(login);
        }

        Pedido pedido = new Pedido();
        pedido.setNumPedido("PED-001");
        pedido.setUsuarioCliente(cliente);

        return new EtapaAvancadaEvent(pedido, "Produção", "Em andamento");
    }

    @Test
    @DisplayName("Deve enviar e-mail com link para acompanhar o pedido")
    void deveEnviarEmailComLinkDoPedido() {
        EtapaAvancadaEvent event = criarEvento("joao@email.com");

        listener.onEtapaAvancada(event);

        ArgumentCaptor<NotificacaoDto> notificacao = ArgumentCaptor.forClass(NotificacaoDto.class);
        verify(notificacaoService).enviarEmail(notificacao.capture());
        assertEquals("joao@email.com", notificacao.getValue().getDestinatario());
        assertEquals("Pedido #PED-001 - Atualização de etapa", notificacao.getValue().getAssunto());
        assertTrue(notificacao.getValue().getCorpo().contains("https://tons.example.com/meus-pedidos"));
    }

    @Test
    @DisplayName("Não deve enviar email quando login é null")
    void naoDeveEnviarEmailSemLogin() {
        EtapaAvancadaEvent event = criarEvento(null);

        listener.onEtapaAvancada(event);

        verify(notificacaoService, never()).enviarEmail(any());
    }

    @Test
    @DisplayName("Deve continuar fluxo mesmo quando email falhar")
    void deveContinuarQuandoEmailFalhar() {
        EtapaAvancadaEvent event = criarEvento("joao@email.com");
        doThrow(new RuntimeException("Falha")).when(notificacaoService).enviarEmail(any());

        listener.onEtapaAvancada(event);

        verify(notificacaoService).enviarEmail(any(NotificacaoDto.class));
    }
}
