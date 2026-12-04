package br.com.tonspersonalizados.usecase.dashboard;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.dashboard.DashboardService;

@Component
public class ListarPerformanceFuncionariosUseCase {

    private final DashboardService dashboardService;

    public ListarPerformanceFuncionariosUseCase(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.dashboard.PerformanceFuncionarioDto> executar(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return dashboardService.performanceFuncionarios(startDate, endDate);
    }
}
