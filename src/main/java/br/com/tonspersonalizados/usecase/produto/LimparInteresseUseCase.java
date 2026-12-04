package br.com.tonspersonalizados.usecase.produto;

import org.springframework.stereotype.Component;
import br.com.tonspersonalizados.service.produto.ProdutoService;

@Component
public class LimparInteresseUseCase {

    private final ProdutoService produtoService;

    public LimparInteresseUseCase(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    public void executar(Long idUsuario) {
        produtoService.limparInteresse(idUsuario);
    }
}
