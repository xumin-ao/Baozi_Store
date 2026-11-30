package br.com.baozi.controller;

import br.com.baozi.model.Produto;
import br.com.baozi.repository.ProdutoRepository;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    private final ProdutoRepository produtos;

    public ProdutoController(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    public record Cadastro(
        @NotBlank @Size(max = 255) String nome,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal preco,
        @NotNull Boolean estoque
    ) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Produto criar(@Valid @RequestBody Cadastro dados) {
        return produtos.save(new Produto(dados.nome(), dados.preco(), dados.estoque()));
    }

    @GetMapping
    public List<Produto> listar() {
        return produtos.findAll();
    }

    @GetMapping("/{id}")
    public Produto consultar(@PathVariable Long id) {
        return produtos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto inexistente"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {
        produtos.delete(consultar(id));
        produtos.flush();
    }
}
