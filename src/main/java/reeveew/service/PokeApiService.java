package reeveew.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PokeApiService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public PokemonDTO buscarPokemon(String nomeOuId) throws Exception {
        String url = "https://pokeapi.co/api/v2/pokemon/" + nomeOuId.toLowerCase().trim();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Pokémon não encontrado: " + nomeOuId);
        }

        // Lê o JSON retornado pela PokeAPI
        JsonNode root = mapper.readTree(response.body());
        int id = root.get("id").asInt();
        String nome = root.get("name").asText();

        // URL direta do repositório oficial de sprites da PokeAPI no GitHub
        String spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + id + ".png";

        return new PokemonDTO(id, nome, spriteUrl);
    }

    public record PokemonDTO(int id, String nome, String spriteUrl) {}
}