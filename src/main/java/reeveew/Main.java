package reeveew;

import java.time.format.DateTimeFormatter;
import java.util.List;

import reeveew.model.*;
import reeveew.repository.*;
import reeveew.service.PokeApiService;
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

        PokeApiService PokeApi = new PokeApiService();
        UserService userService = new UserService(userRepo, pokemonRepo, reviewRepo);
        PokemonService pokemonService = new PokemonService(pokemonRepo,PokeApi);
        ReviewService reviewService = new ReviewService(reviewRepo, comentarioRepo);

        Usuario elise = new Usuario("Elise", "e260299@dac.unicamp.br");
        Usuario lucas = new Usuario("Lucas", "lucas@cerulean.com");
        userRepo.salvar(elise);
        userRepo.salvar(lucas);

        Pokemon pikachu = new Pokemon("Pikachu", 25, "pikachu", 4, 6, 1, List.of(Type.ELETRICO));
        Pokemon eevee = new Pokemon("Eevee", 133, "eevee", 3, 6, 1, List.of(Type.NORMAL));
        Pokemon sprigatito = new Pokemon("Sprigatito", 906, "gatinho", 4, 4, 9, List.of(Type.PLANTA));
        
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
        
        Review review1 = reviewRepo.buscarPorAutorEPokemon(elise.getEmail(), pikachu.getId()).orElse(null);
        
        if (review1 == null) {
            try {
                review1 = userService.adicionarReview(elise.getEmail(), pikachu.getId(), Nota.BOM, "Gostei");
                System.out.println("Nova review criada.");
            } catch (Exception e) {
                System.out.println("Erro ao criar review: " + e.getMessage());
            }
        } else {
            System.out.println("Review já existia no banco. Carregada com sucesso.");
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

            if (review1.getComentarios().isEmpty()) {
                System.out.println("\n > TESTANDO COMENTÁRIOS");
                Comentario c1 = reviewService.comentarReview("Concordo plenamente!", review1, lucas);
                Comentario c2 = reviewService.responderComentario("Valeu, lucas!", c1, elise);
                reviewService.responderComentario("De nada!", c2, lucas);
                System.out.println("Discussão criada com sucesso!");
            } else {
                System.out.println("\n > COMENTÁRIOS JÁ EXISTIAM NO BANCO");
            }

            System.out.println("\nÁrvore de Comentários da Review:");
            imprimirArvoreComentarios(review1.getComentarios(), 0);
        }

        // > TESTANDO WISHLIST

        System.out.println("\n > TESTANDO WISHLIST");
        
        userService.mudarTituloTreinador(elise.getEmail(), "Mestre Pokémon");
        userService.definirPokemonFavorito(elise.getEmail(), pikachu.getId());
        System.out.println("Perfil da Elise: Título = " + elise.getTituloTreinador() + " | Pokemon Favorito = " + elise.getPokemonFavoritoId());

        try {
            Review reviewAspectos = reviewService.criarReviewCompleta(
                Nota.EXCELENTE, "Incrível", eevee, lucas, 
                5, 5, 4
            );
            System.out.println("Review com aspectos criada por " + reviewAspectos.getAutor().getNome() + ":");
            System.out.println(" - Nota Geral: " + reviewAspectos.getNota());
            System.out.println(" - Força: " + reviewAspectos.getNotaForca() + " | Design: " + reviewAspectos.getNotaDesign() + " | Competitivo: " + reviewAspectos.getNotaCompetitivo());
        } catch (Exception e) {
            System.out.println("Erro ao criar review com aspectos: " + e.getMessage());
        }

        System.out.println("\nMédias de Aspectos do Eevee:");
        System.out.println(" - Força: " + String.format("%.1f", pokemonService.calcularMediaForca(eevee)));
        System.out.println(" - Design: " + String.format("%.1f", pokemonService.calcularMediaDesign(eevee)));
        System.out.println(" - Competitivo: " + String.format("%.1f", pokemonService.calcularMediaCompetitivo(eevee)));
        

        System.out.println("\nRanking Top 1 (Melhor Força):");
        List<Pokemon> rankingForca = pokemonService.gerarRankingPorAspecto(pokemonRepo.listarTodos(), "forca", 1);
        for (int i = 0; i < rankingForca.size(); i++) {
            System.out.println((i+1) + "º - " + rankingForca.get(i).getNome() + " (Força: " + String.format("%.1f", pokemonService.calcularMediaForca(rankingForca.get(i))) + ")");
        }

        System.out.println("\nRanking Top 2 (Geral):");
        List<Pokemon> ranking = pokemonService.gerarRanking(pokemonRepo.listarTodos(), null, 2);
        for (int i = 0; i < ranking.size(); i++) {
            System.out.println((i+1) + "º - " + ranking.get(i).getNome() + " (Média: " + String.format("%.2f", ranking.get(i).calcularMediaNotas()) + ")");
        }

        System.out.println("\nFeed Público (Mais recentes):");
        for (Review r : reviewService.listarFeedPublico()) {
            System.out.println(" - " + r.getAutor().getNome() + " avaliou " + r.getPokemon().getNome() + ": " + r.getAvaliacao());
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
            System.out.println("Título salvo no JSON: " + eliseCarregada.getTituloTreinador());
        }

        List<Review> reviewsSalvas = reviewRepo2.listarTodas();
        if (reviewsSalvas.isEmpty()) {
            System.out.println("ERRO: nenhuma review salva");
        } else {
            Review reviewCarregada = reviewsSalvas.get(0);
            System.out.println("Review carregada do JSON com sucesso!");
            System.out.println("Nota salva: " + reviewCarregada.getNota());
            System.out.println("Comentário salvo: " + reviewCarregada.getAvaliacao());
            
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