package br.folclore.ui.telas;

import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.modelo.CatalogoDeHerois;
import br.folclore.modelo.Personagem;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.IdentificacaoDePersonagem;
import br.folclore.ui.componentes.NormalizadorDeNomes;
import br.folclore.ui.componentes.RepositorioDeRetratos;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.Consumer;

public class TelaSelecaoPersonagem implements Tela {

    private final Runnable voltar;
    private final Consumer<Personagem> aoConfirmar;
    private final List<Personagem> opcoes = CatalogoDeHerois.criarTodos();
    private int indiceSelecionado = -1;
    private final Botao botaoConfirmar;
    private final Botao botaoVoltar;

    public TelaSelecaoPersonagem(GerenciadorDeTelas gerenciador, Consumer<Personagem> aoConfirmar) {
        this(aoConfirmar, () -> gerenciador.trocarPara(new TelaInicial(gerenciador)));
    }

    public TelaSelecaoPersonagem(Consumer<Personagem> aoConfirmar, Runnable voltar) {
        this.voltar = voltar;
        this.aoConfirmar = aoConfirmar;
        botaoConfirmar = new Botao(380, 450, 200, 50, "Confirmar", () -> confirmarSelecao());
        botaoConfirmar.setHabilitado(false);
        botaoVoltar = new Botao(40, 460, 160, 40, "Voltar", voltar);
    }

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(new Color(25, 45, 70));
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 40));
        String titulo = "Escolha seu personagem";
        FontMetrics metricas = g.getFontMetrics();
        int x = (ConfiguracoesUi.LARGURA - metricas.stringWidth(titulo)) / 2;
        g.setColor(Color.WHITE);
        g.drawString(titulo, x, 70);

        int[] posicoesX = {100, 380, 660};
        int alturaCartao = TemasDaInterface.personalizado() ? 311 : 300;
        g.setStroke(new java.awt.BasicStroke(3));
        g.setColor(Color.WHITE);
        for (int posicaoX : posicoesX) {
            g.fillRect(posicaoX, 110, 200, alturaCartao);
            g.setColor(Color.BLACK);
            if (!TemasDaInterface.moldura(g, posicaoX, 110, 200, alturaCartao, 11)) {
                g.drawRect(posicaoX, 110, 199, alturaCartao - 1);
            }
            g.setColor(Color.WHITE);
        }

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        g.setColor(Color.BLACK);
        for (int i = 0; i < opcoes.size(); i++) {
            Personagem personagem = opcoes.get(i);
            int posicaoX = posicoesX[i];
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            if (IdentificacaoDePersonagem.largura(g, personagem.getNome(), 16) > 178) {
                g.setFont(g.getFont().deriveFont(11f));
            }
            IdentificacaoDePersonagem.desenhar(g, personagem, posicaoX + 8, 145, 16);
            g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
            g.drawString(personagem.getTipo().getRotulo(), posicaoX + 10, 165);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        }

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        g.setColor(Color.BLACK);
        for (int i = 0; i < opcoes.size(); i++) {
            Personagem personagem = opcoes.get(i);
            int posicaoX = posicoesX[i];
            g.drawString("PV: " + personagem.getPvMaximo(), posicaoX + 10, 350);
            g.drawString("ATQ: " + personagem.getAtaque(), posicaoX + 10, 370);
            g.drawString("DEF: " + personagem.getDefesa(), posicaoX + 10, 390);
            g.drawString("VEL: " + personagem.getVelocidade(), posicaoX + 10, 410);
            g.drawImage(RepositorioDeRetratos.obter(NormalizadorDeNomes.paraId(personagem.getNome())),
                    posicaoX + 20, 180, 160, 160, null);
            g.setColor(Color.DARK_GRAY);
            if (!TemasDaInterface.moldura(g, posicaoX + 20, 180, 160, 160, 9)) {
                g.drawRect(posicaoX + 20, 180, 159, 159);
            }
            g.setColor(Color.BLACK);
        }

        if (indiceSelecionado >= 0) {
            int posicaoX = posicoesX[indiceSelecionado];
            g.setStroke(new java.awt.BasicStroke(4));
            g.setColor(Color.YELLOW);
            g.drawRect(posicaoX - 2, 108, 204, alturaCartao + 4);
        }

        botaoConfirmar.desenhar(g);
        botaoVoltar.desenhar(g);
    }

    @Override
    public void aoClicar(int x, int y) {
        int[] posicoesX = {100, 380, 660};
        for (int i = 0; i < opcoes.size(); i++) {
            int posicaoX = posicoesX[i];
            if (x >= posicaoX && x <= posicaoX + 200
                    && y >= 110 && y <= 410) {
                indiceSelecionado = i;
                break;
            }
        }
        botaoConfirmar.setHabilitado(indiceSelecionado >= 0);
        botaoConfirmar.clicar(x, y);
        botaoVoltar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoConfirmar.atualizarHover(x, y);
        botaoVoltar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (codigo == KeyEvent.VK_LEFT) {
            indiceSelecionado = indiceSelecionado <= 0
                    ? opcoes.size() - 1
                    : indiceSelecionado - 1;
        } else if (codigo == KeyEvent.VK_RIGHT) {
            indiceSelecionado = (indiceSelecionado + 1) % opcoes.size();
        } else if (codigo == KeyEvent.VK_ENTER) {
            confirmarSelecao();
        } else if (codigo == KeyEvent.VK_ESCAPE) {
            voltar.run();
        }
        botaoConfirmar.setHabilitado(indiceSelecionado >= 0);
    }

    private void confirmarSelecao() {
        if (indiceSelecionado >= 0 && aoConfirmar != null) {
            aoConfirmar.accept(opcoes.get(indiceSelecionado));
        }
    }
}
