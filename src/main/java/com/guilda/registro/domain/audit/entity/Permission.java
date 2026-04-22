package com.guilda.registro.domain.audit.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "permissions", schema = "audit", uniqueConstraints = {
        @UniqueConstraint(columnNames = "code", name = "permissions_code_key")
})
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String code;

    @Column(nullable = false, length = 255)
    private String descricao;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
