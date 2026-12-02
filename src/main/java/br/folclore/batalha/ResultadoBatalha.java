package br.folclore.batalha;

import br.folclore.progressao.Dificuldade;

public enum ResultadoBatalha {
    VITORIA,
    DERROTA,
    FUGA;

    public int xpCompetitivo(int xpBase, Dificuldade dificuldade) {
        return this == VITORIA ? Math.multiplyExact(xpBase, dificuldade.parametros().multiplicadorRecompensa()) : 0;
    }
}
