package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class BuscarPedidoPorIdUseCase {

    private final PedidoService pedidoService;

    public BuscarPedidoPorIdUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(Integer id) {
        return pedidoService.buscarPorId(id);
    }
}
