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

    private static final int MAX_CARACTERES_NOME = 20;
    private static final int MAX_CARACTERES_DESC = 150;
    private static final int MAX_TAMANHO_IMAGEM = 255; 
    private static final int MAX_DREAM_TEAM = 6;

    public UserService(UserRepository userRepository, PokemonRepository pokemonRepository, ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.pokemonRepository = pokemonRepository;
        this.reviewRepository = reviewRepository;
        

        this.userRepository.setPokemonRepository(pokemonRepository);
    }


    public void mudarNome(String email, String novoNome) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarLimiteCaracter(novoNome, "nome");
        user.setNome(novoNome);
        userRepository.salvar(user);
    }

    public void mudarTituloTreinador(String email, String titulo) {
        validarLimiteCaracter(titulo, "titulo");
        Usuario user = buscarUsuarioOuFalhar(email);
        user.setTituloTreinador(titulo);
        userRepository.salvar(user);
    }

    public void mudarFotoPerfil(String email, String novaFoto) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarTamanhoImagem(novaFoto);
        user.setFotoPerfil(novaFoto);
        userRepository.salvar(user);
    }

    public void definirPokemonFavorito(String email, int pokemonId) {
        Usuario user = buscarUsuarioOuFalhar(email);
        pokemonRepository.buscarPorId(pokemonId)
                .orElseThrow(() -> new PokemonInvalido("Pokémon favorito não encontrado."));
        
        user.setPokemonFavoritoId(pokemonId);
        userRepository.salvar(user);
    }

    public void editarDescricao(String email, String novaDesc) {
        Usuario user = buscarUsuarioOuFalhar(email);
        validarLimiteCaracter(novaDesc, "descricao");
        user.setDescricao(novaDesc);
        userRepository.salvar(user);
    }

    public Review adicionarReview(String emailAutor, int pokemonId, Nota nota, String avaliacao) {
        Usuario autor = buscarUsuarioOuFalhar(emailAutor);
        

        Pokemon pokemon = pokemonRepository.buscarPorId(pokemonId)
                .orElseThrow(() -> new PokemonInvalido("Pokémon não encontrado na Pokédex."));

        if (reviewRepository.buscarPorAutorEPokemon(emailAutor, pokemonId).isPresent()) {
            throw new ReviewDuplicada("Você já avaliou este Pokémon.");
        }

        Review novaReview = new Review(nota, avaliacao, pokemon, autor);
        reviewRepository.salvar(novaReview);
        autor.getReviews().add(novaReview); 
        return novaReview;
    }

    public void editarReview(Review review, Usuario autor, Nota novaNota, String novaDesc) {
        if (review == null || autor == null || !review.pertenceAoAutor(autor)) {
            throw new IllegalArgumentException("Você só pode editar suas próprias reviews.");
        }
        if (novaNota == null) {
            throw new NotaInvalida("A nota da review não pode ser nula.");
        }
        if (novaDesc != null && novaDesc.length() > 500) {
            throw new LimiteCaractere("O comentário excede o limite de 500 caracteres.");
        }
        review.editarConteudo(novaNota, novaDesc);
        reviewRepository.atualizar(review);
    }

    public void deletarReview(Review review, Usuario autor) {
        if (review == null || autor == null || !review.pertenceAoAutor(autor)) {
            throw new IllegalArgumentException("Você só pode excluir suas próprias reviews.");
        }
        if (!reviewRepository.remover(review)) {
            throw new IllegalArgumentException("A review não foi encontrada.");
        }
        autor.getReviews().remove(review);
    }


    public void adicionarPokeDreamTeam(String email, int pokemonId) {
        Usuario user = buscarUsuarioOuFalhar(email);
        
        Pokemon pokemon = pokemonRepository.buscarPorId(pokemonId)
                .orElseThrow(() -> new PokemonInvalido("Pokémon não encontrado."));

        if (user.getDreamTeam().stream().anyMatch(membro -> membro.getId() == pokemonId)) {
            throw new IllegalArgumentException("Esse Pokémon já está no seu Dream Team.");
        }
        if (user.getDreamTeam().size() >= MAX_DREAM_TEAM) {
            throw new DreamTeamCheio("O Dream Team já possui o limite de 6 Pokémons.");
        }


        user.getDreamTeam().add(pokemon);
        user.getDreamTeamIds().add(pokemon.getId());
        userRepository.salvar(user);
    }

    public void removerPokeDreamTeam(String email, int pokemonId) {
        Usuario user = buscarUsuarioOuFalhar(email);
        boolean removido = user.getDreamTeam().removeIf(p -> p.getId() == pokemonId);
        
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
            throw new LimiteCaractere("O campo " + campo + " excede o limite de " + limite + " caracteres.");
        }
    }

    public void validarTamanhoImagem(String url) {
        if (url != null && url.length() > MAX_TAMANHO_IMAGEM) {
            throw new TamanhoImagem("A URL da imagem excede o limite permitido de " + MAX_TAMANHO_IMAGEM + " caracteres.");
        }
    }

    private Usuario buscarUsuarioOuFalhar(String email) {
        return userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }
}