package br.folclore.ui.componentes;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

public final class ConfirmacaoSimNao {
    private final CaixaDeTexto caixa;
    private final Consumer<Boolean> responder;
    private final Botao botaoSim;
    private final Botao botaoNao;
    private final int centro;
    private final int yDosBotoes;
    private boolean sim;
    private boolean respondida;

    public ConfirmacaoSimNao(Rectangle area, String pergunta, Consumer<Boolean> responder) {
        this.responder = responder;
        caixa = new CaixaDeTexto(area.x, area.y, area.width, area.height);
        caixa.definirTexto(pergunta);
        caixa.completar();
        centro = area.x + area.width / 2;
        yDosBotoes = area.y + area.height - 43;
        botaoSim = new Botao(centro - 112, yDosBotoes, 104, 32, "Sim", () -> responder(true));
        botaoNao = new Botao(centro + 8, yDosBotoes, 104, 32, "Não", () -> responder(false));
        selecionar(false);
    }

    public void desenhar(Graphics2D g) {
        caixa.desenhar(g);
        botaoSim.desenhar(g);
        botaoNao.desenhar(g);
    }

    public void aoClicar(int x, int y) {
        botaoSim.clicar(x, y);
        botaoNao.clicar(x, y);
    }

    public void aoMoverMouse(int x, int y) {
        if (botaoSim.contem(x, y)) {
            selecionar(true);
        } else if (botaoNao.contem(x, y)) {
            selecionar(false);
        }
    }

    public void aoPressionarTecla(int codigo) {
        if (respondida) {
            return;
        }
        switch (codigo) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_UP -> selecionar(true);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_DOWN -> selecionar(false);
            case KeyEvent.VK_ENTER -> responder(sim);
            case KeyEvent.VK_ESCAPE -> responder(false);
            default -> { }
        }
    }

    private void responder(boolean resposta) {
        if (!respondida) {
            respondida = true;
            responder.accept(resposta);
        }
    }

    private void selecionar(boolean sim) {
        this.sim = sim;
        botaoSim.atualizarHover(sim ? centro - 60 : -1, yDosBotoes);
        botaoNao.atualizarHover(sim ? -1 : centro + 60, yDosBotoes);
    }
}
