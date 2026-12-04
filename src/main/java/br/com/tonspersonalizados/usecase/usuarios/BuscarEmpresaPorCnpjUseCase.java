package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class BuscarEmpresaPorCnpjUseCase {

    private final EmpresaService empresaService;

    public BuscarEmpresaPorCnpjUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Empresa executar(String cnpj) {
        return empresaService.buscarPorCnpj(cnpj);
    }
}
