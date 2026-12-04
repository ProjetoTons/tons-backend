package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class CriarPedidoUseCase {

    private final PedidoService pedidoService;

    public CriarPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(br.com.tonspersonalizados.dto.pedidos.PedidoRequestDto request) {
        return pedidoService.criarPedido(request);
    }
}
