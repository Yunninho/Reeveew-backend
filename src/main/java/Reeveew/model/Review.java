package Reeveew.model;

import java.time.LocalDateTime;

//ideia: seria legal se as reviews pudessem começar uma discussão, ter comentários embaixo dos comentários
public class Review {


    private Nota nota;
    private String avaliacao;
    private Pokemon pokemon;
    private Usuario autor; 
    private LocalDateTime dataCriacao;

    public Review(Nota nota, String avaliacao, Pokemon pokemon, Usuario autor) {
        this.nota = nota    ;
        this.avaliacao = avaliacao;
        this.pokemon = pokemon;
        this.autor = autor;
        this.dataCriacao = LocalDateTime.now();
    }

    public void editarConteudo(Nota novaNota, String novaAvaliacao) {
        this.nota = novaNota;
        this.avaliacao = novaAvaliacao;
    }

    public void editarNota(Nota novaNota) {
        this.nota = novaNota;
    }

    public boolean pertenceAoAutor(Usuario user) {
        return this.autor != null && this.autor.equals(user);
    }

    public boolean temComentario() {
        return this.avaliacao != null && !this.avaliacao.trim().isEmpty();
    }

    public Nota getNota() {
        return nota;
    }

    public void setNota(Nota nota) {
        this.nota = nota;
    }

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
}