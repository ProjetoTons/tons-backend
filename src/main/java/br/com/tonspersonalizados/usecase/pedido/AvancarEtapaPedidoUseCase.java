package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class AvancarEtapaPedidoUseCase {

    private final PedidoService pedidoService;

    public AvancarEtapaPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(Integer id, br.com.tonspersonalizados.dto.pedidos.EtapaRequestDto request) {
        return pedidoService.avancarEtapa(id, request);
    }
}
