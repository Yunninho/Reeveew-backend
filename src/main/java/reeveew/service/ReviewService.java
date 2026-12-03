package reeveew.service;

import reeveew.exception.LimiteCaracter;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.repository.ReviewRepository;

import java.util.Comparator;
import java.util.List;

public class ReviewService {

    private final ReviewRepository reviewRepository;
    
    private static final int MAX_CARACTERES = 500; 

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }


    // VALIDAÇÕES

    public Review criarReview(Nota nota, String avaliacao, Pokemon pokemon, Usuario autor) {
        if (nota == null) {
            throw new IllegalArgumentException("A nota da review não pode ser nula.");
        }

        if (avaliacao != null && avaliacao.length() > MAX_CARACTERES) {
            throw new LimiteCaracter("O comentário excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

    // CRIAR E SALVAR
        Review novaReview = new Review(nota, avaliacao, pokemon, autor);
        return reviewRepository.salvar(novaReview);
    }

    // FILTROS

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
}