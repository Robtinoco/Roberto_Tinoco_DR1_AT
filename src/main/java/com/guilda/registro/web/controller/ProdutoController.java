package com.guilda.registro.web.controller;

import com.guilda.registro.domain.elastic.document.ProdutoLoja;
import com.guilda.registro.domain.elastic.service.ProdutoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/busca/nome")
    public List<ProdutoLoja> buscarPorNome(@RequestParam String termo) {
        return produtoService.buscarPorNome(termo);
    }

    @GetMapping("/busca/descricao")
    public List<ProdutoLoja> buscarPorDescricao(@RequestParam String termo) {
        return produtoService.buscarPorDescricao(termo);
    }

    @GetMapping("/busca/frase")
    public List<ProdutoLoja> buscarFraseExata(@RequestParam String termo) {
        return produtoService.buscarFraseExata(termo);
    }

    @GetMapping("/busca/fuzzy")
    public List<ProdutoLoja> buscarFuzzy(@RequestParam String termo) {
        return produtoService.buscarFuzzy(termo);
    }

    @GetMapping("/busca/multicampos")
    public List<ProdutoLoja> buscarMulticampos(@RequestParam String termo) {
        return produtoService.buscarMulticampos(termo);
    }

    @GetMapping("/busca/com-filtro")
    public List<ProdutoLoja> buscarComFiltroCategoria(@RequestParam String termo, @RequestParam String categoria) {
        return produtoService.buscarComFiltroCategoria(termo, categoria);
    }

    @GetMapping("/busca/faixa-preco")
    public List<ProdutoLoja> buscarPorFaixaPreco(@RequestParam Double min, @RequestParam Double max) {
        return produtoService.buscarPorFaixaPreco(min, max);
    }

    @GetMapping("/busca/avancada")
    public List<ProdutoLoja> buscarAvancada(@RequestParam String categoria,
                                            @RequestParam String raridade,
                                            @RequestParam Double min,
                                            @RequestParam Double max) {
        return produtoService.buscarAvancada(categoria, raridade, min, max);
    }

    @GetMapping("/agregacoes/por-categoria")
    public Map<String, Long> agregacaoPorCategoria() {
        return produtoService.agregarPorCategoria();
    }

    @GetMapping("/agregacoes/por-raridade")
    public Map<String, Long> agregacaoPorRaridade() {
        return produtoService.agregarPorRaridade();
    }

    @GetMapping("/agregacoes/preco-medio")
    public Double agregacaoPrecoMedio() {
        return produtoService.precoMedio();
    }

    @GetMapping("/agregacoes/faixas-preco")
    public Map<String, Long> agregacaoFaixasPreco() {
        return produtoService.agregacaoFaixasPreco();
    }
}
