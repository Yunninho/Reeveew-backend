package reeveew;

import java.time.format.DateTimeFormatter;
import java.util.List;

import reeveew.model.*;
import reeveew.repository.PokemonRepository;
import reeveew.repository.ReviewRepository;
import reeveew.repository.UserRepository;

public class Main {
    public static void main(String[] args) {

        System.out.println("TESTES :]");

        // iniciando repositorios
        UserRepository userRepo = new UserRepository();
        PokemonRepository pokemonRepo = new PokemonRepository();
        ReviewRepository reviewRepo = new ReviewRepository(pokemonRepo, userRepo);

        // iniciando users e pokemons
        Usuario elise = new Usuario("Elise", "e260299@dac.unicamp.br");
        userRepo.salvar(elise);

        Pokemon pikachu = new Pokemon("Pikachu", 01, "pikachu", "0.67m", "67kg", List.of(Type.ELETRICO));
        pokemonRepo.salvar(pikachu);

        // testando review
        Review review1 = new Review(Nota.BOM, null, pikachu, elise);
        
        System.out.println("Autor: " + review1.getAutor().getNome());
        System.out.println("Pokemon: " + review1.getPokemon().getNome()); 
        System.out.println("Nota: " + review1.getNota());
        System.out.println("Comentário: " + review1.getAvaliacao());
        System.out.println(review1.temComentario());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        System.out.println("Data de Criação: " + review1.getDataCriacao().format(formatter));

        reviewRepo.salvar(review1);

        System.out.println("EDIÇÃO");


        review1.editarConteudo(Nota.EXCELENTE, "fofo e forte. foforte!");
        System.out.println("Nota: " + review1.getNota());
        System.out.println("Edição: " + review1.getAvaliacao());
        System.out.println(review1.temComentario());

        reviewRepo.atualizar(review1);

        System.out.println("REINICIANDO");
        
        UserRepository userRepo2 = new UserRepository();
        PokemonRepository pokemonRepo2 = new PokemonRepository();
        ReviewRepository reviewRepo2 = new ReviewRepository(pokemonRepo2, userRepo2);

        List<Review> reviewsSalvas = reviewRepo2.listarTodas();

        if (reviewsSalvas.isEmpty()) {
            System.out.println("ERRO: Nenhuma review foi salva no disco!");
        } else {
            Review reviewCarregada = reviewsSalvas.get(0);
            System.out.println("Review carregada do JSON com sucesso!");
            System.out.println("Autor: " + reviewCarregada.getAutor().getNome());
            System.out.println("Pokemon: " + reviewCarregada.getPokemon().getNome());
            System.out.println("Nota salva: " + reviewCarregada.getNota());
            System.out.println("Comentário salvo: " + reviewCarregada.getAvaliacao());
            
            System.out.println("O Pikachu sabe que foi avaliado? " + 
                (reviewCarregada.getPokemon().getReviews().size() > 0 ? "Sim!" : "Não"));
        }
    }
}