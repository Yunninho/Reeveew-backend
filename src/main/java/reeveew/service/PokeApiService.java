package reeveew.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PokeApiService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public PokeApiPokemonResponse buscarPokemon(String nomeOuId) throws Exception {
        String url = "https://pokeapi.co/api/v2/pokemon/" + nomeOuId.toLowerCase().trim();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Pokémon não encontrado: " + nomeOuId);
        }

        // Converte o JSON diretamente para o seu record PokeApiPokemonResponse
        return mapper.readValue(response.body(), PokeApiPokemonResponse.class);
    }

    // Método auxiliar caso queira montar a URL da imagem do GitHub a partir do ID do response
    public String getSpriteUrl(Integer id) {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + id + ".png";
    }
}