package com.reeveew.review;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        Integer pokemonDexNumber,
        Nota nota,
        String avaliacao,
        Instant dataCriacao,
        Instant dataEdicao
) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getPokemon().getDexNumber(),
                review.getNota(),
                review.getAvaliacao(),
                review.getDataCriacao(),
                review.getDataEdicao()
        );
    }
}