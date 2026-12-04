package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class AtualizarMetaSemanalUseCase {

    private final EmpresaService empresaService;

    public AtualizarMetaSemanalUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Empresa executar(java.math.BigDecimal novoValor) {
        return empresaService.atualizarMetaSemanalGrafica(novoValor);
    }
}
