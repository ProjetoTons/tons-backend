package br.com.tonspersonalizados.controller.produto;


import br.com.tonspersonalizados.entity.produtos.Produto;
import br.com.tonspersonalizados.usecase.produto.*;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ListarProdutosUseCase listarProdutosUseCase;
    private final ListarProdutosPorCategoriaUseCase listarProdutosPorCategoriaUseCase;
    private final BuscarProdutoPorIdUseCase buscarProdutoPorIdUseCase;
    private final ListarProdutosInteressadosUseCase listarProdutosInteressadosUseCase;
    private final SalvarProdutoDeInteresseUseCase salvarProdutoDeInteresseUseCase;
    private final RemoverProdutoDeInteresseUseCase removerProdutoDeInteresseUseCase;
    private final LimparInteresseUseCase limparInteresseUseCase;
    private final ListarProdutosFavoritosUseCase listarProdutosFavoritosUseCase;
    private final FavoritarProdutoUseCase favoritarProdutoUseCase;
    private final RemoverProdutoFavoritadoUseCase removerProdutoFavoritadoUseCase;
    private final LimparFavoritosUseCase limparFavoritosUseCase;

    public ProdutoController(ListarProdutosUseCase listarProdutosUseCase,
            ListarProdutosPorCategoriaUseCase listarProdutosPorCategoriaUseCase,
            BuscarProdutoPorIdUseCase buscarProdutoPorIdUseCase,
            ListarProdutosInteressadosUseCase listarProdutosInteressadosUseCase,
            SalvarProdutoDeInteresseUseCase salvarProdutoDeInteresseUseCase,
            RemoverProdutoDeInteresseUseCase removerProdutoDeInteresseUseCase,
            LimparInteresseUseCase limparInteresseUseCase,
            ListarProdutosFavoritosUseCase listarProdutosFavoritosUseCase,
            FavoritarProdutoUseCase favoritarProdutoUseCase,
            RemoverProdutoFavoritadoUseCase removerProdutoFavoritadoUseCase,
            LimparFavoritosUseCase limparFavoritosUseCase) {
        this.listarProdutosUseCase = listarProdutosUseCase;
        this.listarProdutosPorCategoriaUseCase = listarProdutosPorCategoriaUseCase;
        this.buscarProdutoPorIdUseCase = buscarProdutoPorIdUseCase;
        this.listarProdutosInteressadosUseCase = listarProdutosInteressadosUseCase;
        this.salvarProdutoDeInteresseUseCase = salvarProdutoDeInteresseUseCase;
        this.removerProdutoDeInteresseUseCase = removerProdutoDeInteresseUseCase;
        this.limparInteresseUseCase = limparInteresseUseCase;
        this.listarProdutosFavoritosUseCase = listarProdutosFavoritosUseCase;
        this.favoritarProdutoUseCase = favoritarProdutoUseCase;
        this.removerProdutoFavoritadoUseCase = removerProdutoFavoritadoUseCase;
        this.limparFavoritosUseCase = limparFavoritosUseCase;
    }

    @GetMapping
    public ResponseEntity<List<Produto>> listarProdutos(){
        return ResponseEntity.status(200).body(listarProdutosUseCase.executar());
    }

    @GetMapping("/categorias/{idCategoria}")
    public ResponseEntity<List<Produto>> listarProdutosPorCategoria(@PathVariable Long idCategoria) {

        return ResponseEntity.status(200).body(listarProdutosPorCategoriaUseCase.executar(idCategoria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> listarProdutoPorId(@PathVariable Long id) {
        return ResponseEntity.status(200).body(buscarProdutoPorIdUseCase.executar(id));
    }

    @GetMapping("/interessados")
    public ResponseEntity<List<Produto>> listarProdutosInteressados(){
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        return ResponseEntity.status(200).body(listarProdutosInteressadosUseCase.executar(userId));
    }

    @PostMapping("/{idProduto}/interesse")
    public ResponseEntity<Void> salvarProdutoDeInteresse(@PathVariable Long idProduto) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        salvarProdutoDeInteresseUseCase.executar(idProduto, userId);
        return ResponseEntity.status(200).build();

    }

    @DeleteMapping("/{idProduto}/interesse")
    public ResponseEntity<Void> deletarProdutoDeInteresse(@PathVariable Long idProduto) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        removerProdutoDeInteresseUseCase.executar(idProduto, userId);
        return ResponseEntity.status(200).build();

    }

    @DeleteMapping("/interesse")
    public ResponseEntity<Void> limparInteresse() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        limparInteresseUseCase.executar(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favoritos")
    public ResponseEntity<List<Produto>> listarProdutosFavoritos(){
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        return ResponseEntity.status(200).body(listarProdutosFavoritosUseCase.executar(userId));
    }

    @PostMapping("/{idProduto}/favorito")
    public ResponseEntity<Void> favoritarProduto(@PathVariable Long idProduto) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        favoritarProdutoUseCase.executar(idProduto, userId);

        return ResponseEntity.status(204).build();
    }

    @DeleteMapping("/{idProduto}/favorito")
    public ResponseEntity<Void> removerProdutoFavoritado(@PathVariable Long idProduto) {

        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();

        removerProdutoFavoritadoUseCase.executar(idProduto, userId);

        return ResponseEntity.status(204).build();
    }

    @DeleteMapping("/favoritos")
    public ResponseEntity<Void> limparFavoritos() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        limparFavoritosUseCase.executar(userId);
        return ResponseEntity.noContent().build();
    }
}
