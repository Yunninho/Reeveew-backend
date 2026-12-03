package reeveew.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Pokemon {
    private String nome;
    private int id;
    private List<String> fotos;
    private String descricao;
    private int tamanho;
    private int peso;
    private int geracao;
    private List<Type> tipagem;
    private transient List<Review> reviews;

    public Pokemon(String nome, int id, String descricao, int tamanho, int peso, int geracao, List<Type> tipagem) {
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

    public String getNome() {
        if (nome == null || nome.isBlank()) {
            return nome;
        }

        String texto = nome.trim().toLowerCase(Locale.ROOT);
        StringBuilder capitalizado = new StringBuilder(texto.length());
        boolean iniciarPalavra = true;
        for (int i = 0; i < texto.length(); i++) {
            char caractere = texto.charAt(i);
            if (caractere == '-' || caractere == ' ') {
                capitalizado.append(caractere);
                iniciarPalavra = true;
            } else if (iniciarPalavra) {
                capitalizado.append(Character.toUpperCase(caractere));
                iniciarPalavra = false;
            } else {
                capitalizado.append(caractere);
            }
        }
        return capitalizado.toString();
    }
    public int getId() { return id; }
    public List<String> getFotos() { return fotos; }
    public String getDescricao() { return descricao; }
    public int getTamanho() { return tamanho; }
    public int getPeso() { return peso; }
    public int getGeracao() { return geracao; }
    public List<Type> getTipagem() { return tipagem; }
    public List<Review> getReviews() {
        if (reviews == null) {
            reviews = new ArrayList<>();
        }
        return reviews;
    }
}