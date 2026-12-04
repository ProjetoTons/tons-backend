package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class CancelarPedidoUseCase {

    private final PedidoService pedidoService;

    public CancelarPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(Integer id, String motivo) {
        return pedidoService.cancelarPedido(id, motivo);
    }
}
