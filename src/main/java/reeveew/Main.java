package reeveew;

import java.time.format.DateTimeFormatter;
import java.util.List;

import reeveew.exception.LimiteCaracter;
import reeveew.model.*;
import reeveew.repository.PokemonRepository;
import reeveew.repository.ReviewRepository;
import reeveew.repository.UserRepository;
import reeveew.service.ReviewService;

public class Main {
    public static void main(String[] args) {

        System.out.println("TESTES :]");

        // iniciando repositorios
        UserRepository userRepo = new UserRepository();
        PokemonRepository pokemonRepo = new PokemonRepository();
        ReviewRepository reviewRepo = new ReviewRepository(pokemonRepo, userRepo);
        
        // iniciando service
        ReviewService reviewService = new ReviewService(reviewRepo);

        // iniciando users e pokemons
        Usuario elise = new Usuario("Elise", "e260299@dac.unicamp.br");
        userRepo.salvar(elise);

        Pokemon pikachu = new Pokemon("Pikachu", 1, "pikachu", "0.67m", "67kg", List.of(Type.ELETRICO));
        Pokemon eevee = new Pokemon("Eevee", 2, "eevee", "0.3m", "6.5kg", List.of(Type.NORMAL));
        pokemonRepo.salvar(pikachu);
        pokemonRepo.salvar(eevee);

        // testando validações do service
        System.out.println("\n > TESTANDO VALIDAÇÕES");
        
        try {
            reviewService.criarReview(null, "teste", pikachu, elise);
        } catch (IllegalArgumentException e) {
            System.out.println("BLOQUEADO: " + e.getMessage());
        }

        try {
            String textoGigante = "a".repeat(501); 
            reviewService.criarReview(Nota.BOM, textoGigante, pikachu, elise);
        } catch (LimiteCaracter e) {
            System.out.println("BLOQUEADO: " + e.getMessage());
        }

        // testando review
        System.out.println("\n > TESTANDO CRIAÇÃO E EDIÇÃO");
        Review review1 = null;
        try {
            review1 = reviewService.criarReview(Nota.BOM, null, pikachu, elise);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
        
        if (review1 != null) {
            System.out.println("Autor: " + review1.getAutor().getNome());
            System.out.println("Pokemon: " + review1.getPokemon().getNome()); 
            System.out.println("Nota: " + review1.getNota());
            System.out.println("Comentário: " + review1.getAvaliacao());
            System.out.println(review1.temComentario());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            System.out.println("Data de Criação: " + review1.getDataCriacao().format(formatter));

            System.out.println(" > EDIÇÃO");

            review1.editarConteudo(Nota.EXCELENTE, "fofo e forte. foforte!");
            System.out.println("Nota: " + review1.getNota());
            System.out.println("Edição: " + review1.getAvaliacao());
            System.out.println(review1.temComentario());

            reviewRepo.atualizar(review1);
        }

        // Criando uma segunda review para testar os filtros
        try {
            reviewService.criarReview(Nota.RUIM, "muito fraco", eevee, elise);
        } catch (Exception e) {
            // ignora se já existir do teste anterior
        }

        System.out.println("\n > TESTANDO FILTROS");
        
        System.out.println("ID 1");
        List<Review> reviewsPikachu = reviewService.filtrarPorPokemon(1);
        for (Review r : reviewsPikachu) {
            System.out.println(" - " + r.getPokemon().getNome() + " | Nota: " + r.getNota());
        }

        System.out.println("menor nota:");
        List<Review> menorNota = reviewService.filtrarPorMenorNota();
        for (Review r : menorNota) {
            System.out.println(" - " + r.getPokemon().getNome() + " | Nota: " + r.getNota());
        }

        System.out.println("maior nota:");
        List<Review> maiorNota = reviewService.filtrarPorMaiorNota();
        for (Review r : maiorNota) {
            System.out.println(" - " + r.getPokemon().getNome() + " | Nota: " + r.getNota());
        }

        System.out.println("\n > REINICIANDO");
        
        UserRepository userRepo2 = new UserRepository();
        PokemonRepository pokemonRepo2 = new PokemonRepository();
        ReviewRepository reviewRepo2 = new ReviewRepository(pokemonRepo2, userRepo2);

        List<Review> reviewsSalvas = reviewRepo2.listarTodas();

        if (reviewsSalvas.isEmpty()) {
            System.out.println("ERRO: nenhuma review salva");
        } else {
            Review reviewCarregada = reviewsSalvas.get(0);
            System.out.println("Review carregada do JSON com sucesso!");
            System.out.println("Autor: " + reviewCarregada.getAutor().getNome());
            System.out.println("Pokemon: " + reviewCarregada.getPokemon().getNome());
            System.out.println("Nota salva: " + reviewCarregada.getNota());
            System.out.println("Comentário salvo: " + reviewCarregada.getAvaliacao());    
        }
    }
}