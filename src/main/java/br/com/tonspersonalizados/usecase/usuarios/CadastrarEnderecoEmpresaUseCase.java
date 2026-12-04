package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class CadastrarEnderecoEmpresaUseCase {

    private final EmpresaService empresaService;

    public CadastrarEnderecoEmpresaUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Endereco executar(br.com.tonspersonalizados.dto.usuarios.EnderecoRequestDto dto, Long id) {
        return empresaService.cadastrarEnderecoEmpresa(dto, id);
    }
}
