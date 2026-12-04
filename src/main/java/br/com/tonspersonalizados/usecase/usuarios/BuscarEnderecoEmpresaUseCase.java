package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class BuscarEnderecoEmpresaUseCase {

    private final EmpresaService empresaService;

    public BuscarEnderecoEmpresaUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Endereco executar(Long id) {
        return empresaService.buscarEndereco(id);
    }
}
