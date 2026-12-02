package com.ryanmansano.estadoscidades.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Cidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false)
    private boolean capital;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estado_id", nullable = false)
    private Estado estado;

    protected Cidade() {
    }

    public Cidade(String nome, boolean capital, Estado estado) {
        this.nome = nome;
        this.capital = capital;
        this.estado = estado;
    }

    public void atualizar(String nome, boolean capital, Estado estado) {
        this.nome = nome;
        this.capital = capital;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public boolean isCapital() {
        return capital;
    }

    public Estado getEstado() {
        return estado;
    }
}
