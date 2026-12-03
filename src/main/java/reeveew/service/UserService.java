package reeveew.service;

import reeveew.exception.*;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.repository.PokemonRepository;
import reeveew.repository.ReviewRepository;
import reeveew.repository.UserRepository;

public class UserService {

    private final UserRepository userRepository;
    private final PokemonRepository pokemonRepository;
    private final ReviewRepository reviewRepository;

    // Limites (ajuste com a equipe se a UML especificar outros valores)
    private static final int MAX_CARACTERES_NOME = 20;
    private static final int MAX_CARACTERES_DESC = 150;
    private static final int MAX_TAMANHO_IMAGEM = 255; 
    private static final int MAX_DREAM_TEAM = 6;

    public UserService(UserRepository userRepository, PokemonRepository pokemonRepository, ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.pokemonRepository = pokemonRepository;
        this.reviewRepository = reviewRepository;
        
        // Passa o pokemonRepo para o userRepo conseguir recarregar o DreamTeam do JSON
        this.userRepository.setPokemonRepository(pokemonRepository);
    }


    public void mudarNome(String email, String novoNome) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarLimiteCaracter(novoNome, "nome");
        user.setNome(novoNome);
        userRepository.salvar(user);
    }

    public void mudarFotoPerfil(String email, String novaFoto) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarTamanhoImagem(novaFoto);
        user.setFotoPerfil(novaFoto);
        userRepository.salvar(user);
    }

    public void editarDescricao(String email, String novaDesc) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarLimiteCaracter(novaDesc, "descricao");
        user.setDescricao(novaDesc);
        userRepository.salvar(user);
    }

    // ==========================================
    // MÉTODOS DE REVIEW
    // ==========================================

    public Review adicionarReview(String emailAutor, int pokemonId, Nota nota, String avaliacao) {
        Usuario autor = buscarUsuarioOuFalhar(emailAutor);
        
        // Lança PokemonNaoEncontrado caso o ID seja inválido
        Pokemon pokemon = pokemonRepository.buscarPorId(pokemonId)
                .orElseThrow(() -> new PokemonNaoEncontrado("Pokémon não encontrado na Pokédex."));

        // Lança ReviewDuplicada se o usuário já avaliou este pokémon
        if (reviewRepository.buscarPorAutorEPokemon(emailAutor, pokemonId).isPresent()) {
            throw new ReviewDuplicada("Você já avaliou este Pokémon.");
        }

        Review novaReview = new Review(nota, avaliacao, pokemon, autor);
        reviewRepository.salvar(novaReview);
        autor.getReviews().add(novaReview); 
        return novaReview;
    }

    public void editarReview(Review review, Nota novaNota, String novaDesc) {
        // O método editarConteudo já atualiza o LocalDateTime dataUltimaEdicao automaticamente
        review.editarConteudo(novaNota, novaDesc);
        reviewRepository.atualizar(review);
    }

    public void deletarReview(Review review) {
        reviewRepository.remover(review);
        review.getAutor().getReviews().remove(review);
        userRepository.salvar(review.getAutor()); // Salva o usuário sem a review
    }

    // ==========================================
    // MÉTODOS DO DREAM TEAM
    // ==========================================

    public void adicionarPokeDreamTeam(String email, int pokemonId) {
        Usuario user = buscarUsuarioOuFalhar(email);
        
        Pokemon pokemon = pokemonRepository.buscarPorId(pokemonId)
                .orElseThrow(() -> new PokemonNaoEncontrado("Pokémon não encontrado."));

        if (user.getDreamTeam().size() >= MAX_DREAM_TEAM) {
            throw new DreamTeamCheio("O Dream Team já possui o limite de 6 Pokémons.");
        }

        // Como o mundo Pokémon permite duplicatas, não checamos se já está na lista
        user.getDreamTeam().add(pokemon);
        user.getDreamTeamIds().add(pokemon.getId()); // Adiciona o ID para o JSON
        userRepository.salvar(user);
    }

    public void removerPokeDreamTeam(String email, int pokemonId) {
        Usuario user = buscarUsuarioOuFalhar(email);
        
        // Remove apenas UMA instância do pokémon (se houver duplicatas, remove só a primeira que achar)
        boolean removido = user.getDreamTeam().removeIf(p -> p.getId() == pokemonId);
        
        // Remove apenas uma ocorrência na lista de IDs
        if (removido) {
            user.getDreamTeamIds().remove(Integer.valueOf(pokemonId)); 
            userRepository.salvar(user);
        }
    }

    public void limparDreamTeam(String email) {
        Usuario user = buscarUsuarioOuFalhar(email);
        user.getDreamTeam().clear();
        user.getDreamTeamIds().clear();
        userRepository.salvar(user);
    }

    // ==========================================
    // VALIDAÇÕES GERAIS
    // ==========================================

    public Usuario validarCredenciais(String email, String senha) {
        Usuario user = userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidas("E-mail ou senha incorretos."));
        
        if (!user.getSenha().equals(senha)) {
            throw new CredenciaisInvalidas("E-mail ou senha incorretos.");
        }
        return user;
    }

    public void validarLimiteCaracter(String texto, String campo) {
        if (texto == null) return;
        int limite = campo.equalsIgnoreCase("nome") ? MAX_CARACTERES_NOME : MAX_CARACTERES_DESC;
        
        if (texto.length() > limite) {
            throw new LimiteCaracter("O campo " + campo + " excede o limite de " + limite + " caracteres.");
        }
    }

    public void validarTamanhoImagem(String url) {
        if (url != null && url.length() > MAX_TAMANHO_IMAGEM) {
            throw new TamanhoImagem("A URL da imagem excede o limite permitido de " + MAX_TAMANHO_IMAGEM + " caracteres.");
        }
    }

    // --- Método Auxiliar ---
    private Usuario buscarUsuarioOuFalhar(String email) {
        return userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }
}