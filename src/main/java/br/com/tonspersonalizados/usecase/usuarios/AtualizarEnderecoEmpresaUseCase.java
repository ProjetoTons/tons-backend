package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.EmpresaService;

@Component
public class AtualizarEnderecoEmpresaUseCase {

    private final EmpresaService empresaService;

    public AtualizarEnderecoEmpresaUseCase(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    public br.com.tonspersonalizados.entity.usuarios.Endereco executar(br.com.tonspersonalizados.dto.usuarios.EnderecoRequestDto dto, Long id) {
        return empresaService.atualizarEndereco(dto, id);
    }
}
