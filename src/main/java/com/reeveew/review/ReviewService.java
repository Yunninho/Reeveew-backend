package com.reeveew.review;

import com.reeveew.pokemon.Pokemon;
import com.reeveew.pokemon.PokemonService;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PokemonService pokemonService;

    public ReviewService(ReviewRepository reviewRepository, PokemonService pokemonService) {
        this.reviewRepository = reviewRepository;
        this.pokemonService = pokemonService;
    }

    @Transactional
    public ReviewResponse createReview(Integer dexNumber, Nota nota, String avaliacao) {
        Pokemon pokemon = pokemonService.getOrCreatePokemon(dexNumber);
        Review review = new Review(pokemon, nota, avaliacao);
        Review saved = reviewRepository.save(review);
        return ReviewResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Review getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review não encontrada: " + reviewId));
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsByPokemonDexNumber(Integer dexNumber) {
        return reviewRepository.findByPokemonDexNumberOrderByDataCriacaoDesc(dexNumber);
    }

    @Transactional
    public Review mudarConteudo(Long reviewId, String novaAvaliacao) {
        Review review = getReviewById(reviewId);
        review.editarConteudo(novaAvaliacao);
        return review;
    }

    @Transactional
    public Review mudarNota(Long reviewId, Nota novaNota) {
        Review review = getReviewById(reviewId);
        review.editarNota(novaNota);
        return review;
    }

    @Transactional
    public void deletarReview(Long reviewId) {
        Review review = getReviewById(reviewId);
        reviewRepository.delete(review);
    }
}