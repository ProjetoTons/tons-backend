package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class RemoverProdutoDeInteresseUseCase {

    private final ProdutoService produtoService;

    public RemoverProdutoDeInteresseUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public void executar(Long idProduto, Long idUsuario) {
        produtoService.removerProdutoInteressado(idProduto, idUsuario);
    }
}
