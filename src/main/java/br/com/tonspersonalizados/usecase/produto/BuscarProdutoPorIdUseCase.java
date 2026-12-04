package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class BuscarProdutoPorIdUseCase {

    private final ProdutoService produtoService;

    public BuscarProdutoPorIdUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public br.com.tonspersonalizados.entity.produtos.Produto executar(Long id) {
        return produtoService.buscarPorId(id);
    }
}
