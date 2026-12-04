package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class AtualizarPedidoUseCase {

    private final PedidoService pedidoService;

    public AtualizarPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(Integer id, br.com.tonspersonalizados.dto.pedidos.PedidoRequestDto request) {
        return pedidoService.atualizarPedido(id, request);
    }
}
