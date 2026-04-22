package com.guilda.registro.web.controller;

import com.guilda.registro.web.dto.RoleDTO;
import com.guilda.registro.web.dto.UsuarioDTO;
import com.guilda.registro.domain.audit.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioDTO>> listarUsuarios() {
        return ResponseEntity.ok(auditService.listarUsuarios());
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleDTO>> listarRoles() {
        return ResponseEntity.ok(auditService.listarRoles());
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioDTO> criarUsuario(@Valid @RequestBody UsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auditService.criarUsuario(dto));
    }
}
