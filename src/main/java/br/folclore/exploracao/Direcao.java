package br.folclore.exploracao;

import java.util.List;

public enum Direcao {
    SUL(0, 1), OESTE(-1, 0), LESTE(1, 0), NORTE(0, -1),
    SUDOESTE(-1, 1), NOROESTE(-1, -1), NORDESTE(1, -1), SUDESTE(1, 1);

    private static final List<Direcao> CARDINAIS = List.of(SUL, OESTE, LESTE, NORTE);
    private static final Direcao[][] POR_EIXOS = {
            {NOROESTE, NORTE, NORDESTE},
            {OESTE, null, LESTE},
            {SUDOESTE, SUL, SUDESTE}
    };
    private final int eixoX;
    private final int eixoY;

    Direcao(int eixoX, int eixoY) {
        this.eixoX = eixoX;
        this.eixoY = eixoY;
    }

    public static List<Direcao> cardinais() {
        return CARDINAIS;
    }

    static Direcao dosEixos(int x, int y) {
        return POR_EIXOS[y + 1][x + 1];
    }

    int eixoX() {
        return eixoX;
    }

    int eixoY() {
        return eixoY;
    }

    boolean diagonal() {
        return eixoX != 0 && eixoY != 0;
    }

    Direcao cardinal() {
        return diagonal() ? dosEixos(0, eixoY) : this;
    }
}
