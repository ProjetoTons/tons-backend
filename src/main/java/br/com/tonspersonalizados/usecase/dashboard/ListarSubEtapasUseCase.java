package br.com.tonspersonalizados.usecase.dashboard;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.dashboard.DashboardService;

@Component
public class ListarSubEtapasUseCase {

    private final DashboardService dashboardService;

    public ListarSubEtapasUseCase(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public java.util.List<br.com.tonspersonalizados.dto.dashboard.SubEtapaDto> executar(String etapa, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return dashboardService.subEtapasPorEtapa(etapa, startDate, endDate);
    }
}
