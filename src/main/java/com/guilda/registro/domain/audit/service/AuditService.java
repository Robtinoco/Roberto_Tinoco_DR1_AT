package com.guilda.registro.domain.audit.service;

import com.guilda.registro.domain.audit.entity.AuditEntry;
import com.guilda.registro.domain.audit.entity.Organizacao;
import com.guilda.registro.domain.audit.entity.StatusUsuario;
import com.guilda.registro.domain.audit.entity.Usuario;
import com.guilda.registro.domain.audit.repository.AuditEntryRepository;
import com.guilda.registro.domain.audit.repository.OrganizacaoRepository;
import com.guilda.registro.domain.audit.repository.RoleRepository;
import com.guilda.registro.domain.audit.repository.UsuarioRepository;
import com.guilda.registro.web.dto.RoleDTO;
import com.guilda.registro.web.dto.UsuarioDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final OrganizacaoRepository organizacaoRepository;
    private final AuditEntryRepository auditEntryRepository;

    public AuditService(UsuarioRepository usuarioRepository,
                        RoleRepository roleRepository,
                        OrganizacaoRepository organizacaoRepository,
                        AuditEntryRepository auditEntryRepository) {
        this.usuarioRepository = usuarioRepository;
        this.roleRepository = roleRepository;
        this.organizacaoRepository = organizacaoRepository;
        this.auditEntryRepository = auditEntryRepository;
    }

    public List<UsuarioDTO> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::toUsuarioDTO)
                .collect(Collectors.toList());
    }

    public List<RoleDTO> listarRoles() {
        return roleRepository.findAll().stream()
                .map(role -> RoleDTO.builder()
                        .name(role.getNome())
                        .permissions(role.getPermissions().stream()
                                .map(p -> p.getCode())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public UsuarioDTO criarUsuario(UsuarioDTO dto) {
        Organizacao org = organizacaoRepository.findById(dto.getOrganizacaoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organização não encontrada"));

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getUsername());
        usuario.setEmail(dto.getEmail());
        usuario.setOrganizacao(org);
        usuario.setSenhaHash("PLACEHOLDER_HASH");
        usuario.setStatus(StatusUsuario.ATIVO);

        Usuario salvo = usuarioRepository.save(usuario);

        AuditEntry entry = new AuditEntry();
        entry.setAction("CREATE");
        entry.setEntityName("usuario");
        entry.setEntityId(String.valueOf(salvo.getId()));
        entry.setEntitySchema("audit");
        entry.setOrganizacao(org);
        this.registrar(entry);

        return toUsuarioDTO(salvo);
    }

    public void registrar(AuditEntry entry) {
        try {
            auditEntryRepository.save(entry);
        } catch (Exception e) {
            log.error("Falha ao registrar auditoria: {}", e.getMessage(), e);
        }
    }

    private UsuarioDTO toUsuarioDTO(Usuario u) {
        return UsuarioDTO.builder()
                .id(u.getId())
                .username(u.getNome())
                .email(u.getEmail())
                .organizacaoId(u.getOrganizacao().getId())
                .roles(u.getRoles().stream()
                        .map(r -> RoleDTO.builder()
                                .name(r.getNome())
                                .permissions(r.getPermissions().stream()
                                        .map(p -> p.getCode())
                                        .collect(Collectors.toList()))
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
