package br.folclore.ui.telas;

import br.folclore.ui.ConfiguracoesUi;
import java.awt.Graphics2D;

public interface Tela {

    default int largura() {
        return ConfiguracoesUi.LARGURA;
    }

    void atualizar();

    void desenhar(Graphics2D g);

    void aoClicar(int x, int y);

    void aoMoverMouse(int x, int y);

    void aoPressionarTecla(int codigo);

    default void aoSoltarTecla(int codigo) {
    }

    default void aoPerderFoco() {
    }

    default void aoSair() {
    }

    default boolean aceitaRepeticaoDeTecla() {
        return true;
    }
}
