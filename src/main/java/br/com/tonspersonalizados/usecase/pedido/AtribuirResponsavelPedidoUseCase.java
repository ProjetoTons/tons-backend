package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class AtribuirResponsavelPedidoUseCase {

    private final PedidoService pedidoService;

    public AtribuirResponsavelPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto executar(Integer id, Long idResponsavel) {
        return pedidoService.atribuirResponsavel(id, idResponsavel);
    }
}
