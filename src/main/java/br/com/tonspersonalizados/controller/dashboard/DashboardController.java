package br.com.tonspersonalizados.controller.dashboard;

import br.com.tonspersonalizados.dto.dashboard.*;
import br.com.tonspersonalizados.usecase.dashboard.CalcularKpisDashboardUseCase;
import br.com.tonspersonalizados.usecase.dashboard.ListarGraficoEtapasUseCase;
import br.com.tonspersonalizados.usecase.dashboard.ListarPerformanceFuncionariosUseCase;
import br.com.tonspersonalizados.usecase.dashboard.ListarSubEtapasUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "Dashboard", description = "Endpoints de estatísticas da dashboard")
@SecurityRequirement(name = "Bearer")
public class DashboardController {

    private final CalcularKpisDashboardUseCase calcularKpisDashboardUseCase;
    private final ListarGraficoEtapasUseCase listarGraficoEtapasUseCase;
    private final ListarSubEtapasUseCase listarSubEtapasUseCase;
    private final ListarPerformanceFuncionariosUseCase listarPerformanceFuncionariosUseCase;

    public DashboardController(CalcularKpisDashboardUseCase calcularKpisDashboardUseCase,
            ListarGraficoEtapasUseCase listarGraficoEtapasUseCase,
            ListarSubEtapasUseCase listarSubEtapasUseCase,
            ListarPerformanceFuncionariosUseCase listarPerformanceFuncionariosUseCase) {
        this.calcularKpisDashboardUseCase = calcularKpisDashboardUseCase;
        this.listarGraficoEtapasUseCase = listarGraficoEtapasUseCase;
        this.listarSubEtapasUseCase = listarSubEtapasUseCase;
        this.listarPerformanceFuncionariosUseCase = listarPerformanceFuncionariosUseCase;
    }

    @GetMapping("/kpis")
    @Operation(summary = "KPIs da dashboard", description = "Retorna totais, contagem por status no período.")
    public ResponseEntity<KpisDashboardDto> getKpis(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(calcularKpisDashboardUseCase.executar(startDate, endDate));
    }

    @GetMapping("/grafico-etapas")
    @Operation(summary = "Pedidos agrupados por macro-etapa", description = "Quantidade e valor por etapa no período.")
    public ResponseEntity<List<GraficoEtapaDto>> getGraficoEtapas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(listarGraficoEtapasUseCase.executar(startDate, endDate));
    }

    @GetMapping("/grafico-etapas/{etapa}")
    @Operation(summary = "Sub-etapas de uma macro-etapa (drill-down)", description = "Retorna sub-status de uma etapa específica.")
    public ResponseEntity<List<SubEtapaDto>> getSubEtapas(
            @PathVariable String etapa,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(listarSubEtapasUseCase.executar(etapa, startDate, endDate));
    }

    @GetMapping("/performance-funcionarios")
    @Operation(summary = "Performance de funcionários por macro-etapa", description = "Contagem de tarefas por funcionário e etapa.")
    public ResponseEntity<List<PerformanceFuncionarioDto>> getPerformance(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(listarPerformanceFuncionariosUseCase.executar(startDate, endDate));
    }
}
