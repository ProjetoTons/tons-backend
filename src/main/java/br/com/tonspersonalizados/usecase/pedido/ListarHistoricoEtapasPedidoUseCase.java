package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class ListarHistoricoEtapasPedidoUseCase {

    private final PedidoService pedidoService;

    public ListarHistoricoEtapasPedidoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.pedidos.HistoricoEtapaResponseDto> executar(Integer id) {
        return pedidoService.listarHistorico(id);
    }
}
