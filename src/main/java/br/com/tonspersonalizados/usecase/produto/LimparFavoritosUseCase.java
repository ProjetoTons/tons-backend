package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class LimparFavoritosUseCase {

    private final ProdutoService produtoService;

    public LimparFavoritosUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public void executar(Long idUsuario) {
        produtoService.limparFavoritos(idUsuario);
    }
}
