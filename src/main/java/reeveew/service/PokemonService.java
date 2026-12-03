package reeveew.service;

import reeveew.model.Pokemon;
import reeveew.model.Type;
import reeveew.repository.PokemonRepository;

import java.util.Comparator;
import java.util.List;

public class PokemonService {

    private final PokemonRepository pokemonRepository;

    public PokemonService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    // ==========================================
    // FILTROS
    // ==========================================

    // Filtrar Pokémon por Tipo
    public List<Pokemon> filtrarPorTipo(List<Pokemon> pokemons, Type tipo) {
        if (tipo == null) return pokemons;
        return pokemons.stream()
                .filter(p -> p.possuiTipo(tipo))
                .toList();
    }

    // Filtrar por nome/trecho em uma lista já em memória
    public List<Pokemon> buscarPorNome(List<Pokemon> pokemons, String nomeTrecho) {
        if (nomeTrecho == null || nomeTrecho.trim().isEmpty()) {
            return pokemons;
        }
        String busca = nomeTrecho.toLowerCase().trim();
        return pokemons.stream()
                .filter(p -> p.getNome().toLowerCase().contains(busca))
                .toList();
    }

    // ... (imports e código existente) ...

    // BÔNUS: Filtrar por Geração (útil para o ranking)
    public List<Pokemon> filtrarPorGeracao(List<Pokemon> pokemons, int geracao) {
        return pokemons.stream()
                .filter(p -> p.getGeracao() == geracao)
                .toList();
    }

    // Atualização no método de validação:

    // ==========================================
    // ORDENAÇÕES (Alteram a lista recebida)
    // ==========================================

    // Ordenar uma List por número da Pokédex (ID)
    public void ordenarPorId(List<Pokemon> pokemons) {
        pokemons.sort(Comparator.comparingInt(Pokemon::getId));
    }

    // Ordenar uma List por média de review (do maior para o menor)
    public void ordenarPorMediaReview(List<Pokemon> pokemons) {
        pokemons.sort(Comparator.comparingDouble(Pokemon::calcularMediaNotas).reversed());
    }

    // Ordenar uma List por nome (alfabético, crescente ou decrescente)
    public void ordenarPorNome(List<Pokemon> pokemons, boolean crescente) {
        Comparator<Pokemon> comparator = Comparator.comparing(Pokemon::getNome, String.CASE_INSENSITIVE_ORDER);
        if (!crescente) {
            comparator = comparator.reversed();
        }
        pokemons.sort(comparator);
    }

    // ==========================================
    // VALIDAÇÕES
    // ==========================================

    // Validações para novo Pokémon
    public void validarNovoPokemon(Pokemon pokemon) {
        // 1. Nome não pode ser vazio
        if (pokemon.getNome() == null || pokemon.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do Pokémon não pode ser vazio.");
        }

        // 2. ID deve ser válido
        if (pokemon.getId() <= 0) {
            throw new IllegalArgumentException("O ID do Pokémon deve ser um número positivo.");
        }

        // 3. ID não pode existir na Pokédex
        if (pokemonRepository.buscarPorId(pokemon.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe um Pokémon com o ID " + pokemon.getId() + " na Pokédex.");
        }

        // 4. Tipagem obrigatória
        if (pokemon.getTipagem() == null || pokemon.getTipagem().isEmpty()) {
            throw new IllegalArgumentException("O Pokémon precisa ter pelo menos um tipo definido.");
        }

        // 5. NOVO: Validação da Geração
        if (pokemon.getGeracao() <= 0 || pokemon.getGeracao() > 9) {
            throw new IllegalArgumentException("A geração deve ser um número entre 1 e 9.");
        }
    }
}