package br.folclore.ui.telas;

import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public final class TelaDificuldades implements Tela {
    private static final String[] NOMES = {"Fogo", "Planta", "Água"};
    private static final Dificuldade[] MODOS = Dificuldade.values();
    private final SessaoDeJogo sessao;
    private final Runnable voltar;
    private final CheckpointDaClareira checkpoint;
    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/menu_clareira.png");
    private final Botao botaoAplicar = new Botao(547, 457, 254, 42, "Aplicar (Enter)", this::aplicar);
    private final Botao botaoVoltar;
    private final Botao[][] escolhas = new Botao[NOMES.length][MODOS.length];
    private int arena;
    private Dificuldade modo;
    private String mensagem = "";

    public TelaDificuldades(SessaoDeJogo sessao, Runnable voltar) {
        this(sessao, voltar, null);
    }

    public TelaDificuldades(SessaoDeJogo sessao, Runnable voltar, CheckpointDaClareira checkpoint) {
        this.sessao = sessao;
        this.voltar = voltar;
        this.checkpoint = checkpoint;
        modo = sessao.progressoDeArenas().selecionada(arena);
        botaoVoltar = new Botao(155, 457, 175, 42, "Voltar (Esc)", voltar);
        for (int i = 0; i < NOMES.length; i++) {
            int indice = i;
            for (Dificuldade dificuldade : MODOS) {
                int x = 360 + dificuldade.ordinal() * 141;
                int y = 125 + i * 100;
                escolhas[i][dificuldade.ordinal()] = new Botao(x, y, 130, 36,
                        dificuldade.nome(), () -> selecionar(indice, dificuldade));
            }
        }
    }

    private void selecionar(int arena, Dificuldade dificuldade) {
        this.arena = arena;
        modo = dificuldade;
        mensagem = "";
    }

    private void aplicar() {
        Dificuldade anterior = sessao.progressoDeArenas().selecionada(arena);
        if (sessao.selecionarDificuldade(arena, modo)) {
            mensagem = "Arena de " + NOMES[arena] + " em " + modo.nome() + ".";
            if (anterior != modo && checkpoint != null && !checkpoint.salvar()) {
                mensagem = "Dificuldade alterada. Falha ao salvar o jogo.";
            }
        } else {
            mensagem = motivoDaTrava(arena, modo);
        }
    }

    private String motivoDaTrava(int indice, Dificuldade dificuldade) {
        if (!sessao.progressoDeArenas().liberada(indice, Dificuldade.MEDIO)) {
            return "Conclua esta arena no Fácil para liberar o Médio.";
        }
        if (dificuldade == Dificuldade.DIFICIL) {
            return "Conclua esta arena no Médio para liberar o Difícil.";
        }
        return "";
    }

    @Override
    public void atualizar() {}

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(new Color(24, 23, 18, 235));
        g.fillRoundRect(128, 35, 704, 481, 18, 18);
        TemasDaInterface.moldura(g, 128, 35, 704, 481, 18);
        g.setColor(new Color(255, 238, 196));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g.drawString("Dificuldade das arenas", 155, 82);
        for (int i = 0; i < NOMES.length; i++) {
            desenharArena(g, i);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.drawString(mensagem.isEmpty() ? "Use as setas para escolher uma arena e uma dificuldade." : mensagem,
                155, 428);
        botaoVoltar.desenhar(g);
        botaoAplicar.desenhar(g);
    }

    private void desenharArena(Graphics2D g, int indice) {
        int y = 116 + indice * 100;
        g.setColor(indice == arena ? new Color(75, 67, 41) : new Color(49, 44, 33));
        g.fillRoundRect(153, y, 647, 88, 10, 10);
        TemasDaInterface.moldura(g, 153, y, 647, 88, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        g.drawString("Arena de " + NOMES[indice], 169, y + 27);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.drawString("Atual " + sessao.progressoDeArenas().selecionada(indice).nome(), 169, y + 52);
        for (Dificuldade dificuldade : MODOS) {
            int posicao = dificuldade.ordinal();
            escolhas[indice][posicao].desenhar(g);
            boolean liberada = sessao.progressoDeArenas().liberada(indice, dificuldade);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            g.setColor(indice == arena && modo == dificuldade ? new Color(250, 217, 128) : Color.LIGHT_GRAY);
            String estado = indice == arena && modo == dificuldade
                    ? (liberada ? "Selecionado" : "Bloqueado") : (liberada ? "Liberado" : "Bloqueado");
            g.drawString(estado, 366 + 141 * posicao, y + 71);
        }
    }

    @Override
    public void aoClicar(int x, int y) {
        for (Botao[] linha : escolhas) {
            for (Botao botao : linha) {
                botao.clicar(x, y);
            }
        }
        botaoAplicar.clicar(x, y);
        botaoVoltar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        for (Botao[] linha : escolhas) {
            for (Botao botao : linha) {
                botao.atualizarHover(x, y);
            }
        }
        botaoAplicar.atualizarHover(x, y);
        botaoVoltar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_UP -> moverArena(-1);
            case KeyEvent.VK_DOWN -> moverArena(1);
            case KeyEvent.VK_LEFT -> selecionar(arena, MODOS[Math.floorMod(modo.ordinal() - 1, MODOS.length)]);
            case KeyEvent.VK_RIGHT -> selecionar(arena, MODOS[(modo.ordinal() + 1) % MODOS.length]);
            case KeyEvent.VK_ENTER -> aplicar();
            case KeyEvent.VK_ESCAPE -> voltar.run();
            default -> { }
        }
    }

    private void moverArena(int direcao) {
        int destino = Math.floorMod(arena + direcao, NOMES.length);
        selecionar(destino, sessao.progressoDeArenas().selecionada(destino));
    }
}
