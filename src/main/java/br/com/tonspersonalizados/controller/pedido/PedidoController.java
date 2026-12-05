package br.com.tonspersonalizados.controller.pedido;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.tonspersonalizados.dto.pedidos.CancelamentoPedidoRequestDto;
import br.com.tonspersonalizados.dto.pedidos.EtapaRequestDto;
import br.com.tonspersonalizados.dto.pedidos.HistoricoEtapaResponseDto;
import br.com.tonspersonalizados.dto.pedidos.PedidoRequestDto;
import br.com.tonspersonalizados.dto.pedidos.PedidoResponseDto;
import br.com.tonspersonalizados.entity.pedidos.EtapaPedido;
import br.com.tonspersonalizados.service.pedido.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Gerenciamento de pedidos da gráfica")
@SecurityRequirement(name = "Bearer")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('Adm')")
    @Operation(summary = "Criar pedido completo com itens")
    public ResponseEntity<PedidoResponseDto> criarPedido(@Valid @RequestBody PedidoRequestDto request) {
        return ResponseEntity.status(201).body(pedidoService.criarPedido(request));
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean todasEtapas = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "Adm".equals(authority.getAuthority()));
        List<String> etapasPermitidas = determinarEtapasPermitidas(authentication, todasEtapas);

        return ResponseEntity.ok(pedidoService.listarTodos(
                pageable, etapa, status, busca, responsavelId, somenteAtivos, etapasPermitidas, todasEtapas));
    }

    private List<String> determinarEtapasPermitidas(Authentication authentication, boolean todasEtapas) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário sem acesso às etapas dos pedidos.");
        }
        if (todasEtapas) {
            return List.of(
                    EtapaPedido.DESIGN,
                    EtapaPedido.PRODUCAO,
                    EtapaPedido.EMBALAGEM,
                    EtapaPedido.LOGISTICA,
                    EtapaPedido.FINALIZADOS).stream()
                    .map(etapa -> etapa.getLabel().toLowerCase(Locale.ROOT))
                    .toList();
        }

        List<String> etapas = authentication.getAuthorities().stream()
                .map(authority -> switch (authority.getAuthority()) {
                    case "Design" -> EtapaPedido.DESIGN.getLabel();
                    case "Produção" -> EtapaPedido.PRODUCAO.getLabel();
                    case "Embalagem" -> EtapaPedido.EMBALAGEM.getLabel();
                    case "Logística" -> EtapaPedido.LOGISTICA.getLabel();
                    case "Finalizados" -> EtapaPedido.FINALIZADOS.getLabel();
                    default -> null;
                })
                .filter(etapa -> etapa != null)
                .map(etapa -> etapa.toLowerCase(Locale.ROOT))
                .distinct()
                .toList();

        if (etapas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário sem acesso às etapas dos pedidos.");
        }
        return etapas;
    }

    @GetMapping("/meus")
    @Operation(summary = "Listar pedidos em andamento do cliente autenticado")
    public ResponseEntity<List<PedidoResponseDto>> meusPedidos() {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(pedidoService.listarMeusPedidosEmAndamento(idCliente));
    }

    @GetMapping("/meus/historico")
    @Operation(summary = "Listar pedidos finalizados do cliente autenticado")
    public ResponseEntity<List<PedidoResponseDto>> meusPedidosHistorico() {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(pedidoService.listarMeusPedidosFinalizados(idCliente));
    }

    @GetMapping("/meus/historico/paginado")
    @Operation(summary = "Listar histórico paginado do cliente autenticado")
    public ResponseEntity<Page<PedidoResponseDto>> meusPedidosHistoricoPaginado(
            @RequestParam(defaultValue = "TODOS") String filtro,
            @PageableDefault(size = 20) Pageable pageable) {
        Integer idCliente = getUsuarioAutenticadoId();
        return ResponseEntity.ok(pedidoService.listarMeuHistoricoPaginado(idCliente, filtro, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID com itens")
    public ResponseEntity<PedidoResponseDto> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @PostMapping("/{id}/etapas")
    @Operation(summary = "Avançar/voltar etapa do pedido")
    public ResponseEntity<PedidoResponseDto> avancarEtapa(
            @PathVariable Integer id, @Valid @RequestBody EtapaRequestDto request) {
        return ResponseEntity.ok(pedidoService.avancarEtapa(id, request));
    }

    @PatchMapping("/{id}/responsavel")
    @Operation(summary = "Atribui responsável")
    public ResponseEntity<PedidoResponseDto> atribuirResponsavel(
            @PathVariable Integer id, @RequestParam Long idResponsavel) {
        return ResponseEntity.ok(pedidoService.atribuirResponsavel(id, idResponsavel));
    }

    @GetMapping("/{id}/etapas")
    @Operation(summary = "Histórico de etapas do pedido")
    public ResponseEntity<List<HistoricoEtapaResponseDto>> listarHistorico(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoService.listarHistorico(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pedido completo com itens")
    public ResponseEntity<PedidoResponseDto> atualizarPedido(
            @PathVariable Integer id, @Valid @RequestBody PedidoRequestDto request) {
        return ResponseEntity.ok(pedidoService.atualizarPedido(id, request));
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<PedidoResponseDto> cancelarPedido(
            @PathVariable Integer id, @Valid @RequestBody CancelamentoPedidoRequestDto request) {
        return ResponseEntity.ok(pedidoService.cancelarPedido(id, request.getMotivo()));
    }

    private Integer getUsuarioAutenticadoId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) auth.getDetails();
        return userId.intValue();
    }
}