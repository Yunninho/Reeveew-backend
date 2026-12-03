package reeveew.repository;

import reeveew.model.Pokemon;
import reeveew.model.Type;
import reeveew.persistence.JsonStorage;

import java.util.*;
import java.util.stream.Collectors;

public class PokemonRepository {

    private final Map<Integer, Pokemon> byId = new LinkedHashMap<>();

    public PokemonRepository() {
        load();
    }

    private void load() {
        List<Pokemon> pokemons = JsonStorage.loadList(
                JsonStorage.POKEMONS_FILE, JsonStorage.listOf(Pokemon.class));
        for (Pokemon p : pokemons) {
            byId.put(p.getId(), p);
        }
    }

    private void persist() {
        JsonStorage.save(JsonStorage.POKEMONS_FILE, new ArrayList<>(byId.values()));
    }

    // --- OPERAÇÕES DE ESCRITA (CRUD) ---

    public Pokemon salvar(Pokemon pokemon) {
        byId.put(pokemon.getId(), pokemon);
        persist();
        return pokemon;
    }

    public void atualizar(Pokemon pokemon) {
        if (byId.containsKey(pokemon.getId())) {
            byId.put(pokemon.getId(), pokemon);
            persist();
        }
    }

    public boolean remover(int id) {
        boolean removed = byId.remove(id) != null;
        if (removed) persist();
        return removed;
    }

    // --- OPERAÇÕES DE LEITURA ---

    public Optional<Pokemon> buscarPorId(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Pokemon> listarTodos() {
        return new ArrayList<>(byId.values());
    }

    // Método extra opcional: buscar direto no banco por tipo (útil para filtros)
    public List<Pokemon> buscarPorTipo(Type tipo) {
        return byId.values().stream()
                .filter(p -> p.possuiTipo(tipo))
                .collect(Collectors.toList());
    }
}