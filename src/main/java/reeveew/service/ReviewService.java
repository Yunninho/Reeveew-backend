package reeveew.service;

import reeveew.exception.LimiteCaracter;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.model.Comentario;
import reeveew.repository.ReviewRepository;
import reeveew.repository.ComentarioRepository;

import java.util.Comparator;
import java.util.List;

public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ComentarioRepository comentarioRepository;
    private static final int MAX_CARACTERES = 500; 

    public ReviewService(ReviewRepository reviewRepository, ComentarioRepository comentarioRepository) {
        this.reviewRepository = reviewRepository;
        this.comentarioRepository = comentarioRepository;
    }

    // ==========================================
    // CRIAÇÃO E VALIDAÇÕES
    // ==========================================

    public Review criarReview(Nota nota, String avaliacao, Pokemon pokemon, Usuario autor) {
        if (nota == null) {
            throw new IllegalArgumentException("A nota da review não pode ser nula.");
        }

        if (avaliacao != null && avaliacao.length() > MAX_CARACTERES) {
            throw new LimiteCaracter("O comentário excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Review novaReview = new Review(nota, avaliacao, pokemon, autor);
        return reviewRepository.salvar(novaReview);
    }

    // ==========================================
    // COMENTÁRIOS E RESPOSTAS
    // ==========================================

    public Comentario comentarReview(String texto, Review review, Usuario autor) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("O comentário não pode estar vazio.");
        }
        if (texto.length() > MAX_CARACTERES) {
            throw new LimiteCaracter("O comentário excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Comentario novo = new Comentario(texto, autor, review.getId());
        review.getComentarios().add(novo); // Adiciona na memória
        return comentarioRepository.salvar(novo); // Persiste no JSON
    }

    public Comentario responderComentario(String texto, Comentario comentarioPai, Usuario autor) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("A resposta não pode estar vazia.");
        }
        if (texto.length() > MAX_CARACTERES) {
            throw new LimiteCaracter("A resposta excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Comentario resposta = new Comentario(texto, autor, comentarioPai.getIdReviewPai());
        resposta.setIdComentarioPai(comentarioPai.getId());
        
        comentarioPai.getRespostas().add(resposta); // Adiciona na árvore em memória
        return comentarioRepository.salvar(resposta); // Persiste no JSON
    }

    // ==========================================
    // FILTROS E FEED
    // ==========================================

    public List<Review> filtrarPorPokemon(int pokemonId) {
        return reviewRepository.buscarPorPokemon(pokemonId);
    }

    public List<Review> filtrarPorMenorNota() {
        List<Review> todas = reviewRepository.listarTodas();
        todas.sort(Comparator.comparingInt(r -> r.getNota().getValor()));
        return todas;
    }

    public List<Review> filtrarPorMaiorNota() {
        List<Review> todas = reviewRepository.listarTodas();
        todas.sort((r1, r2) -> Integer.compare(r2.getNota().getValor(), r1.getNota().getValor()));
        return todas;
    }

    // NOVO: Método para a Wishlist (Item 4 - Conteúdos Públicos)
    public List<Review> listarFeedPublico() {
        List<Review> todas = reviewRepository.listarTodas();
        // Ordena da mais recente para a mais antiga
        todas.sort((r1, r2) -> r2.getDataCriacao().compareTo(r1.getDataCriacao()));
        return todas;
    }
}