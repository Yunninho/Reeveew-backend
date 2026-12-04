package reeveew.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import reeveew.exception.PokemonInvalido;
import reeveew.model.Type;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class PokeApiService {

    public record PokemonDTO(int id, String nome, String spriteUrl, List<Type> tipos) {
        public PokemonDTO {
            tipos = List.copyOf(tipos);
        }
    }

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public PokemonDTO buscarPokemon(String nomeOuId) {
        if (nomeOuId == null || nomeOuId.isBlank()) {
            throw new IllegalArgumentException("nomeOuId não pode ser vazio");
        }
        String alvo = nomeOuId.toLowerCase().trim().replace(" ", "-");
        String url = "https://pokeapi.co/api/v2/pokemon/" + alvo;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PokemonInvalido("Consulta interrompida para: " + nomeOuId, e);
        } catch (IOException e) {
            throw new PokemonInvalido("Falha de rede ao buscar: " + nomeOuId, e);
        }

        if (response.statusCode() == 404) {
            throw new PokemonInvalido("Pokémon não encontrado: " + nomeOuId);
        }
        if (response.statusCode() != 200) {
            throw new PokemonInvalido("PokeAPI retornou " + response.statusCode() + " para: " + nomeOuId);
        }

        try {
            JsonNode root = mapper.readTree(response.body());
            int id = root.path("id").asInt();
            String nome = root.path("name").asText();
            String spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + id + ".png";
            List<Type> tipos = new ArrayList<>();
            root.path("types").forEach(slot -> Type.fromPokeApiName(
                            slot.path("type").path("name").asText())
                    .ifPresent(tipos::add));
            return new PokemonDTO(id, nome, spriteUrl, tipos);
        } catch (JsonProcessingException e) {
            throw new PokemonInvalido("Resposta inválida da PokeAPI para: " + nomeOuId, e);
        }
    }

    // Método auxiliar caso queira montar a URL da imagem do GitHub a partir do ID do response
    public String getSpriteUrl(Integer id) {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + id + ".png";
    }

    public String getTypeIconUrl(Type type) {
        String generation = type == Type.FADA ? "generation-vi/x-y" : "generation-v/black-white";
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/types/"
                + generation + "/" + type.getPokeApiId() + ".png";
    }
}