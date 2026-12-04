package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class ListarHistoricoPaginadoUseCase {

    private final PedidoService pedidoService;

    public ListarHistoricoPaginadoUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public org.springframework.data.domain.Page<br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto> executar(Integer idCliente, String filtro, org.springframework.data.domain.Pageable pageable) {
        return pedidoService.listarMeuHistoricoPaginado(idCliente, filtro, pageable);
    }
}
