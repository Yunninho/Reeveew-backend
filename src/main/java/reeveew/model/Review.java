package reeveew.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Review {

    private String id;
    
    private Nota nota;

    private Integer notaForca;       
    private Integer notaDesign;      
    private Integer notaCompetitivo; 

    private String avaliacao;
    private Pokemon pokemon;
    private Usuario autor; 
    private LocalDateTime dataCriacao;
    private LocalDateTime dataUltimaEdicao;
    private transient List<Comentario> comentarios; 

    public Review(Nota nota, String avaliacao, Pokemon pokemon, Usuario autor) {
        this.id = UUID.randomUUID().toString(); 
        this.nota = nota;
        this.avaliacao = avaliacao;
        this.pokemon = pokemon;
        this.autor = autor;
        this.dataCriacao = LocalDateTime.now();
        this.comentarios = new ArrayList<>();
    }

    public void editarConteudo(Nota novaNota, String novaAvaliacao) {
        this.nota = novaNota;
        this.avaliacao = novaAvaliacao;
        this.dataUltimaEdicao = LocalDateTime.now();
    }

    public void editarNota(Nota novaNota) {
        this.nota = novaNota;
        this.dataUltimaEdicao = LocalDateTime.now();
    }

    public boolean pertenceAoAutor(Usuario user) {
        return this.autor != null && this.autor.equals(user);
    }

    public boolean temComentario() {
        return this.avaliacao != null && !this.avaliacao.trim().isEmpty();
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Nota getNota() {
        return nota;
    }

    public Integer getNotaForca() { return notaForca; }

    public void setNotaForca(Integer notaForca) { this.notaForca = notaForca; }

    public Integer getNotaDesign() { return notaDesign; }

    public void setNotaDesign(Integer notaDesign) { this.notaDesign = notaDesign; }

    public Integer getNotaCompetitivo() { return notaCompetitivo; }

    public void setNotaCompetitivo(Integer notaCompetitivo) { this.notaCompetitivo = notaCompetitivo; }

    public void setNota(Nota nota) { this.nota = nota; }

    public String getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(String avaliacao) {
        this.avaliacao = avaliacao;
    }

    public Pokemon getPokemon() {
        return pokemon;
    }

    public void setPokemon(Pokemon pokemon) {
        this.pokemon = pokemon;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataUltimaEdicao() {
        return dataUltimaEdicao;
    }

    public void setDataUltimaEdicao(LocalDateTime dataUltimaEdicao) {
        this.dataUltimaEdicao = dataUltimaEdicao;
    }

    public List<Comentario> getComentarios() {
        if (comentarios == null) comentarios = new ArrayList<>();
        return comentarios;
    }
}