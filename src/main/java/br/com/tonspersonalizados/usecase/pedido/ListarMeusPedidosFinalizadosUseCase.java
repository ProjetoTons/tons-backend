package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class ListarMeusPedidosFinalizadosUseCase {

    private final PedidoService pedidoService;

    public ListarMeusPedidosFinalizadosUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto> executar(Integer idCliente) {
        return pedidoService.listarMeusPedidosFinalizados(idCliente);
    }
}
