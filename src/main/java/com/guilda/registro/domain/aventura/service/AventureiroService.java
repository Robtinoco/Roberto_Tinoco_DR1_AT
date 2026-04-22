package com.guilda.registro.domain.aventura.service;

import com.guilda.registro.domain.audit.entity.AuditEntry;
import com.guilda.registro.domain.audit.repository.OrganizacaoRepository;
import com.guilda.registro.domain.audit.repository.UsuarioRepository;
import com.guilda.registro.domain.audit.service.AuditService;
import com.guilda.registro.domain.aventura.entity.*;
import com.guilda.registro.domain.aventura.repository.AventureiroRepository;
import com.guilda.registro.domain.aventura.repository.ParticipacaoMissaoRepository;
import com.guilda.registro.web.dto.AventureiroCreateDTO;
import com.guilda.registro.web.dto.AventureiroUpdateDTO;
import com.guilda.registro.web.dto.CompanheiroDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AventureiroService {

    private final AventureiroRepository aventureiroRepository;
    private final OrganizacaoRepository organizacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ParticipacaoMissaoRepository participacaoMissaoRepository;
    private final AuditService auditService;

    public AventureiroService(AventureiroRepository aventureiroRepository,
                              OrganizacaoRepository organizacaoRepository,
                              UsuarioRepository usuarioRepository,
                              ParticipacaoMissaoRepository participacaoMissaoRepository,
                              AuditService auditService) {
        this.aventureiroRepository = aventureiroRepository;
        this.organizacaoRepository = organizacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.participacaoMissaoRepository = participacaoMissaoRepository;
        this.auditService = auditService;
    }

    @Transactional
    public Aventureiro registrar(AventureiroCreateDTO dto) {
        if (!organizacaoRepository.existsById(dto.getOrganizacaoId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Organização não encontrada");
        }
        if (!usuarioRepository.existsById(dto.getUsuarioCadastroId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
        }

        Aventureiro aventureiro = new Aventureiro();
        aventureiro.setOrganizacaoId(dto.getOrganizacaoId());
        aventureiro.setUsuarioCadastroId(dto.getUsuarioCadastroId());
        aventureiro.setNome(dto.getNome());
        aventureiro.setClasse(dto.getClasse());
        aventureiro.setNivel(dto.getNivel());
        aventureiro.setAtivo(true);

        Aventureiro salvo = aventureiroRepository.save(aventureiro);

        AuditEntry entry = new AuditEntry();
        entry.setAction("CREATE");
        entry.setEntityName("aventureiro");
        entry.setEntityId(String.valueOf(salvo.getId()));
        entry.setEntitySchema("operacoes");
        organizacaoRepository.findById(salvo.getOrganizacaoId())
                .ifPresent(entry::setOrganizacao);
        auditService.registrar(entry);

        return salvo;
    }

    public Page<Aventureiro> listar(Boolean ativo, ClasseAventureiro classe, Integer nivelMinimo, Pageable pageable) {
        return aventureiroRepository.findByFiltros(ativo, classe, nivelMinimo, pageable);
    }

    public Page<Aventureiro> buscarPorNome(String nome, Pageable pageable) {
        return aventureiroRepository.findByNomeContainingIgnoreCase(nome, pageable);
    }

    public Aventureiro consultarPorId(Long id) {
        return aventureiroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aventureiro não encontrado"));
    }

    @Transactional
    public Aventureiro atualizar(Long id, AventureiroUpdateDTO dto) {
        Aventureiro aventureiro = consultarPorId(id);
        aventureiro.setNome(dto.getNome());
        aventureiro.setClasse(dto.getClasse());
        aventureiro.setNivel(dto.getNivel());
        return aventureiroRepository.save(aventureiro);
    }

    @Transactional
    public Aventureiro encerrarVinculo(Long id) {
        Aventureiro aventureiro = consultarPorId(id);
        aventureiro.setAtivo(false);
        Aventureiro salvo = aventureiroRepository.save(aventureiro);

        AuditEntry entry = new AuditEntry();
        entry.setAction("UPDATE");
        entry.setEntityName("aventureiro");
        entry.setEntityId(String.valueOf(salvo.getId()));
        entry.setEntitySchema("operacoes");
        organizacaoRepository.findById(salvo.getOrganizacaoId())
                .ifPresent(entry::setOrganizacao);
        auditService.registrar(entry);

        return salvo;
    }

    @Transactional
    public Aventureiro recrutarNovamente(Long id) {
        Aventureiro aventureiro = consultarPorId(id);
        aventureiro.setAtivo(true);
        return aventureiroRepository.save(aventureiro);
    }

    @Transactional
    public Aventureiro definirCompanheiro(Long aventureiroId, CompanheiroDTO dto) {
        Aventureiro aventureiro = consultarPorId(aventureiroId);

        Companheiro companheiro = aventureiro.getCompanheiro();
        if (companheiro == null) {
            companheiro = new Companheiro();
        }
        companheiro.setNome(dto.getNome());
        companheiro.setEspecie(dto.getEspecie());
        companheiro.setIndiceLealdade(dto.getLealdade());
        aventureiro.setCompanheiro(companheiro);

        return aventureiroRepository.save(aventureiro);
    }

    @Transactional
    public Aventureiro removerCompanheiro(Long aventureiroId) {
        Aventureiro aventureiro = consultarPorId(aventureiroId);
        aventureiro.setCompanheiro(null);
        return aventureiroRepository.save(aventureiro);
    }

    public Long contarParticipacoes(Long aventureiroId) {
        return participacaoMissaoRepository.countByAventureiroId(aventureiroId);
    }

    public ParticipacaoMissao ultimaMissao(Long aventureiroId) {
        List<ParticipacaoMissao> lista = participacaoMissaoRepository
                .findByAventureiroIdOrderByDataRegistroDesc(aventureiroId);
        return lista.isEmpty() ? null : lista.get(0);
    }
}
