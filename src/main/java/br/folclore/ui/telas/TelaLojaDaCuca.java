package br.folclore.ui.telas;

import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.itens.Pocao;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.RepositorioDeIconesDeItens;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

public final class TelaLojaDaCuca implements Tela {
    private static final int X_LISTA = 57;
    private static final int Y_LISTA = 111;
    private static final int LARGURA_LISTA = 492;
    private static final int ALTURA_LINHA = 34;
    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/menu_clareira.png");
    private final SessaoDeJogo sessao;
    private final CheckpointDaClareira checkpoint;
    private final List<Pocao> produtos;
    private final Runnable voltar;
    private final Botao botaoVoltar;
    private final Botao botaoComprar;
    private final Botao botaoConfirmar;
    private final Botao botaoCancelar;
    private int selecionado;
    private Pocao compraPendente;
    private String mensagem = "";

    public TelaLojaDaCuca(SessaoDeJogo sessao, Runnable voltar) {
        this(sessao, voltar, null);
    }

    public TelaLojaDaCuca(SessaoDeJogo sessao, Runnable voltar, CheckpointDaClareira checkpoint) {
        this.sessao = sessao;
        this.checkpoint = checkpoint;
        this.voltar = voltar;
        produtos = sessao.pocoesDaLoja();
        botaoVoltar = new Botao(57, 469, 157, 40, "Voltar (Esc)", voltar);
        botaoComprar = new Botao(594, 358, 287, 41, "Comprar (Enter)", this::prepararCompra);
        botaoConfirmar = new Botao(594, 358, 139, 41, "Confirmar", this::confirmar);
        botaoCancelar = new Botao(742, 358, 139, 41, "Cancelar", this::cancelar);
    }

    private void prepararCompra() {
        compraPendente = produtos.get(selecionado);
        mensagem = "Confirmar a compra de uma unidade?";
    }

    private void confirmar() {
        Pocao pocao = compraPendente;
        if (pocao != null) {
            compraPendente = null;
            var resultado = sessao.comprarPocao(pocao.id(), 1);
            mensagem = resultado.mensagem();
            if (resultado.comprou() && checkpoint != null && !checkpoint.salvar()) {
                mensagem = "Compra concluída. Falha ao salvar.";
            }
        }
    }

    private void cancelar() {
        compraPendente = null;
        mensagem = "";
    }

    @Override
    public void atualizar() {}

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(new Color(28, 23, 20, 244));
        g.fillRoundRect(35, 28, 890, 493, 22, 22);
        TemasDaInterface.moldura(g, 35, 28, 890, 493, 22);
        g.setColor(new Color(254, 232, 189));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g.drawString("Loja da Cuca", 57, 70);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        RepositorioDeIconesDeItens.desenhar(g, RepositorioDeIconesDeItens.MOEDA, 685, 50, 26);
        g.drawString(sessao.moedas() + " moedas", 716, 69);
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g.drawString("Poção", 99, 101);
        g.drawString("Preço", 392, 101);
        g.drawString("Mochila", 466, 101);
        for (int i = 0; i < produtos.size(); i++) {
            desenharProduto(g, i);
        }
        desenharDetalhe(g);
        botaoVoltar.desenhar(g);
    }

    private void desenharProduto(Graphics2D g, int indice) {
        Pocao pocao = produtos.get(indice);
        int y = Y_LISTA + indice * ALTURA_LINHA;
        g.setColor(indice == selecionado ? new Color(110, 82, 45) : new Color(60, 47, 36));
        g.fillRoundRect(X_LISTA, y, LARGURA_LISTA, ALTURA_LINHA - 2, 8, 8);
        TemasDaInterface.moldura(g, X_LISTA, y, LARGURA_LISTA, ALTURA_LINHA - 2, 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        RepositorioDeIconesDeItens.desenhar(g, pocao.id(), 63, y + 1, 30);
        g.drawString(pocao.nome(), 99, y + 22);
        g.drawString(Integer.toString(pocao.preco()), 405, y + 22);
        g.drawString(Integer.toString(sessao.inventario().quantidade(pocao.id())), 489, y + 22);
    }

    private void desenharDetalhe(Graphics2D g) {
        Pocao pocao = produtos.get(selecionado);
        g.setColor(new Color(57, 44, 33));
        g.fillRoundRect(570, 110, 335, 341, 16, 16);
        TemasDaInterface.moldura(g, 570, 110, 335, 341, 17);
        g.setColor(new Color(255, 237, 200));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        g.drawString(pocao.nome(), 594, 150);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        RepositorioDeIconesDeItens.desenhar(g, pocao.id(), 594, 168, 76);
        desenharTexto(g, pocao.descricao(), 682, 193, 199);
        desenharTexto(g, mensagem, 594, 285, 286);
        if (compraPendente == null) {
            botaoComprar.desenhar(g);
        } else {
            botaoConfirmar.desenhar(g);
            botaoCancelar.desenhar(g);
        }
    }

    private static void desenharTexto(Graphics2D g, String texto, int x, int y, int largura) {
        String linha = "";
        for (String palavra : texto.split(" ")) {
            String proxima = linha.isEmpty() ? palavra : linha + " " + palavra;
            if (g.getFontMetrics().stringWidth(proxima) > largura) {
                g.drawString(linha, x, y);
                y += 24;
                linha = palavra;
            } else {
                linha = proxima;
            }
        }
        g.drawString(linha, x, y);
    }

    @Override
    public void aoClicar(int x, int y) {
        if (compraPendente != null) {
            botaoConfirmar.clicar(x, y);
            botaoCancelar.clicar(x, y);
            return;
        }
        if (x >= X_LISTA && x < X_LISTA + LARGURA_LISTA && y >= Y_LISTA
                && y < Y_LISTA + produtos.size() * ALTURA_LINHA) {
            selecionar((y - Y_LISTA) / ALTURA_LINHA);
        }
        botaoComprar.clicar(x, y);
        botaoVoltar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoVoltar.atualizarHover(x, y);
        botaoComprar.atualizarHover(x, y);
        botaoConfirmar.atualizarHover(x, y);
        botaoCancelar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (compraPendente != null) {
            switch (codigo) {
                case KeyEvent.VK_ENTER -> confirmar();
                case KeyEvent.VK_ESCAPE -> cancelar();
                default -> { }
            }
            return;
        }
        switch (codigo) {
            case KeyEvent.VK_UP -> selecionar(selecionado - 1);
            case KeyEvent.VK_DOWN -> selecionar(selecionado + 1);
            case KeyEvent.VK_ENTER -> prepararCompra();
            case KeyEvent.VK_ESCAPE -> voltar.run();
            default -> { }
        }
    }

    private void selecionar(int indice) {
        selecionado = Math.floorMod(indice, produtos.size());
        mensagem = "";
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
