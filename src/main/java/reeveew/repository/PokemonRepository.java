package reeveew.repository;

import reeveew.model.Pokemon;
import reeveew.persistence.JsonStorage;

import java.util.*;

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

    public Pokemon salvar(Pokemon pokemon) {
        byId.put(pokemon.getId(), pokemon);
        persist();
        return pokemon;
    }

    public Optional<Pokemon> buscarPorId(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Pokemon> listarTodos() {
        return new ArrayList<>(byId.values());
    }

    public boolean remover(int id) {
        boolean removed = byId.remove(id) != null;
        if (removed) persist();
        return removed;
    }
}