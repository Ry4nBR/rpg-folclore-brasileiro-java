package br.folclore.modelo;

import java.util.ArrayList;
import java.util.List;

public final class CatalogoDeHerois {

    private CatalogoDeHerois() {
    }

    public static List<Personagem> criarTodos() {
        List<Personagem> herois = new ArrayList<>();
        herois.add(CatalogoDePersonagens.criar("saci"));
        herois.add(CatalogoDePersonagens.criar("lobisomem"));
        herois.add(CatalogoDePersonagens.criar("negrinho_do_pastoreio"));
        return herois;
    }

    public static Personagem criarPorNome(String nome) {
        if (nome == null) {
            throw new IllegalArgumentException("O nome do herói não pode ser nulo.");
        }

        return switch (nome) {
            case "Saci" -> CatalogoDePersonagens.criar("saci");
            case "Lobisomem" -> CatalogoDePersonagens.criar("lobisomem");
            case "Negrinho do Pastoreio" -> CatalogoDePersonagens.criar("negrinho_do_pastoreio");
            default -> throw new IllegalArgumentException("Herói desconhecido: " + nome);
        };
    }
}
