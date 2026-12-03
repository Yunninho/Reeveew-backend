package reeveew.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Usuario {
    private String nome;
    private String email;
    private String senha;
    private String fotoPerfil;
    private String descricao;
    private String tituloTreinador;
    private Integer pokemonFavoritoId;
    
    private List<Integer> dreamTeamIds;
    
    private transient List<Pokemon> dreamTeam;
    private transient List<Review> reviews;

    public Usuario(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.fotoPerfil = "";
        this.descricao = "";
        this.dreamTeamIds = new ArrayList<>();
        this.dreamTeam = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    public Usuario(String nome, String email) {
        this(nome, email, "123456"); // Define uma senha padrão provisória
    }


    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }


    public List<Integer> getDreamTeamIds() {
        if (dreamTeamIds == null) {
            dreamTeamIds = new ArrayList<>();
        }
        return dreamTeamIds;
    }

    public List<Pokemon> getDreamTeam() {
        if (dreamTeam == null) {
            dreamTeam = new ArrayList<>();
        }
        return dreamTeam;
    }

    public List<Review> getReviews() {
        if (reviews == null) {
            reviews = new ArrayList<>();
        }
        return reviews;
    }

    public String getTituloTreinador() { return tituloTreinador; }
    
    public void setTituloTreinador(String tituloTreinador) { this.tituloTreinador = tituloTreinador; }

    public Integer getPokemonFavoritoId() { return pokemonFavoritoId; }

    public void setPokemonFavoritoId(Integer pokemonFavoritoId) { this.pokemonFavoritoId = pokemonFavoritoId; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Usuario usuario = (Usuario) obj;
        return Objects.equals(email, usuario.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}