package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class ListarEmpresasUseCase {

    private final EmpresaService empresaService;

    public ListarEmpresasUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public java.util.List<br.com.tonspersonalizados.entity.usuarios.Empresa> executar() {
        return empresaService.listarTodos();
    }
}
