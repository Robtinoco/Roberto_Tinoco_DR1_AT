package com.guilda.registro.domain.elastic.service;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationRange;
import com.guilda.registro.domain.elastic.document.ProdutoLoja;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregation;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProdutoService {

    private final ElasticsearchOperations elasticsearchOperations;

    public ProdutoService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public List<ProdutoLoja> buscarPorNome(String termo) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.match(m -> m.field("nome").query(termo)))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarPorDescricao(String termo) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.match(m -> m.field("descricao").query(termo)))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarFraseExata(String termo) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.matchPhrase(m -> m.field("descricao").query(termo)))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarFuzzy(String termo) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.match(m -> m.field("nome").query(termo).fuzziness("AUTO")))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarMulticampos(String termo) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.multiMatch(m -> m.fields("nome", "descricao").query(termo)))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarComFiltroCategoria(String termo, String categoria) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .must(m -> m.match(ma -> ma.field("descricao").query(termo)))
                        .filter(f -> f.term(t -> t.field("categoria").value(categoria)))
                ))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarPorFaixaPreco(Double min, Double max) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.range(r -> r.number(n -> n.field("preco").gte(min).lte(max))))
                .build();
        return executarQuery(query);
    }

    public List<ProdutoLoja> buscarAvancada(String categoria, String raridade, Double min, Double max) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .filter(f -> f.term(t -> t.field("categoria").value(categoria)))
                        .filter(f -> f.term(t -> t.field("raridade").value(raridade)))
                        .filter(f -> f.range(r -> r.number(n -> n.field("preco").gte(min).lte(max))))
                ))
                .build();
        return executarQuery(query);
    }

    private List<ProdutoLoja> executarQuery(NativeQuery query) {
        SearchHits<ProdutoLoja> hits = elasticsearchOperations.search(query, ProdutoLoja.class);
        return hits.getSearchHits().stream().map(h -> h.getContent()).collect(Collectors.toList());
    }

    public Map<String, Long> agregarPorCategoria() {
        NativeQuery query = NativeQuery.builder()
                .withAggregation("por_categoria", Aggregation.of(a -> a.terms(t -> t.field("categoria"))))
                .build();
        SearchHits<ProdutoLoja> hits = elasticsearchOperations.search(query, ProdutoLoja.class);
        @SuppressWarnings("unchecked")
        List<ElasticsearchAggregation> aggs = (List<ElasticsearchAggregation>) hits.getAggregations().aggregations();
        ElasticsearchAggregation agg = aggs.get(0);
        Map<String, Long> map = new HashMap<>();
        agg.aggregation().getAggregate().sterms().buckets().array().forEach(b ->
            map.put(b.key().stringValue(), b.docCount())
        );
        return map;
    }

    public Map<String, Long> agregarPorRaridade() {
        NativeQuery query = NativeQuery.builder()
                .withAggregation("por_raridade", Aggregation.of(a -> a.terms(t -> t.field("raridade"))))
                .build();
        SearchHits<ProdutoLoja> hits = elasticsearchOperations.search(query, ProdutoLoja.class);
        @SuppressWarnings("unchecked")
        List<ElasticsearchAggregation> aggs = (List<ElasticsearchAggregation>) hits.getAggregations().aggregations();
        ElasticsearchAggregation agg = aggs.get(0);
        Map<String, Long> map = new HashMap<>();
        agg.aggregation().getAggregate().sterms().buckets().array().forEach(b ->
            map.put(b.key().stringValue(), b.docCount())
        );
        return map;
    }

    public Double precoMedio() {
        NativeQuery query = NativeQuery.builder()
                .withAggregation("preco_medio", Aggregation.of(a -> a.avg(av -> av.field("preco"))))
                .build();
        SearchHits<ProdutoLoja> hits = elasticsearchOperations.search(query, ProdutoLoja.class);
        @SuppressWarnings("unchecked")
        List<ElasticsearchAggregation> aggs = (List<ElasticsearchAggregation>) hits.getAggregations().aggregations();
        ElasticsearchAggregation agg = aggs.get(0);
        return agg.aggregation().getAggregate().avg().value();
    }

    public Map<String, Long> agregacaoFaixasPreco() {
        NativeQuery query = NativeQuery.builder()
                .withAggregation("faixas", Aggregation.of(a -> a.range(r -> r.field("preco").ranges(
                        List.of(
                                AggregationRange.of(ar -> ar.to(100.0)),
                                AggregationRange.of(ar -> ar.from(100.0).to(300.0)),
                                AggregationRange.of(ar -> ar.from(300.0).to(700.0)),
                                AggregationRange.of(ar -> ar.from(700.0))
                        )
                ))))
                .build();
        SearchHits<ProdutoLoja> hits = elasticsearchOperations.search(query, ProdutoLoja.class);
        @SuppressWarnings("unchecked")
        List<ElasticsearchAggregation> aggs = (List<ElasticsearchAggregation>) hits.getAggregations().aggregations();
        ElasticsearchAggregation agg = aggs.get(0);
        Map<String, Long> map = new HashMap<>();
        agg.aggregation().getAggregate().range().buckets().array().forEach(b ->
            map.put(b.key() != null ? b.key() : "Faixa", b.docCount())
        );
        return map;
    }
}
