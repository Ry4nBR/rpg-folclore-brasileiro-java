package br.folclore.ui.componentes;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

public final class ConfirmacaoDeTeleporte {
    private final CaixaDeTexto caixa;
    private final String pergunta;
    private final Consumer<Boolean> responder;
    private boolean sim;
    private boolean respondida;

    public ConfirmacaoDeTeleporte(Rectangle area, String destino, Consumer<Boolean> responder) {
        this.responder = responder;
        pergunta = "Deseja se teleportar para " + destino + "?";
        caixa = new CaixaDeTexto(area.x, area.y, area.width, area.height);
        atualizarTexto();
    }

    public void desenhar(Graphics2D g) {
        caixa.desenhar(g);
    }

    public void aoPressionarTecla(int codigo) {
        if (respondida) {
            return;
        }
        switch (codigo) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_UP -> selecionar(true);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_DOWN -> selecionar(false);
            case KeyEvent.VK_ENTER -> responder();
            case KeyEvent.VK_ESCAPE -> {
                sim = false;
                responder();
            }
            default -> { }
        }
    }

    private void responder() {
        respondida = true;
        responder.accept(sim);
    }

    private void selecionar(boolean sim) {
        this.sim = sim;
        atualizarTexto();
    }

    private void atualizarTexto() {
        caixa.definirTexto(pergunta + (sim ? "\n\n> Sim       Não" : "\n\n  Sim     > Não"));
        caixa.completar();
    }
}
