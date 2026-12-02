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

    // O construtor recebe os outros repositórios para poder "religar" os objetos
    public ReviewRepository(PokemonRepository pokemonRepository, UserRepository userRepository) {
        this.pokemonRepository = pokemonRepository;
        this.userRepository = userRepository;
        load();
    }

    private void load() {
        List<Review> carregadas = JsonStorage.loadList(
                JsonStorage.REVIEWS_FILE, JsonStorage.listOf(Review.class));

        for (Review r : carregadas) {
            // Reconecta a Review ao Pokémon e Usuário oficiais (evita criar clones na memória)
            Pokemon canonicalP = pokemonRepository.buscarPorId(r.getPokemon().getId())
                                                  .orElse(r.getPokemon());
            Usuario canonicalU = userRepository.buscarPorEmail(r.getAutor().getEmail())
                                               .orElse(r.getAutor());
            
            r.setPokemon(canonicalP);
            r.setAutor(canonicalU);

            // Adiciona a review de volta na lista (transient) do Pokémon
            canonicalP.getReviews().add(r);
            reviews.add(r);
        }
    }

    private void persist() {
        JsonStorage.save(JsonStorage.REVIEWS_FILE, reviews);
    }

    public Review salvar(Review review) {
        // Regra de negócio: Um usuário só pode avaliar o mesmo pokémon uma vez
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

    public void atualizar(Review review) {
        persist();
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