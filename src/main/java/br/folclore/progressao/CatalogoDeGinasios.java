package br.folclore.progressao;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Tipo;
import java.util.List;

public final class CatalogoDeGinasios {
    private CatalogoDeGinasios() {
    }

    public static Ginasio criarGinasioDeFogo() {
        return new Ginasio("Ginásio do Fogo", Tipo.FOGO, List.of(
                CatalogoDePersonagens.criar("mae_de_ouro"),
                CatalogoDePersonagens.criar("batatao"),
                CatalogoDePersonagens.criar("mula_sem_cabeca")));
    }

    public static Ginasio criarGinasioDePlanta() {
        return new Ginasio("Ginásio da Planta", Tipo.PLANTA, List.of(
                CatalogoDePersonagens.criar("curupira"),
                CatalogoDePersonagens.criar("caipora"),
                CatalogoDePersonagens.criar("capelobo")));
    }

    public static Ginasio criarGinasioDeAgua() {
        return new Ginasio("Ginásio da Água", Tipo.AGUA, List.of(
                CatalogoDePersonagens.criar("iara"),
                CatalogoDePersonagens.criar("boto_cor_de_rosa"),
                CatalogoDePersonagens.criar("honorato")));
    }
}
