package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class CadastrarEmpresaUseCase {

    private final EmpresaService empresaService;

    public CadastrarEmpresaUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Empresa executar(br.com.tonspersonalizados.dto.usuarios.EmpresaRequestDto dto) {
        return empresaService.cadastrarEmpresa(dto);
    }
}
