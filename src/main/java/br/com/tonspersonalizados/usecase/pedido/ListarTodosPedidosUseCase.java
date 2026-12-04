package br.com.tonspersonalizados.usecase.pedido;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.pedido.PedidoService;

@Component
public class ListarTodosPedidosUseCase {

    private final PedidoService pedidoService;

    public ListarTodosPedidosUseCase(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public org.springframework.data.domain.Page<br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto> executar(org.springframework.data.domain.Pageable pageable, String etapa, String status, String busca, Long responsavelId, boolean somenteAtivos) {
        return pedidoService.listarTodos(pageable, etapa, status, busca, responsavelId, somenteAtivos);
    }
}
