package com.guilda.registro.domain.aventura;

import com.guilda.registro.domain.aventura.entity.Aventureiro;
import com.guilda.registro.domain.aventura.entity.Missao;
import com.guilda.registro.domain.aventura.repository.AventureiroRepository;
import com.guilda.registro.domain.aventura.repository.MissaoRepository;
import com.guilda.registro.domain.aventura.repository.ParticipacaoMissaoRepository;
import com.guilda.registro.domain.aventura.repository.RankingParticipacaoProjection;
import com.guilda.registro.domain.aventura.repository.RelatorioMissaoProjection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de consultas e relatórios do domínio aventura.
 * Validam:
 * - Listagens com filtro
 * - Consulta detalhada
 * - Relatórios agregados
 * - Ranking de participação
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ConsultasAventuraTest {

    @Autowired
    private AventureiroRepository aventureiroRepository;

    @Autowired
    private MissaoRepository missaoRepository;

    @Autowired
    private ParticipacaoMissaoRepository participacaoMissaoRepository;

    // ========== Listagens com filtro ==========

    @Test
    void deveListarTodosAventureiros() {
        Page<Aventureiro> page = aventureiroRepository.findByFiltros(
                null, null, null,
                PageRequest.of(0, 10, Sort.by("id").ascending()));
        assertNotNull(page);
        System.out.println("=== Total aventureiros: " + page.getTotalElements() + " ===");
        page.getContent().forEach(a ->
                System.out.println("  ID=" + a.getId() + " | " + a.getNome()
                        + " | " + a.getClasse() + " | Nivel=" + a.getNivel()
                        + " | Ativo=" + a.getAtivo()));
    }

    @Test
    void deveListarAventureirosAtivos() {
        Page<Aventureiro> page = aventureiroRepository.findByFiltros(
                true, null, null,
                PageRequest.of(0, 10));
        assertNotNull(page);
        page.getContent().forEach(a -> assertTrue(a.getAtivo()));
        System.out.println("=== Aventureiros ativos: " + page.getTotalElements() + " ===");
    }

    @Test
    void deveListarAventureirosPorClasse() {
        Page<Aventureiro> page = aventureiroRepository.findByFiltros(
                null, com.guilda.registro.domain.aventura.entity.ClasseAventureiro.GUERREIRO, null,
                PageRequest.of(0, 10));
        assertNotNull(page);
        page.getContent().forEach(a -> assertEquals(com.guilda.registro.domain.aventura.entity.ClasseAventureiro.GUERREIRO, a.getClasse()));
        System.out.println("=== Guerreiros encontrados: " + page.getTotalElements() + " ===");
    }

    @Test
    void deveListarAventureirosPorNivelMinimo() {
        Page<Aventureiro> page = aventureiroRepository.findByFiltros(
                null, null, 5,
                PageRequest.of(0, 10));
        assertNotNull(page);
        page.getContent().forEach(a -> assertTrue(a.getNivel() >= 5));
        System.out.println("=== Aventureiros nivel >= 5: " + page.getTotalElements() + " ===");
    }

    @Test
    void deveBuscarPorNomeParcial() {
        Page<Aventureiro> page = aventureiroRepository.findByNomeContainingIgnoreCase(
                "a", PageRequest.of(0, 10, Sort.by("nome")));
        assertNotNull(page);
        System.out.println("=== Busca por nome contendo 'a': " + page.getTotalElements() + " ===");
        page.getContent().forEach(a -> System.out.println("  - " + a.getNome()));
    }

    // ========== Consulta detalhada ==========

    @Test
    void deveConsultarAventureiroPorId() {
        Page<Aventureiro> page = aventureiroRepository.findByFiltros(
                null, null, null, PageRequest.of(0, 1));
        if (!page.isEmpty()) {
            Aventureiro av = page.getContent().get(0);
            Aventureiro encontrado = aventureiroRepository.findById(av.getId()).orElse(null);
            assertNotNull(encontrado);
            assertEquals(av.getId(), encontrado.getId());
            System.out.println("=== Aventureiro ID=" + encontrado.getId() + " ===");
            System.out.println("  Nome: " + encontrado.getNome());
            System.out.println("  Classe: " + encontrado.getClasse());
            System.out.println("  Companheiro: " + (encontrado.getCompanheiro() != null ?
                    encontrado.getCompanheiro().getNome() : "Nenhum"));

            Long totalPart = participacaoMissaoRepository.countByAventureiroId(encontrado.getId());
            System.out.println("  Total participações: " + totalPart);
        }
    }

    // ========== Missões ==========

    @Test
    void deveListarMissoes() {
        Page<Missao> page = missaoRepository.findByFiltros(
                null, null, null, null,
                PageRequest.of(0, 10, Sort.by("id").ascending()));
        assertNotNull(page);
        System.out.println("=== Total missões: " + page.getTotalElements() + " ===");
        page.getContent().forEach(m ->
                System.out.println("  ID=" + m.getId() + " | " + m.getTitulo()
                        + " | Status=" + m.getStatus()
                        + " | Perigo=" + m.getNivelPerigo()));
    }

    @Test
    void deveConsultarMissaoComParticipantes() {
        Page<Missao> page = missaoRepository.findByFiltros(
                null, null, null, null, PageRequest.of(0, 1));
        if (!page.isEmpty()) {
            Missao missao = missaoRepository.findById(page.getContent().get(0).getId()).orElse(null);
            assertNotNull(missao);
            System.out.println("=== Missão ID=" + missao.getId() + " ===");
            System.out.println("  Título: " + missao.getTitulo());
            System.out.println("  Participantes: " + missao.getParticipacoes().size());
            missao.getParticipacoes().forEach(p ->
                    System.out.println("    - Aventureiro ID=" + p.getAventureiro().getId()
                            + " | Papel=" + p.getPapel()
                            + " | Recompensa=" + p.getRecompensaOuro()
                            + " | Destaque=" + p.getDestaque()));
        }
    }

    // ========== Relatórios agregados ==========

    @Test
    void deveGerarRankingParticipacao() {
        List<RankingParticipacaoProjection> ranking = participacaoMissaoRepository
                .rankingParticipacao(null, null);
        assertNotNull(ranking);
        System.out.println("=== Ranking de Participação ===");
        ranking.forEach(r ->
                System.out.println("  Aventureiro ID=" + r.getAventureiroId()
                        + " | " + r.getNome()
                        + " | Participações=" + r.getTotalParticipacoes()
                        + " | Recompensas=" + r.getSomaRecompensas()
                        + " | Destaques=" + r.getTotalDestaques()));
    }

    @Test
    void deveGerarRelatorioMissoesComMetricas() {
        List<RelatorioMissaoProjection> relatorio = participacaoMissaoRepository
                .relatorioMissoesComMetricas(null, null);
        assertNotNull(relatorio);
        System.out.println("=== Relatório de Missões com Métricas ===");
        relatorio.forEach(r ->
                System.out.println("  Missão ID=" + r.getMissaoId()
                        + " | " + r.getTitulo()
                        + " | Status=" + r.getStatus()
                        + " | Perigo=" + r.getNivelPerigo()
                        + " | Participantes=" + r.getQuantidadeParticipantes()
                        + " | Total Recompensas=" + r.getTotalRecompensas()));
    }

    // ========== Paginação ==========

    @Test
    void devePaginarCorretamente() {
        Page<Aventureiro> pagina0 = aventureiroRepository.findByFiltros(
                null, null, null, PageRequest.of(0, 5));
        Page<Aventureiro> pagina1 = aventureiroRepository.findByFiltros(
                null, null, null, PageRequest.of(1, 5));

        System.out.println("=== Paginação ===");
        System.out.println("  Página 0: " + pagina0.getContent().size() + " itens");
        System.out.println("  Página 1: " + pagina1.getContent().size() + " itens");
        System.out.println("  Total: " + pagina0.getTotalElements());
        System.out.println("  Total páginas: " + pagina0.getTotalPages());
    }
}
