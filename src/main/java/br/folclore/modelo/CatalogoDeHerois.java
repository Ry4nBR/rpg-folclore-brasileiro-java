package br.folclore.modelo;

import java.util.ArrayList;
import java.util.List;

public final class CatalogoDeHerois {
    private static final List<String> IDS = List.of("saci", "lobisomem", "negrinho_do_pastoreio");

    private CatalogoDeHerois() {
    }

    public static List<Personagem> criarTodos() {
        List<Personagem> herois = new ArrayList<>();
        IDS.forEach(id -> herois.add(CatalogoDePersonagens.criar(id)));
        return herois;
    }

    public static boolean inicial(String id) {
        return id != null && IDS.contains(id);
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
