package br.folclore.ui.telas;

import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.temas.CatalogoDeMolduras;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

public final class TelaConfiguracoes implements Tela {
    private static final int COLUNAS = 7;
    private static final int X_GRADE = 53;
    private static final int Y_GRADE = 116;
    private static final int PASSO_X = 80;
    private static final int PASSO_Y = 64;
    private static final Color PAINEL = new Color(22, 27, 25, 246);
    private static final Color OURO = new Color(251, 212, 132);
    private final TemasDaInterface temas;
    private final Runnable voltar;
    private final TelaExploracao exploracao;
    private final Botao botaoVoltar;
    private final Botao botaoSalvar;
    private final Botao botaoTexto;
    private final Botao botaoAvanco;
    private TemasDaInterface.Dialogos dialogos;
    private int selecionado;
    private String mensagem = "";

    public TelaConfiguracoes(TemasDaInterface temas, Runnable voltar) {
        this(temas, voltar, null);
    }

    TelaConfiguracoes(TemasDaInterface temas, Runnable voltar, TelaExploracao exploracao) {
        this.temas = temas;
        this.voltar = voltar;
        this.exploracao = exploracao;
        dialogos = temas.dialogos();
        selecionado = temas.temas().indexOf(temas.atual());
        botaoVoltar = new Botao(53, 460, 180, 42, "Voltar (Esc)", voltar);
        botaoSalvar = new Botao(637, 460, 258, 42, "Salvar opções (Enter)", this::salvar);
        botaoTexto = new Botao(637, 365, 258, 34, "", this::alternarTexto);
        botaoAvanco = new Botao(637, 407, 258, 34, "", this::alternarAvanco);
        atualizarRotulos();
    }

    private void salvar() {
        mensagem = temas.salvar(temas.temas().get(selecionado), dialogos)
                ? "Opções salvas." : "Não foi possível salvar as opções.";
    }

    private void alternarTexto() {
        dialogos = new TemasDaInterface.Dialogos(!dialogos.textoInstantaneo(), dialogos.avancoAutomatico());
        atualizarRotulos();
    }

    private void alternarAvanco() {
        dialogos = new TemasDaInterface.Dialogos(dialogos.textoInstantaneo(), !dialogos.avancoAutomatico());
        atualizarRotulos();
    }

    private void atualizarRotulos() {
        botaoTexto.definirRotulo(dialogos.textoInstantaneo() ? "Texto: Instantâneo (T)" : "Texto: Normal (T)");
        botaoAvanco.definirRotulo(dialogos.avancoAutomatico() ? "Avanço: Automático (A)" : "Avanço: Manual (A)");
        mensagem = "";
    }

    @Override
    public void atualizar() {}

    @Override
    public int largura() {
        return exploracao == null ? Tela.super.largura() : exploracao.largura();
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(CarregadorDeImagens.carregar("/fundos/menu_iniciar.png"), 0, 0,
                ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(PAINEL);
        g.fillRoundRect(31, 23, 898, 497, 20, 20);
        TemasDaInterface.moldura(g, 31, 23, 898, 497, 23);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g.drawString("Configurações", 53, 66);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        g.drawString("Molduras dos menus", 53, 96);
        for (int i = 0; i < temas.temas().size(); i++) {
            var tema = temas.temas().get(i);
            Rectangle area = areaDoTema(i);
            g.setColor(i == selecionado ? OURO : tema.equals(temas.atual()) ? new Color(138, 187, 156) : PAINEL);
            g.fillRoundRect(area.x, area.y, area.width, area.height, 9, 9);
            desenharAmostra(g, tema, area.x + 3, area.y + 3, area.width - 6, area.height - 6, 12);
        }
        desenharPrevia(g);
        botaoTexto.desenhar(g);
        botaoAvanco.desenhar(g);
        botaoVoltar.desenhar(g);
        botaoSalvar.desenhar(g);
        if (exploracao != null) {
            exploracao.desenharBarra(g, false);
        }
    }

    private void desenharPrevia(Graphics2D g) {
        var tema = temas.temas().get(selecionado);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        g.drawString(tema.nome(), 637, 152);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.drawString("Aplicado: " + temas.atual().nome(), 637, 181);
        desenharAmostra(g, tema, 637, 202, 258, 155, 28);
        desenharAmostra(g, tema, 683, 286, 165, 41, 11);
        g.setColor(Color.WHITE);
        g.drawString("Prévia de diálogo", 660, 254);
        g.drawString(dialogos.avancoAutomatico() ? "Sem clique" : "Enter ou clique", 717, 312);
        g.setColor(OURO);
        g.drawString(mensagem, 251, 486);
    }

    private static void desenharAmostra(Graphics2D g, CatalogoDeMolduras.Tema tema,
                                       int x, int y, int largura, int altura, int canto) {
        g.setColor(new Color(44, 53, 48));
        g.fillRoundRect(x, y, largura, altura, 8, 8);
        if (!CatalogoDeMolduras.desenhar(g, tema, x, y, largura, altura, canto)) {
            g.setColor(new Color(180, 180, 180));
            g.drawRoundRect(x, y, largura - 1, altura - 1, 8, 8);
        }
    }

    private static Rectangle areaDoTema(int indice) {
        return new Rectangle(X_GRADE + indice % COLUNAS * PASSO_X,
                Y_GRADE + indice / COLUNAS * PASSO_Y, PASSO_X - 7, PASSO_Y - 7);
    }

    private void selecionar(int indice) {
        selecionado = Math.floorMod(indice, temas.temas().size());
        mensagem = "";
    }

    @Override
    public void aoClicar(int x, int y) {
        for (int i = 0; i < temas.temas().size(); i++) {
            if (areaDoTema(i).contains(x, y)) {
                selecionar(i);
                return;
            }
        }
        botaoVoltar.clicar(x, y);
        botaoSalvar.clicar(x, y);
        botaoTexto.clicar(x, y);
        botaoAvanco.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoVoltar.atualizarHover(x, y);
        botaoSalvar.atualizarHover(x, y);
        botaoTexto.atualizarHover(x, y);
        botaoAvanco.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_LEFT -> selecionar(selecionado - 1);
            case KeyEvent.VK_RIGHT -> selecionar(selecionado + 1);
            case KeyEvent.VK_UP -> selecionar(selecionado - COLUNAS);
            case KeyEvent.VK_DOWN -> selecionar(selecionado + COLUNAS);
            case KeyEvent.VK_ENTER -> salvar();
            case KeyEvent.VK_ESCAPE -> voltar.run();
            case KeyEvent.VK_T -> alternarTexto();
            case KeyEvent.VK_A -> alternarAvanco();
            default -> {}
        }
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
