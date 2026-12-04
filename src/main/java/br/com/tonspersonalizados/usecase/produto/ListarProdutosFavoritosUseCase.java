package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class ListarProdutosFavoritosUseCase {

    private final ProdutoService produtoService;

    public ListarProdutosFavoritosUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public java.util.List<br.com.tonspersonalizados.entity.produtos.Produto> executar(Long idUsuario) {
        return produtoService.listarFavoritos(idUsuario);
    }
}
