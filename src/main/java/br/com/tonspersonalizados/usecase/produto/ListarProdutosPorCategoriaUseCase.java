package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class ListarProdutosPorCategoriaUseCase {

    private final ProdutoService produtoService;

    public ListarProdutosPorCategoriaUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public java.util.List<br.com.tonspersonalizados.entity.produtos.Produto> executar(Long idCategoria) {
        return produtoService.obterProdutosPorCategoria(idCategoria);
    }
}
