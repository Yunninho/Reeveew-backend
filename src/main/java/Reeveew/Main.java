package Reeveew;

import Reeveew.model.*;

import java.time.format.DateTimeFormatter;

public class Main {
    public static void main(String[] args) {

        System.out.println("TESTES :]");

        Usuario elise = new Usuario("Elise", "e260299@dac.unicamp.br");

        Review review1 = new Review(Nota.BOM, null , null, elise);
        
        System.out.println("Autor: " + review1.getAutor().getNome());
        //System.out.println("Pokemon: " + review1.getPokemon().getNome()); 
        //pokemon null porque não foi implementado. entendeores de pokemon façam o favor :D
        System.out.println("Nota inicial: " + review1.getNota());
        System.out.println("Comentário: " + review1.getAvaliacao());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        System.out.println("Data de Criação: " + review1.getDataCriacao().format(formatter));

        System.out.println(review1.temComentario());

        review1.editarConteudo(Nota.EXCELENTE, "fofo e forte. foforte!");

        System.out.println(review1.temComentario());

        System.out.println("Comentário: " + review1.getAvaliacao());

    }
}