package br.folclore.ui.telas;

import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class TelaCreditos implements Tela {
    private static final int DURACAO_ROLAGEM = 900;
    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/creditos.png");
    private final Runnable aoTerminar;
    private int deslocamentoVertical;
    private boolean finalizado;

    public TelaCreditos(GerenciadorDeTelas gerenciador) {
        if (gerenciador == null) {
            throw new IllegalArgumentException("O gerenciador de telas não pode ser nulo.");
        }
        this.aoTerminar = () -> gerenciador.trocarPara(new TelaInicial(gerenciador));
    }

    public TelaCreditos(Runnable aoTerminar) {
        this.aoTerminar = Objects.requireNonNull(aoTerminar, "A ação ao terminar é obrigatória.");
    }

    @Override
    public void atualizar() {
        if (deslocamentoVertical < DURACAO_ROLAGEM) {
            deslocamentoVertical++;
        }
        if (deslocamentoVertical >= DURACAO_ROLAGEM) {
            finalizar();
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        g.setColor(Color.WHITE);
        desenharLinhaCentralizada(g, "RPG do Folclore Brasileiro", 30, 600 - deslocamentoVertical);
        desenharLinhaCentralizada(g, "Ryan Amorim (Back-end, POO, Lógica de Batalha, IA)",
                20, 690 - deslocamentoVertical);
        desenharLinhaCentralizada(g, "Guilherme Aparecido (Front-end, UI, Save, Áudio)",
                20, 780 - deslocamentoVertical);
        desenharLinhaCentralizada(g, "Inspirado no folclore brasileiro",
                20, 870 - deslocamentoVertical);
        TemasDaInterface.moldura(g, 11, 11, ConfiguracoesUi.LARGURA - 22, ConfiguracoesUi.ALTURA - 22, 19);
    }

    @Override
    public void aoClicar(int x, int y) {
    }

    @Override
    public void aoMoverMouse(int x, int y) {
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (codigo == KeyEvent.VK_ESCAPE || codigo == KeyEvent.VK_ENTER) {
            finalizar();
        }
    }

    private void desenharLinhaCentralizada(Graphics2D g, String texto, int tamanhoFonte, int y) {
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, tamanhoFonte));
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(texto, (ConfiguracoesUi.LARGURA - metricas.stringWidth(texto)) / 2, y);
    }

    private void finalizar() {
        if (!finalizado) {
            finalizado = true;
            aoTerminar.run();
        }
    }
}
