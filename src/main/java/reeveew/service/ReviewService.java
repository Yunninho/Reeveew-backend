package reeveew.service;

import reeveew.exception.LimiteCaractere;
import reeveew.exception.NotaInvalida;
import reeveew.model.Nota;
import reeveew.model.Pokemon;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.model.Comentario;
import reeveew.repository.ReviewRepository;
import reeveew.repository.ComentarioRepository;
import reeveew.service.ReviewService;

import java.util.Comparator;
import java.util.List;

public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ComentarioRepository comentarioRepository;
    private static final int MAX_CARACTERES = 500; 

    public ReviewService(ReviewRepository reviewRepository, ComentarioRepository comentarioRepository) {
        this.reviewRepository = reviewRepository;
        this.comentarioRepository = comentarioRepository;
    }

    // CRIAÇÃO 
    
    public Review criarReview(Nota nota, String avaliacao, Pokemon pokemon, Usuario autor) {
        if (nota == null) {
            throw new NotaInvalida("A nota da review não pode ser nula.");
        }

        if (avaliacao != null && avaliacao.length() > MAX_CARACTERES) {
            throw new LimiteCaractere("O comentário excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Review novaReview = new Review(nota, avaliacao, pokemon, autor);
        return reviewRepository.salvar(novaReview);
    }

    public Review criarReviewCompleta(Nota notaGeral, String avaliacao, Pokemon pokemon, Usuario autor, 
                                      Integer notaForca, Integer notaDesign, Integer notaCompetitivo) {
        
        if (notaGeral == null) throw new NotaInvalida("A nota geral é obrigatória.");
        
        validarNotaAspecto(notaForca, "Força");
        validarNotaAspecto(notaDesign, "Design");
        validarNotaAspecto(notaCompetitivo, "Competitivo");

        Review novaReview = new Review(notaGeral, avaliacao, pokemon, autor);
        novaReview.setNota(notaGeral);
        novaReview.setNotaForca(notaForca);
        novaReview.setNotaDesign(notaDesign);
        novaReview.setNotaCompetitivo(notaCompetitivo);

        return reviewRepository.salvar(novaReview); 
    }

    private void validarNotaAspecto(Integer nota, String aspecto) {
        if (nota != null && (nota < 1 || nota > 5)) {
            throw new NotaInvalida("A nota de " + aspecto + " deve ser entre 1 e 5.");
        }
    }


    // COMENTÁRIOS E RESPOSTAS

    public Comentario comentarReview(String texto, Review review, Usuario autor) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new LimiteCaractere("O comentário não pode estar vazio.");
        }
        if (texto.length() > MAX_CARACTERES) {
            throw new LimiteCaractere("O comentário excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Comentario novo = new Comentario(texto, autor, review.getId());
        review.getComentarios().add(novo);
        return comentarioRepository.salvar(novo);
    }

    public Comentario responderComentario(String texto, Comentario comentarioPai, Usuario autor) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new LimiteCaractere("A resposta não pode estar vazia.");
        }
        if (texto.length() > MAX_CARACTERES) {
            throw new LimiteCaractere("A resposta excede o limite de " + MAX_CARACTERES + " caracteres.");
        }

        Comentario resposta = new Comentario(texto, autor, comentarioPai.getIdReviewPai());
        resposta.setIdComentarioPai(comentarioPai.getId());
        
        comentarioPai.getRespostas().add(resposta);
        return comentarioRepository.salvar(resposta);
    }

    // FILTROS E FEED

    public List<Review> filtrarPorPokemon(int pokemonId) {
        return reviewRepository.buscarPorPokemon(pokemonId);
    }

    public List<Review> filtrarPorAutor(String emailAutor) {
        return reviewRepository.listarTodas().stream()
                .filter(review -> review.getAutor() != null
                        && review.getAutor().getEmail().equalsIgnoreCase(emailAutor))
                .toList();
    }

    public List<Review> filtrarPorMenorNota() {
        List<Review> todas = reviewRepository.listarTodas();
        todas.sort(Comparator.comparingInt(r -> r.getNota().getValor()));
        return todas;
    }

    public List<Review> filtrarPorMaiorNota() {
        List<Review> todas = reviewRepository.listarTodas();
        todas.sort((r1, r2) -> Integer.compare(r2.getNota().getValor(), r1.getNota().getValor()));
        return todas;
    }

    public List<Review> listarFeedPublico() {
        List<Review> todas = reviewRepository.listarTodas();
        todas.sort((r1, r2) -> r2.getDataCriacao().compareTo(r1.getDataCriacao()));
        return todas;
    }
}