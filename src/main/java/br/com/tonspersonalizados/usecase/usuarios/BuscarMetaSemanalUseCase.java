package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class BuscarMetaSemanalUseCase {

    private final EmpresaService empresaService;

    public BuscarMetaSemanalUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Empresa executar() {
        return empresaService.buscarGrafica();
    }
}
