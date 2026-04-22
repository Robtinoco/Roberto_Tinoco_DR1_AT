package com.guilda.registro.domain.aventura.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "companheiro", schema = "operacoes")
public class Companheiro {

    @Id
    @Column(name = "aventureiro_id")
    private Long id;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "aventureiro_id")
    private Aventureiro aventureiro;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EspecieCompanheiro especie;

    @Min(0)
    @Max(100)
    @Column(name = "indice_lealdade", nullable = false)
    private Integer indiceLealdade;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aventureiro getAventureiro() { return aventureiro; }
    public void setAventureiro(Aventureiro aventureiro) { this.aventureiro = aventureiro; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public EspecieCompanheiro getEspecie() { return especie; }
    public void setEspecie(EspecieCompanheiro especie) { this.especie = especie; }
    public Integer getIndiceLealdade() { return indiceLealdade; }
    public void setIndiceLealdade(Integer indiceLealdade) { this.indiceLealdade = indiceLealdade; }
}
