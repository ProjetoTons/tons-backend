package br.com.tonspersonalizados.usecase.usuarios;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.usuarios.AcessoService;

@Component
public class ListarAcessosUseCase {

    private final AcessoService acessoService;

    public ListarAcessosUseCase(AcessoService acessoService) {
        this.acessoService = acessoService;
    }

    public java.util.List<br.com.tonspersonalizados.entity.usuarios.Acesso> executar() {
        return acessoService.listarTodos();
    }
}
