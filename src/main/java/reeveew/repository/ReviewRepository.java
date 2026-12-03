package reeveew.repository;

import reeveew.exception.ReviewDuplicada;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.persistence.JsonStorage;

import java.util.*;

public class ReviewRepository {

    private final List<Review> reviews = new ArrayList<>();
    private final PokemonRepository pokemonRepository;
    private final UserRepository userRepository;

    public ReviewRepository(PokemonRepository pokemonRepository, UserRepository userRepository) {
        this.pokemonRepository = pokemonRepository;
        this.userRepository = userRepository;
        load();
    }

    private void load() {
        List<Review> carregadas = JsonStorage.loadList(
                JsonStorage.REVIEWS_FILE, JsonStorage.listOf(Review.class));

        boolean precisaSalvar = false;
        
        for (Review r : carregadas) {
            if (r.getId() == null) {
                r.setId(java.util.UUID.randomUUID().toString());
                precisaSalvar = true;
            }

            Pokemon canonicalP = pokemonRepository.buscarPorId(r.getPokemon().getId()).orElse(r.getPokemon());
            Usuario canonicalU = userRepository.buscarPorEmail(r.getAutor().getEmail()).orElse(r.getAutor());
            
            r.setPokemon(canonicalP);
            r.setAutor(canonicalU);

            canonicalP.getReviews().add(r);
            reviews.add(r);
        }
        
        if (precisaSalvar) persist();
    }

    private void persist() {
        JsonStorage.save(JsonStorage.REVIEWS_FILE, reviews);
    }

    public Review salvar(Review review) {
        boolean duplicada = buscarPorAutorEPokemon(
                review.getAutor().getEmail(), review.getPokemon().getId()).isPresent();
        
        if (duplicada) {
            throw new ReviewDuplicada("Usuário já avaliou este Pokémon.");
        }
        
        reviews.add(review);
        review.getPokemon().getReviews().add(review);
        persist();
        return review;
    }

    public void atualizar(Review review) {
        persist();
    }

    public List<Review> listarTodas() {
        return new ArrayList<>(reviews);
    }

    public List<Review> buscarPorPokemon(int pokemonId) {
        return reviews.stream()
                .filter(r -> r.getPokemon() != null && r.getPokemon().getId() == pokemonId)
                .toList();
    }

    public Optional<Review> buscarPorAutorEPokemon(String emailAutor, int pokemonId) {
        return reviews.stream()
                .filter(r -> r.getAutor() != null 
                        && r.getAutor().getEmail().equals(emailAutor)
                        && r.getPokemon() != null 
                        && r.getPokemon().getId() == pokemonId)
                .findFirst();
    }

    public boolean remover(Review review) {
        boolean removed = reviews.remove(review);
        if (removed) {
            if (review.getPokemon() != null) {
                review.getPokemon().removerReview(review);
            }
            persist();
        }
        return removed;
    }
}