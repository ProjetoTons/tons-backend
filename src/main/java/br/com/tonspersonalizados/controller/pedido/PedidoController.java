package br.com.tonspersonalizados.controller.pedido;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.tonspersonalizados.dto.pedidos.CancelamentoPedidoRequestDto;
import br.com.tonspersonalizados.dto.pedidos.EtapaRequestDto;
import br.com.tonspersonalizados.dto.pedidos.HistoricoEtapaResponseDto;
import br.com.tonspersonalizados.dto.pedidos.PedidoRequestDto;
import br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto;
import br.com.tonspersonalizados.usecase.pedido.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Gerenciamento de pedidos da gráfica")
@SecurityRequirement(name = "Bearer")
public class PedidoController {

    private final CriarPedidoUseCase criarPedidoUseCase;
    private final ListarTodosPedidosUseCase listarTodosPedidosUseCase;
    private final ListarMeusPedidosEmAndamentoUseCase listarMeusPedidosEmAndamentoUseCase;
    private final ListarMeusPedidosFinalizadosUseCase listarMeusPedidosFinalizadosUseCase;
    private final ListarHistoricoPaginadoUseCase listarHistoricoPaginadoUseCase;
    private final BuscarPedidoPorIdUseCase buscarPedidoPorIdUseCase;
    private final AvancarEtapaPedidoUseCase avancarEtapaPedidoUseCase;
    private final AtribuirResponsavelPedidoUseCase atribuirResponsavelPedidoUseCase;
    private final ListarHistoricoEtapasPedidoUseCase listarHistoricoEtapasPedidoUseCase;
    private final AtualizarPedidoUseCase atualizarPedidoUseCase;
    private final CancelarPedidoUseCase cancelarPedidoUseCase;

    public PedidoController(CriarPedidoUseCase criarPedidoUseCase,
            ListarTodosPedidosUseCase listarTodosPedidosUseCase,
            ListarMeusPedidosEmAndamentoUseCase listarMeusPedidosEmAndamentoUseCase,
            ListarMeusPedidosFinalizadosUseCase listarMeusPedidosFinalizadosUseCase,
            ListarHistoricoPaginadoUseCase listarHistoricoPaginadoUseCase,
            BuscarPedidoPorIdUseCase buscarPedidoPorIdUseCase,
            AvancarEtapaPedidoUseCase avancarEtapaPedidoUseCase,
            AtribuirResponsavelPedidoUseCase atribuirResponsavelPedidoUseCase,
            ListarHistoricoEtapasPedidoUseCase listarHistoricoEtapasPedidoUseCase,
            AtualizarPedidoUseCase atualizarPedidoUseCase,
            CancelarPedidoUseCase cancelarPedidoUseCase) {
        this.criarPedidoUseCase = criarPedidoUseCase;
        this.listarTodosPedidosUseCase = listarTodosPedidosUseCase;
        this.listarMeusPedidosEmAndamentoUseCase = listarMeusPedidosEmAndamentoUseCase;
        this.listarMeusPedidosFinalizadosUseCase = listarMeusPedidosFinalizadosUseCase;
        this.listarHistoricoPaginadoUseCase = listarHistoricoPaginadoUseCase;
        this.buscarPedidoPorIdUseCase = buscarPedidoPorIdUseCase;
        this.avancarEtapaPedidoUseCase = avancarEtapaPedidoUseCase;
        this.atribuirResponsavelPedidoUseCase = atribuirResponsavelPedidoUseCase;
        this.listarHistoricoEtapasPedidoUseCase = listarHistoricoEtapasPedidoUseCase;
        this.atualizarPedidoUseCase = atualizarPedidoUseCase;
        this.cancelarPedidoUseCase = cancelarPedidoUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('Adm')")
    @Operation(summary = "Criar pedido completo com itens")
    public ResponseEntity<PedidoResponseDto> criarPedido(@Valid @RequestBody PedidoRequestDto request) {
        return ResponseEntity.status(201).body(criarPedidoUseCase.executar(request));
    }

    @GetMapping
    @Operation(summary = "Listar todos os pedidos")
    public ResponseEntity<Page<PedidoResponseDto>> listarTodos(
            @PageableDefault(size = 20, sort = "dataPedido", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String etapa,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Long responsavelId,
            @RequestParam(defaultValue = "false") boolean somenteAtivos) {
        return ResponseEntity.ok(listarTodosPedidosUseCase.executar(
                pageable, etapa, status, busca, responsavelId, somenteAtivos));
    }

    @GetMapping("/meus")
    @Operation(summary = "Listar pedidos em andamento do cliente autenticado")
    public ResponseEntity<List<PedidoResponseDto>> meusPedidos() {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(listarMeusPedidosEmAndamentoUseCase.executar(idCliente));
    }

    @GetMapping("/meus/historico")
    @Operation(summary = "Listar pedidos finalizados do cliente autenticado")
    public ResponseEntity<List<PedidoResponseDto>> meusPedidosHistorico() {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(listarMeusPedidosFinalizadosUseCase.executar(idCliente));
    }

    @GetMapping("/meus/historico/paginado")
    @Operation(summary = "Listar histórico paginado do cliente autenticado")
    public ResponseEntity<Page<PedidoResponseDto>> meusPedidosHistoricoPaginado(
            @RequestParam(defaultValue = "TODOS") String filtro,
            @PageableDefault(size = 20) Pageable pageable) {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(listarHistoricoPaginadoUseCase.executar(idCliente, filtro, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID com itens")
    public ResponseEntity<PedidoResponseDto> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(buscarPedidoPorIdUseCase.executar(id));
    }

    @PostMapping("/{id}/etapas")
    @Operation(summary = "Avançar/voltar etapa do pedido")
    public ResponseEntity<PedidoResponseDto> avancarEtapa(
            @PathVariable Integer id, @Valid @RequestBody EtapaRequestDto request) {
        return ResponseEntity.ok(avancarEtapaPedidoUseCase.executar(id, request));
    }

    @PatchMapping("/{id}/responsavel")
    @Operation(summary = "Atribui responsável")
    public ResponseEntity<PedidoResponseDto> atribuirResponsavel(
            @PathVariable Integer id, @RequestParam Long idResponsavel) {
        return ResponseEntity.ok(atribuirResponsavelPedidoUseCase.executar(id, idResponsavel));
    }

    @GetMapping("/{id}/etapas")
    @Operation(summary = "Histórico de etapas do pedido")
    public ResponseEntity<List<HistoricoEtapaResponseDto>> listarHistorico(@PathVariable Integer id) {
        return ResponseEntity.ok(listarHistoricoEtapasPedidoUseCase.executar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pedido completo com itens")
    public ResponseEntity<PedidoResponseDto> atualizarPedido(
            @PathVariable Integer id, @Valid @RequestBody PedidoRequestDto request) {
        return ResponseEntity.ok(atualizarPedidoUseCase.executar(id, request));
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<PedidoResponseDto> cancelarPedido(
            @PathVariable Integer id, @Valid @RequestBody CancelamentoPedidoRequestDto request) {
        return ResponseEntity.ok(cancelarPedidoUseCase.executar(id, request.getMotivo()));
    }

    private Integer getUsuarioAutenticadoId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) auth.getDetails();
        return userId.intValue();
    }
}