package br.com.tonspersonalizados.usecase.dashboard;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.dashboard.DashboardService;

@Component
public class CalcularKpisDashboardUseCase {

    private final DashboardService dashboardService;

    public CalcularKpisDashboardUseCase(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public br.com.tonspersonalizados.dto.dashboard.KpisDashboardDto executar(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return dashboardService.calcularKpis(startDate, endDate);
    }
}
