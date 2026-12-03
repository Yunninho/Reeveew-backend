package reeveew.service;

import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Type;
import reeveew.repository.PokemonRepository;

import java.util.Comparator;
import java.util.List;

public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final PokeApiService PokeApi;

    public PokemonService(PokemonRepository pokemonRepository, PokeApiService pokeApi) {
        this.pokemonRepository = pokemonRepository;
        PokeApi = pokeApi;
    }



    // FILTROS

    public List<Pokemon> filtrarPorTipo(List<Pokemon> pokemons, Type tipo) {
        if (tipo == null) return pokemons;
        return pokemons.stream()
                .filter(p -> p.possuiTipo(tipo))
                .toList();
    }

    public List<Pokemon> buscarPorNome(List<Pokemon> pokemons, String nomeTrecho) {
        if (nomeTrecho == null || nomeTrecho.trim().isEmpty()) {
            return pokemons;
        }
        String busca = nomeTrecho.toLowerCase().trim();
        return pokemons.stream()
                .filter(p -> p.getNome().toLowerCase().contains(busca))
                .toList();
    }

    public List<Pokemon> filtrarPorGeracao(List<Pokemon> pokemons, int geracao) {
        return pokemons.stream()
                .filter(p -> p.getGeracao() == geracao)
                .toList();
    }

    // ORDENAÇÕES

    public void ordenarPorId(List<Pokemon> pokemons) {
        pokemons.sort(Comparator.comparingInt(Pokemon::getId));
    }

    public void ordenarPorMediaReview(List<Pokemon> pokemons) {
        pokemons.sort(Comparator.comparingDouble(Pokemon::calcularMediaNotas).reversed());
    }

    public void ordenarPorNome(List<Pokemon> pokemons, boolean crescente) {
        Comparator<Pokemon> comparator = Comparator.comparing(Pokemon::getNome, String.CASE_INSENSITIVE_ORDER);
        if (!crescente) {
            comparator = comparator.reversed();
        }
        pokemons.sort(comparator);
    }

    // VALIDAÇÕES

    public void validarNovoPokemon(Pokemon pokemon) {
        if (pokemon.getNome() == null || pokemon.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do Pokémon não pode ser vazio.");
        }

        if (pokemon.getId() <= 0) {
            throw new IllegalArgumentException("O ID do Pokémon deve ser um número positivo.");
        }

        if (pokemonRepository.buscarPorId(pokemon.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe um Pokémon com o ID " + pokemon.getId() + " na Pokédex.");
        }

        if (pokemon.getTipagem() == null || pokemon.getTipagem().isEmpty()) {
            throw new IllegalArgumentException("O Pokémon precisa ter pelo menos um tipo definido.");
        }

        if (pokemon.getGeracao() <= 0 || pokemon.getGeracao() > 9) {
            throw new IllegalArgumentException("A geração deve ser um número entre 1 e 9.");
        }
    }

    // RANKING GERAL

    public List<Pokemon> gerarRanking(List<Pokemon> todosPokemons, Type categoriaFiltro, int limiteTop) {
        List<Pokemon> pokemonsFiltrados = todosPokemons;
        
        if (categoriaFiltro != null) {
            pokemonsFiltrados = filtrarPorTipo(todosPokemons, categoriaFiltro);
        }

        ordenarPorMediaReview(pokemonsFiltrados);

        if (pokemonsFiltrados.size() > limiteTop) {
            return pokemonsFiltrados.subList(0, limiteTop);
        }
        return pokemonsFiltrados;
    }

    // WISHLIST - MÉDIAS DE ASPECTOS

    public double calcularMediaForca(Pokemon pokemon) {
        return calcularMediaAspecto(pokemon, "forca");
    }

    public double calcularMediaDesign(Pokemon pokemon) {
        return calcularMediaAspecto(pokemon, "design");
    }

    public double calcularMediaCompetitivo(Pokemon pokemon) {
        return calcularMediaAspecto(pokemon, "competitivo");
    }

    private double calcularMediaAspecto(Pokemon pokemon, String aspecto) {
        if (pokemon.getReviews().isEmpty()) return 0.0;
        
        double soma = 0;
        int cont = 0;
        
        for (Review r : pokemon.getReviews()) {
            Integer nota = null;
            if (aspecto.equals("forca")) nota = r.getNotaForca();
            else if (aspecto.equals("design")) nota = r.getNotaDesign();
            else if (aspecto.equals("competitivo")) nota = r.getNotaCompetitivo();
            
            if (nota != null) {
                soma += nota;
                cont++;
            }
        }
        return cont == 0 ? 0.0 : soma / cont;
    }

    // NOVO: WISHLIST - RANKING POR ASPECTO

    public List<Pokemon> gerarRankingPorAspecto(List<Pokemon> todosPokemons, String aspecto, int limiteTop) {
        todosPokemons.sort((p1, p2) -> {
            double m1 = 0, m2 = 0;
            if (aspecto.equalsIgnoreCase("forca")) {
                m1 = calcularMediaForca(p1); m2 = calcularMediaForca(p2);
            } else if (aspecto.equalsIgnoreCase("design")) {
                m1 = calcularMediaDesign(p1); m2 = calcularMediaDesign(p2);
            } else if (aspecto.equalsIgnoreCase("competitivo")) {
                m1 = calcularMediaCompetitivo(p1); m2 = calcularMediaCompetitivo(p2);
            }
            return Double.compare(m2, m1); // Ordem decrescente
        });

        if (todosPokemons.size() > limiteTop) {
            return todosPokemons.subList(0, limiteTop);
        }
        return todosPokemons;
    }
}