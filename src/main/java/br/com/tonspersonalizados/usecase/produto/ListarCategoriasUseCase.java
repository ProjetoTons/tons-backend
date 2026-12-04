package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.CategoriaProdutoService;

@Component
public class ListarCategoriasUseCase {

    private final CategoriaProdutoService categoriaProdutoService;

    public ListarCategoriasUseCase(CategoriaProdutoService categoriaProdutoService) {
        this.categoriaProdutoService = categoriaProdutoService;
    }

    public java.util.List<br.com.tonspersonalizados.entity.produtos.CategoriaProduto> executar() {
        return categoriaProdutoService.listarTodos();
    }
}
