package com.reeveew.review;

import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.reeveew.pokemon.Pokemon;


@Entity
@Table(name = "review")
@EntityListeners(AuditingEntityListener.class)
public class Review {

    @Id //ID da entidade no banco de dados
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // Fetch type LAZY é falando para buscar só quando for usar
    @JoinColumn(name = "pokemon_dex_number", nullable = false)
    private Pokemon pokemon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Nota nota;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String avaliacao;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant dataCriacao;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant dataEdicao;

    protected Review() {
    }

    public Review(Pokemon pokemon, Nota nota, String conteudo) {
        this.pokemon = pokemon;
        this.nota = nota;
        this.avaliacao = conteudo;
        this.dataCriacao = Instant.now();
        this.dataEdicao = Instant.now();
    }

    public void editarConteudo(String avaliacao) {
        this.avaliacao = avaliacao;
    }

    public void editarNota(Nota nota) {
        this.nota = nota;
    }

    public Nota getNota() {
        return nota;
    }

    public String getAvaliacao() {
        return avaliacao;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataEdicao() {
        return dataEdicao;
    }

    public Pokemon getPokemon() {
        return pokemon;
    }

    public Long getId(){
        return id;
    }

}
