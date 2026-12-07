package br.folclore.ui.telas;

import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.FalaDaCuca;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public final class TelaConversaDaCuca implements Tela {
    private final Tela fundo;
    private final Runnable aceitar;
    private final Runnable voltar;
    private final FalaDaCuca fala = new FalaDaCuca(
            "Venha descansar, meu bem. Aqui você e seus amigos estão seguros. "
            + "Posso cuidar dos seus ferimentos e ajudar na jornada. Aceita minha ajuda?");
    private final Botao sim = new Botao(224, 476, 128, 32, "Sim", () -> responder(true));
    private final Botao nao = new Botao(372, 476, 128, 32, "Não", () -> responder(false));
    private boolean escolhaSim;
    private boolean respondida;

    public TelaConversaDaCuca(Tela fundo, Runnable aceitar, Runnable voltar) {
        this.fundo = fundo;
        this.aceitar = aceitar;
        this.voltar = voltar;
        atualizarSelecao();
    }

    @Override
    public int largura() {
        return fundo.largura();
    }

    @Override
    public void atualizar() {}

    @Override
    public void desenhar(Graphics2D g) {
        fundo.desenhar(g);
        Graphics2D contexto = (Graphics2D) g.create();
        try {
            contexto.setColor(new Color(0, 0, 0, 100));
            contexto.fillRect(0, 0, largura(), 540);
            fala.desenhar(contexto);
            sim.desenhar(contexto);
            nao.desenhar(contexto);
        } finally {
            contexto.dispose();
        }
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_UP, KeyEvent.VK_A, KeyEvent.VK_W -> escolhaSim = true;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_DOWN, KeyEvent.VK_D, KeyEvent.VK_S -> escolhaSim = false;
            case KeyEvent.VK_ENTER -> responder(escolhaSim);
            case KeyEvent.VK_ESCAPE -> responder(false);
            default -> { }
        }
        atualizarSelecao();
    }

    @Override
    public void aoClicar(int x, int y) {
        sim.clicar(x, y);
        nao.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        if (sim.contem(x, y)) escolhaSim = true;
        if (nao.contem(x, y)) escolhaSim = false;
        atualizarSelecao();
    }

    private void atualizarSelecao() {
        sim.atualizarHover(escolhaSim ? 225 : -1, 477);
        nao.atualizarHover(escolhaSim ? -1 : 373, 477);
    }

    private void responder(boolean aceitou) {
        if (!respondida) {
            respondida = true;
            (aceitou ? aceitar : voltar).run();
        }
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
