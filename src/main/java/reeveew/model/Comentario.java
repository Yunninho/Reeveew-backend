package reeveew.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Comentario {
    private String id;
    private String texto;
    private Usuario autor;
    private LocalDateTime dataCriacao;
    
    // Salva apenas os IDs no JSON para evitar loop infinito (referência circular)
    private String idReviewPai;
    private String idComentarioPai;

    // A lista de respostas fica na memória (transient = não vai para o JSON)
    private transient List<Comentario> respostas;

    public Comentario(String texto, Usuario autor, String idReviewPai) {
        this.id = UUID.randomUUID().toString();
        this.texto = texto;
        this.autor = autor;
        this.dataCriacao = LocalDateTime.now();
        this.idReviewPai = idReviewPai;
        this.respostas = new ArrayList<>();
    }

    // --- Getters e Setters ---

    public String getId() { 
        return id; 
    }
    
    public String getTexto() { 
        return texto; 
    }
    
    public void setTexto(String texto) { 
        this.texto = texto; 
    }

    public Usuario getAutor() { 
        return autor; 
    }
    
    public void setAutor(Usuario autor) { 
        this.autor = autor; 
    }

    public LocalDateTime getDataCriacao() { 
        return dataCriacao; 
    }
    
    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getIdReviewPai() { 
        return idReviewPai; 
    }
    
    public String getIdComentarioPai() { 
        return idComentarioPai; 
    }
    
    public void setIdComentarioPai(String idComentarioPai) { 
        this.idComentarioPai = idComentarioPai; 
    }

    public List<Comentario> getRespostas() {
        if (respostas == null) {
            respostas = new ArrayList<>();
        }
        return respostas;
    }
}