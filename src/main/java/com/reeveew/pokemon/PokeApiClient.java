package com.reeveew.pokemon;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component //O Spring já instancia de cara, ent quando precisar usar não precisa dar new ... () toda hora
public class PokeApiClient { // Classe para conversar com a API PokeAPI

    private final RestClient restClient; //Classe client REST para fazer request HTTP

    public PokeApiClient(RestClient.Builder builder) { //Builder do RestClient, onde a gente setta qual API vamos usar
        this.restClient = builder
                .baseUrl("https://pokeapi.co/api/v2")
                .build();
    }

    public PokeApiPokemonResponse fetchPokemonByDexNumber(Integer dexNumber) { // GET no pokemon pelo index da pokedex dele
        return restClient.get()
                .uri("/pokemon/{dexNumber}", dexNumber)
                .retrieve() //Dispara a requisição e prepara para ler ou captar a exceção
                .body(PokeApiPokemonResponse.class); //Devolve no formato especificado pela classe response
    }
}