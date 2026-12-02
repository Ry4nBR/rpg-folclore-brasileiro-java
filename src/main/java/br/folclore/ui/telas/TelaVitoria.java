package br.folclore.ui.telas;

import br.folclore.batalha.Batalha;
import br.folclore.habilidades.Habilidade;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class TelaVitoria implements Tela {
    private final GerenciadorDeTelas gerenciador;
    private final Batalha batalha;
    private Runnable aoContinuar;
    private final BufferedImage fundo;
    private final Botao botaoContinuar;

    public TelaVitoria(GerenciadorDeTelas gerenciador, Batalha batalha, Runnable aoContinuar) {
        if (gerenciador == null || batalha == null || aoContinuar == null) {
            throw new IllegalArgumentException("Gerenciador, batalha e callback são obrigatórios.");
        }
        this.gerenciador = gerenciador;
        this.batalha = batalha;
        this.aoContinuar = aoContinuar;
        fundo = CarregadorDeImagens.carregar("/fundos/batalha_generico.png");
        botaoContinuar = new Botao(380, 440, 200, 50, "Continuar", this::continuar);
    }

    private void continuar() {
        Runnable acao = aoContinuar;
        if (acao != null) {
            aoContinuar = null;
            acao.run();
        }
    }

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, null);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 48));
        String titulo = "Vitória!";
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(titulo, (960 - metricas.stringWidth(titulo)) / 2, 180);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        String experiencia = batalha.isRevanche() ? "+" + batalha.moedasDaVitoria() + " moedas"
                : "+" + batalha.getXpDaVitoria() + " XP";
        metricas = g.getFontMetrics();
        g.drawString(experiencia, (960 - metricas.stringWidth(experiencia)) / 2, 235);

        if (batalha.liberaPoderNaVitoria() && !batalha.getInimigo().getHabilidades().isEmpty()) {
            Habilidade habilidade = batalha.getInimigo().getHabilidades().get(0);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
            String poderLiberado = "Novo poder liberado: " + habilidade.getNome();
            metricas = g.getFontMetrics();
            g.drawString(poderLiberado, (960 - metricas.stringWidth(poderLiberado)) / 2, 295);
        }
        botaoContinuar.desenhar(g);
    }

    @Override
    public void aoClicar(int x, int y) {
        botaoContinuar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoContinuar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
    }
}
