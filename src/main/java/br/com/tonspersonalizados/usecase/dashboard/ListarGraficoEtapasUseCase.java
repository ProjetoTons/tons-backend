package br.com.tonspersonalizados.usecase.dashboard;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.dashboard.DashboardService;

@Component
public class ListarGraficoEtapasUseCase {

    private final DashboardService dashboardService;

    public ListarGraficoEtapasUseCase(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.dashboard.GraficoEtapaDto> executar(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return dashboardService.graficoEtapas(startDate, endDate);
    }
}
