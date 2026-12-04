package reeveew.service;

import reeveew.exception.PokemonInvalido;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Type;
import reeveew.repository.PokemonRepository;

import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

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

    public List<Pokemon> buscarPorNomeOuId(List<Pokemon> pokemons, String termo) {
        if (termo == null || termo.isBlank()) {
            return pokemons;
        }
        String busca = termo.trim().toLowerCase(java.util.Locale.ROOT);
        return pokemons.stream()
                .filter(pokemon -> pokemon.getNome().toLowerCase(java.util.Locale.ROOT).contains(busca)
                        || String.valueOf(pokemon.getId()).contains(busca))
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

    public List<Pokemon> ordenar(List<Pokemon> pokemons, OrdenacaoPokemon ordenacao) {
        Comparator<Pokemon> comparator = switch (ordenacao) {
            case NUMERO_CRESCENTE -> Comparator.comparingInt(Pokemon::getId);
            case NUMERO_DECRESCENTE -> Comparator.comparingInt(Pokemon::getId).reversed();
            case NOME_CRESCENTE -> Comparator.comparing(Pokemon::getNome, String.CASE_INSENSITIVE_ORDER);
            case NOME_DECRESCENTE ->
                    Comparator.comparing(Pokemon::getNome, String.CASE_INSENSITIVE_ORDER).reversed();
        };
        return pokemons.stream().sorted(comparator).toList();
    }

    // VALIDAÇÕES

    public void validarNovoPokemon(Pokemon pokemon) {
        if (pokemon.getNome() == null || pokemon.getNome().trim().isEmpty()) {
            throw new PokemonInvalido("O nome do Pokémon não pode ser vazio.");
        }
 
        if (pokemon.getId() <= 0) {
            throw new PokemonInvalido("O ID do Pokémon deve ser um número positivo.");
        }

        if (pokemon.getId() > 1025) {
            throw new PokemonInvalido("O ID do Pokémon deve menor ou igual a 1025.");
        }

        if (pokemonRepository.buscarPorId(pokemon.getId()).isPresent()) {
            throw new PokemonInvalido("Já existe um Pokémon com o ID " + pokemon.getId() + " na Pokédex.");
        }

        if (pokemon.getTipagem() == null || pokemon.getTipagem().isEmpty()) {
            throw new PokemonInvalido("O Pokémon precisa ter pelo menos um tipo definido.");
        }

        if (pokemon.getGeracao() <= 0 || pokemon.getGeracao() > 9) {
            throw new PokemonInvalido("A geração deve ser um número entre 1 e 9.");
        }
    }

    // RANKING GERAL

    public List<Pokemon> gerarRanking(List<Pokemon> todosPokemons, Type categoriaFiltro, int limiteTop) {
        List<Pokemon> pokemonsFiltrados = new ArrayList<>(todosPokemons);
        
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
        List<Pokemon> copia = new ArrayList<>(todosPokemons);
        copia.sort((p1, p2) -> {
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

        if (copia.size() > limiteTop) {
            return copia.subList(0, limiteTop);
        }
        return copia;
    }
}