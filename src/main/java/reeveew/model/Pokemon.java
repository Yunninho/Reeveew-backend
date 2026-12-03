package reeveew.model;

import java.util.ArrayList;
import java.util.List;

public class Pokemon {
    private String nome;
    private int id;
    private List<String> fotos;
    private String descricao;
    private String tamanho;
    private String peso;
    private int geracao;
    private List<Type> tipagem;
    private transient List<Review> reviews;

    public Pokemon(String nome, int id, String descricao, String tamanho, String peso, int geracao, List<Type> tipagem) {
        this.nome = nome;
        this.id = id;
        this.descricao = descricao;
        this.tamanho = tamanho;
        this.peso = peso;
        this.geracao = geracao;
        this.tipagem = new ArrayList<>(tipagem);
        this.fotos = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    public void adicionarReview(Review review) {
        getReviews().add(review);
    }

    public void removerReview(Review review) {
        getReviews().remove(review);
    }

    public double calcularMediaNotas() {
        if (getReviews().isEmpty()) {
            return 0.0;
        }
        double soma = 0;
        for (Review r : getReviews()) {
            soma += r.getNota().getValor();
        }
        return soma / getReviews().size();
    }

    public int getTotalReviews() {
        return getReviews().size();
    }

    public boolean possuiTipo(Type tipo) {
        return tipagem.contains(tipo);
    }

    public void adicionarFoto(String url) {
        fotos.add(url);
    }

    public String getNome() { return nome; }
    public int getId() { return id; }
    public List<String> getFotos() { return fotos; }
    public String getDescricao() { return descricao; }
    public String getTamanho() { return tamanho; }
    public String getPeso() { return peso; }
    public int getGeracao() { return geracao; }
    public List<Type> getTipagem() { return tipagem; }
    public List<Review> getReviews() {
        if (reviews == null) {
            reviews = new ArrayList<>();
        }
        return reviews;
    }
}