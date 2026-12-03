package reeveew.repository;

import reeveew.model.Comentario;
import reeveew.model.Review;
import reeveew.model.Usuario;
import reeveew.persistence.JsonStorage;

import java.util.*;

public class ComentarioRepository {

    private final List<Comentario> todosComentarios = new ArrayList<>();
    private final ReviewRepository reviewRepo;
    private final UserRepository userRepo;

    public ComentarioRepository(ReviewRepository reviewRepo, UserRepository userRepo) {
        this.reviewRepo = reviewRepo;
        this.userRepo = userRepo;
        load();
    }

    private void load() {
        List<Comentario> carregados = JsonStorage.loadList(JsonStorage.COMENTARIOS_FILE, JsonStorage.listOf(Comentario.class));
        Map<String, Comentario> mapa = new HashMap<>();

        // 1º Passo: Reconectar autores e guardar no mapa
        for (Comentario c : carregados) {
            Usuario u = userRepo.buscarPorEmail(c.getAutor().getEmail()).orElse(c.getAutor());
            c.setAutor(u);
            mapa.put(c.getId(), c);
            todosComentarios.add(c);
        }

        // 2º Passo: Montar a árvore de comentários (Pai -> Filho)
        for (Comentario c : carregados) {
            if (c.getIdComentarioPai() != null && mapa.containsKey(c.getIdComentarioPai())) {
                // É resposta de outro comentário
                Comentario pai = mapa.get(c.getIdComentarioPai());
                pai.getRespostas().add(c);
            } else if (c.getIdReviewPai() != null) {
                // É comentário raiz da Review
                reviewRepo.listarTodas().stream()
                        .filter(r -> r.getId().equals(c.getIdReviewPai()))
                        .findFirst()
                        .ifPresent(r -> r.getComentarios().add(c));
            }
        }
    }

    private void persist() {
        JsonStorage.save(JsonStorage.COMENTARIOS_FILE, todosComentarios);
    }

    public Comentario salvar(Comentario comentario) {
        todosComentarios.add(comentario);
        persist();
        return comentario;
    }
    
    public List<Comentario> listarTodos() {
        return new ArrayList<>(todosComentarios);
    }
}