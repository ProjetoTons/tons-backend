package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class DeletarEnderecoEmpresaUseCase {

    private final EmpresaService empresaService;

    public DeletarEnderecoEmpresaUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public void executar(Long id) {
        empresaService.deletarEndereco(id);
    }
}
