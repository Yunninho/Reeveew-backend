package reeveew;

import java.time.format.DateTimeFormatter;
import java.util.List;

import reeveew.exception.DreamTeamCheio;
import reeveew.exception.LimiteCaracter;
import reeveew.model.*;
import reeveew.repository.*;
import reeveew.service.PokemonService;
import reeveew.service.ReviewService;
import reeveew.service.UserService;

public class Main {
    public static void main(String[] args) {

        System.out.println("TESTES :]");

        // - - - INICIANDO - - - 
        UserRepository userRepo = new UserRepository();
        PokemonRepository pokemonRepo = new PokemonRepository();
        ReviewRepository reviewRepo = new ReviewRepository(pokemonRepo, userRepo);
        ComentarioRepository comentarioRepo = new ComentarioRepository(reviewRepo, userRepo);
        
        UserService userService = new UserService(userRepo, pokemonRepo, reviewRepo);
        PokemonService pokemonService = new PokemonService(pokemonRepo);
        ReviewService reviewService = new ReviewService(reviewRepo, comentarioRepo);


        Usuario elise = new Usuario("Elise", "e260299@dac.unicamp.br");
        Usuario misty = new Usuario("Lucas", "misty@cerulean.com");
        userRepo.salvar(elise);
        userRepo.salvar(misty);

        Pokemon pikachu = new Pokemon("Pikachu", 25, "pikachu", "0.4m", "6kg", 1, List.of(Type.ELETRICO));
        Pokemon eevee = new Pokemon("Eevee", 133, "eevee", "0.3m", "6.5kg", 1, List.of(Type.NORMAL));
        Pokemon sprigatito = new Pokemon("Sprigatito", 906, "gatinho", "0.4m", "4.1kg", 9, List.of(Type.PLANTA));
        
        pokemonRepo.salvar(pikachu);
        pokemonRepo.salvar(eevee);
        pokemonRepo.salvar(sprigatito);


        // > TESTANDO POKEMON SERVICE

        System.out.println("\n > TESTANDO POKEMON SERVICE");
        List<Pokemon> todosPokemons = pokemonRepo.listarTodos();

        System.out.println("Filtrando por Geração 9:");
        for (Pokemon p : pokemonService.filtrarPorGeracao(todosPokemons, 9)) {
            System.out.println(" - " + p.getNome() + " (Geração " + p.getGeracao() + ")");
        }

        System.out.println("Buscando por trecho 'ee':");
        for (Pokemon p : pokemonService.buscarPorNome(todosPokemons, "ee")) {
            System.out.println(" - " + p.getNome());
        }

        System.out.println("Ordenando por Nome (A-Z):");
        pokemonService.ordenarPorNome(todosPokemons, true);
        for (Pokemon p : todosPokemons) {
            System.out.println(" - " + p.getNome());
        }

        System.out.println("Ordenando por Nome (Z-A):");
        pokemonService.ordenarPorNome(todosPokemons, false);
        for (Pokemon p : todosPokemons) {
            System.out.println(" - " + p.getNome());
        }

        // > TESTANDO USER SERVICE

        System.out.println("\n > TESTANDO USER SERVICE (PERFIL E DREAM TEAM)");
        
        try {
            userService.mudarNome(elise.getEmail(), "Elise Nakano"); 
            System.out.println("Nome atualizado da Elise: " + elise.getNome());
            
            userService.adicionarPokeDreamTeam(elise.getEmail(), pikachu.getId());
            userService.adicionarPokeDreamTeam(elise.getEmail(), pikachu.getId()); // Testando duplicata (permitido)
            userService.adicionarPokeDreamTeam(elise.getEmail(), sprigatito.getId());
            
            System.out.println("Dream Team da Elise:");
            for (Pokemon p : elise.getDreamTeam()) {
                System.out.println(" - " + p.getNome());
            }
            
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }


        // > TESTANDO REVIEW E COMENTARIO SERVICE

        System.out.println("\n > TESTANDO REVIEW SERVICE");
        
        Review review1 = null;
        try {
            review1 = userService.adicionarReview(elise.getEmail(), pikachu.getId(), Nota.BOM, "Gostei");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
        
        if (review1 != null) {
            System.out.println("Review criada por: " + review1.getAutor().getNome());
            System.out.println("Pokemon: " + review1.getPokemon().getNome()); 
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            System.out.println("Data de Criação: " + review1.getDataCriacao().format(formatter));

            System.out.println(" > EDIÇÃO DA REVIEW");
            review1.editarConteudo(Nota.EXCELENTE, "Mudei de ideia. fofo e forte. foforte!");
            System.out.println("Data da última edição: " + review1.getDataUltimaEdicao().format(formatter));
            reviewRepo.atualizar(review1);

            System.out.println("\n > TESTANDO COMENTÁRIOS");
            Comentario c1 = reviewService.comentarReview("Concordo plenamente!", review1, misty);
            Comentario c2 = reviewService.responderComentario("Valeu, Misty!", c1, elise);
            reviewService.responderComentario("De nada!", c2, misty);
            System.out.println("Discussão criada com sucesso!");
        }

        // > TESTANDO PERSISTÊNCIA

        System.out.println("\n > REINICIANDO");
        
        UserRepository userRepo2 = new UserRepository();
        PokemonRepository pokemonRepo2 = new PokemonRepository();
        ReviewRepository reviewRepo2 = new ReviewRepository(pokemonRepo2, userRepo2);
        new ComentarioRepository(reviewRepo2, userRepo2);

        Usuario eliseCarregada = userRepo2.buscarPorEmail(elise.getEmail()).orElse(null);
        if (eliseCarregada != null) {
            System.out.println("Dream Team da Elise pós-reinício:");
            for (Pokemon p : eliseCarregada.getDreamTeam()) {
                System.out.println(" - " + p.getNome());
            }
        }

        List<Review> reviewsSalvas = reviewRepo2.listarTodas();
        if (reviewsSalvas.isEmpty()) {
            System.out.println("ERRO: nenhuma review salva");
        } else {
            Review reviewCarregada = reviewsSalvas.get(0);
            System.out.println("Review carregada do JSON com sucesso!");
            System.out.println("Nota salva: " + reviewCarregada.getNota());
            System.out.println("Comentário salvo: " + reviewCarregada.getAvaliacao());
            
            System.out.println("Árvore de Comentários carregada do JSON:");
            imprimirArvoreComentarios(reviewCarregada.getComentarios(), 0);
        }
    }



    private static void imprimirArvoreComentarios(List<Comentario> comentarios, int nivel) {
        for (Comentario c : comentarios) {

            String espacos = "   ".repeat(nivel);
            String prefixo = " > ";
            
            System.out.println(espacos + prefixo + c.getAutor().getNome() + ": " + c.getTexto());
            

            if (!c.getRespostas().isEmpty()) {
                imprimirArvoreComentarios(c.getRespostas(), nivel + 1);
            }
        }
    }
}