package br.folclore.ui.componentes;

import br.folclore.ui.ConfiguracoesUi;
import java.awt.Color;
import java.awt.Graphics2D;

public final class BarraDaExploracao {
    private final Botao mochila;
    private final Botao equipe;

    public BarraDaExploracao(Runnable abrirMochila, Runnable abrirEquipe) {
        mochila = new Botao(12, 237, 102, 35, "Mochila", abrirMochila);
        equipe = new Botao(126, 237, 102, 35, "Equipe", abrirEquipe);
    }

    public void desenhar(Graphics2D g, boolean interativa) {
        var painel = (Graphics2D) g.create(ConfiguracoesUi.LARGURA, 0,
                ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, ConfiguracoesUi.ALTURA);
        try {
            painel.setColor(new Color(24, 31, 29));
            painel.fillRect(0, 0, ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, ConfiguracoesUi.ALTURA);
            mochila.desenhar(painel);
            equipe.desenhar(painel);
            if (!interativa) {
                painel.setColor(new Color(24, 31, 29, 155));
                painel.fillRect(0, 235, ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, 40);
            }
        } finally {
            painel.dispose();
        }
    }

    public void aoClicar(int x, int y) {
        mochila.clicar(x - ConfiguracoesUi.LARGURA, y);
        equipe.clicar(x - ConfiguracoesUi.LARGURA, y);
    }

    public void aoMoverMouse(int x, int y) {
        mochila.atualizarHover(x - ConfiguracoesUi.LARGURA, y);
        equipe.atualizarHover(x - ConfiguracoesUi.LARGURA, y);
    }
}
