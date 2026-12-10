package br.folclore.ui.componentes;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Equipe;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class BarraDaExploracao {
    private static final Color FUNDO_RETRATO = new Color(38, 50, 47);
    private static final Color BORDA_TITULAR = new Color(234, 193, 96);
    private static final int ESQUERDA = 12;
    private static final int LARGURA_CARTAO = 102;
    private static final int TAMANHO_RETRATO = 46;
    private final Botao mochila;
    private final Botao equipe;
    private final Botao opcoes;

    public BarraDaExploracao(Runnable abrirMochila, Runnable abrirEquipe, Runnable abrirOpcoes) {
        mochila = new Botao(12, 237, 102, 35, "Mochila", abrirMochila);
        equipe = new Botao(126, 237, 102, 35, "Equipe", abrirEquipe);
        opcoes = new Botao(12, 492, 216, 35, "Opções", abrirOpcoes);
    }

    public void desenhar(Graphics2D g, Equipe equipeAtiva, boolean interativa) {
        var painel = (Graphics2D) g.create(ConfiguracoesUi.LARGURA, 0,
                ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, ConfiguracoesUi.ALTURA);
        try {
            painel.setColor(new Color(24, 31, 29));
            painel.fillRect(0, 0, ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, ConfiguracoesUi.ALTURA);
            mochila.desenhar(painel);
            equipe.desenhar(painel);
            opcoes.desenhar(painel);
            if (!interativa) {
                painel.setColor(new Color(24, 31, 29, 155));
                painel.fillRect(0, 235, ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, 40);
                painel.fillRect(0, 490, ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO, 39);
            }
            desenharRetratos(painel, equipeAtiva);
        } finally {
            painel.dispose();
        }
    }

    private static void desenharRetratos(Graphics2D g, Equipe equipe) {
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g.drawString("Equipe ativa", ESQUERDA, 297);
        var membros = equipe.getMembros();
        var titular = equipe.getTitular();
        for (int i = 0; i < membros.size(); i++) {
            var membro = membros.get(i);
            int x = ESQUERDA + (i % 2) * 114;
            int y = 308 + (i / 2) * 73;
            g.setColor(FUNDO_RETRATO);
            g.fillRoundRect(x, y, LARGURA_CARTAO, 66, 10, 10);
            TemasDaInterface.moldura(g, x, y, LARGURA_CARTAO, 66, 9);
            if (membro == titular) {
                g.setColor(BORDA_TITULAR);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(x, y, LARGURA_CARTAO - 1, 65, 10, 10);
            }
            var retrato = RepositorioDeRetratos.obter(CatalogoDePersonagens.idDe(membro));
            g.drawImage(retrato, x + (LARGURA_CARTAO - TAMANHO_RETRATO) / 2, y + 4,
                    TAMANHO_RETRATO, TAMANHO_RETRATO, null);
            desenharNome(g, membro, x, y + 61, membro == titular ? BORDA_TITULAR : Color.WHITE);
        }
    }

    private static void desenharNome(Graphics2D g, Personagem membro, int x, int y, Color cor) {
        String nome = membro.getNome();
        int slot = 14;
        int espaco = 4;
        int larguraDisponivel = LARGURA_CARTAO - slot - espaco - 8;
        Font fonte = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        int largura = g.getFontMetrics(fonte).stringWidth(nome);
        if (largura > larguraDisponivel) {
            fonte = fonte.deriveFont(12f * larguraDisponivel / largura);
            largura = g.getFontMetrics(fonte).stringWidth(nome);
        }
        g.setFont(fonte);
        g.setColor(cor);
        int textoX = x + (LARGURA_CARTAO - largura - espaco - slot) / 2;
        g.drawString(nome, textoX, y);
        IdentificacaoDePersonagem.desenharSlot(g, membro, textoX + largura + espaco, y - 10, slot);
    }

    public void aoClicar(int x, int y) {
        mochila.clicar(x - ConfiguracoesUi.LARGURA, y);
        equipe.clicar(x - ConfiguracoesUi.LARGURA, y);
        opcoes.clicar(x - ConfiguracoesUi.LARGURA, y);
    }

    public void aoMoverMouse(int x, int y) {
        mochila.atualizarHover(x - ConfiguracoesUi.LARGURA, y);
        equipe.atualizarHover(x - ConfiguracoesUi.LARGURA, y);
        opcoes.atualizarHover(x - ConfiguracoesUi.LARGURA, y);
    }
}
