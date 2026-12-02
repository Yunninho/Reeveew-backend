package com.reeveew.pokemon;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

//Esse @ é para falar assim ó "Vai vir um JSON, mas vc ignora tudo que eu não pedi" e o IgnoreUnknown fala "Se for um campo q eu n declarei
// aqui vc ignora
@JsonIgnoreProperties(ignoreUnknown = true)
//Isso aqui é para salvar as coisas
//Record é uma classe para coisas imutáveis, ent é bom para carregar dados
public record PokeApiPokemonResponse(Integer id, String name, Integer weight, Integer height, List<TypeSlot> types) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    //Classe auxiliar para organizar as coisas, mas no geral oq importa é que queremos o campo id, name e types da API
    public record TypeSlot(Integer slot, TypeInfo type) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TypeInfo(String name) {}

    public List<String> extractTypeNames() {
        if (types == null) {
            return List.of();
        }
        return types.stream()
                .map(slot -> slot.type().name())
                .toList();
        /*
        List<String> types = new ArrayList<>();
        for (TypeSlot slot : types) {
            types.add(slot.type().name());
        }
        Sem o Stream é como se a gente tivesse fazendo isso
         */
    }
}