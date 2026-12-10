package br.folclore.ui.telas;

import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class TelaDerrota implements Tela {
    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/fundo_derrota.png");
    private Runnable aoRecomecar;
    private final Botao botaoRecomecar;

    public TelaDerrota(GerenciadorDeTelas gerenciador, Runnable aoRecomecar) {
        if (gerenciador == null || aoRecomecar == null) {
            throw new IllegalArgumentException("Gerenciador e callback são obrigatórios.");
        }
        this.aoRecomecar = aoRecomecar;
        botaoRecomecar = new Botao(360, 400, 240, 50, "Renascer", this::recomecar);
    }

    private void recomecar() {
        Runnable acao = aoRecomecar;
        if (acao != null) {
            aoRecomecar = null;
            acao.run();
        }
    }

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(new Color(0, 0, 0, 100));
        g.fillRoundRect(270, 302, 420, 168, 24, 24);
        TemasDaInterface.moldura(g, 270, 302, 420, 168, 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 48));
        String titulo = "Derrota";
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(titulo, (ConfiguracoesUi.LARGURA - metricas.stringWidth(titulo)) / 2, 350);

        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 20));
        String mensagem = "Sua equipe voltará à Clareira.";
        metricas = g.getFontMetrics();
        g.drawString(mensagem, (ConfiguracoesUi.LARGURA - metricas.stringWidth(mensagem)) / 2, 380);
        botaoRecomecar.desenhar(g);
    }

    @Override
    public void aoClicar(int x, int y) {
        botaoRecomecar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoRecomecar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (codigo == KeyEvent.VK_ENTER || codigo == KeyEvent.VK_ESCAPE) {
            recomecar();
        }
    }
}
