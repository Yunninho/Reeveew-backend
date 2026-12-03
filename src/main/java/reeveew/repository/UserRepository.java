package reeveew.repository;

import reeveew.model.Usuario;
import reeveew.persistence.JsonStorage;

import java.util.*;

public class UserRepository {

    private final Map<String, Usuario> byEmail = new LinkedHashMap<>();
    private PokemonRepository pokemonRepository; // NOVO: Dependência do PokemonRepository

    public UserRepository() {
        load();
    }

    // NOVO: O UserService vai chamar esse método para injetar o PokemonRepository
    public void setPokemonRepository(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
        religarDreamTeam(); // Assim que receber o repo, tenta religar os pokémons
    }

    private void load() {
        List<Usuario> usuarios = JsonStorage.loadList(
                JsonStorage.USERS_FILE, JsonStorage.listOf(Usuario.class));
        for (Usuario u : usuarios) {
            byEmail.put(u.getEmail(), u);
        }
    }

    // NOVO: Transforma a lista de IDs (que veio do JSON) na lista de Objetos Pokemon reais
    private void religarDreamTeam() {
        if (pokemonRepository == null) return;
        
        for (Usuario u : byEmail.values()) {
            u.getDreamTeam().clear(); // Limpa a lista em memória para não duplicar
            for (Integer id : u.getDreamTeamIds()) {
                pokemonRepository.buscarPorId(id).ifPresent(p -> u.getDreamTeam().add(p));
            }
        }
    }

    private void persist() {
        JsonStorage.save(JsonStorage.USERS_FILE, new ArrayList<>(byEmail.values()));
    }

    public Usuario salvar(Usuario usuario) {
        byEmail.put(usuario.getEmail(), usuario);
        persist();
        return usuario;
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return Optional.ofNullable(byEmail.get(email));
    }

    public List<Usuario> listarTodos() {
        return new ArrayList<>(byEmail.values());
    }

    public boolean remover(String email) {
        boolean removed = byEmail.remove(email) != null;
        if (removed) persist();
        return removed;
    }
}