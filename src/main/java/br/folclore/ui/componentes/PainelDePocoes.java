package br.folclore.ui.componentes;

import br.folclore.itens.Amuleto;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.itens.CatalogoDeAmuletos;
import br.folclore.itens.Inventario;
import br.folclore.itens.Pocao;
import br.folclore.modelo.Personagem;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.BiPredicate;

public final class PainelDePocoes {
    private static final CatalogoDePocoes CATALOGO = new CatalogoDePocoes();
    private static final CatalogoDeAmuletos AMULETOS = new CatalogoDeAmuletos();
    private static final int TOPO = 117;
    private static final int ALTURA_ITEM = 25;
    private static final int TOPO_ALVOS = 213;
    private static final int ALTURA_ALVO = 24;
    private final List<Pocao> itens;
    private final Inventario inventario;
    private final List<Personagem> equipe;
    private final Personagem usuario;
    private final List<Amuleto> amuletos;
    private final boolean emBatalha;
    private final BiPredicate<Pocao, Personagem> usar;
    private final Runnable voltar;
    private final Botao botaoVoltar;
    private final Botao botaoSelecionar;
    private int itemAtual;
    private int alvoAtual;
    private boolean escolhendoAlvo;
    private String mensagem = "";

    public PainelDePocoes(Inventario inventario, List<Personagem> equipe, Personagem usuario, boolean emBatalha,
                          BiPredicate<Pocao, Personagem> usar, Runnable voltar) {
        this.inventario = inventario;
        this.equipe = equipe;
        this.usuario = usuario;
        this.emBatalha = emBatalha;
        amuletos = inventario.amuletosEmEstoque(AMULETOS);
        this.usar = usar;
        this.voltar = voltar;
        itens = inventario.pocoesEmEstoque(CATALOGO);
        botaoVoltar = new Botao(76, 388, 173, 36, "Voltar (Esc)", this::voltar);
        botaoSelecionar = new Botao(578, 388, 248, 36, "Selecionar (Enter)", this::avancar);
    }

    private Pocao item() {
        return itens.get(itemAtual);
    }

    private boolean podeUsarItem() {
        return !itens.isEmpty() && (emBatalha || item().tipo() == Pocao.Tipo.CURA
                || item().tipo() == Pocao.Tipo.REANIMACAO);
    }

    private List<Personagem> alvos() {
        if (item().tipo() == Pocao.Tipo.ATAQUE && usuario != null) {
            return List.of(usuario);
        }
        return switch (item().alvo()) {
            case ALIADO_CONSCIENTE -> equipe.stream().filter(Personagem::estaVivo).toList();
            case ALIADO_ABATIDO -> equipe.stream().filter(p -> !p.estaVivo()).toList();
            case EQUIPE -> List.of();
        };
    }

    private void avancar() {
        if (itens.isEmpty()) {
            voltar.run();
            return;
        }
        if (!podeUsarItem()) {
            return;
        }
        if (!escolhendoAlvo) {
            escolhendoAlvo = true;
            alvoAtual = 0;
            mensagem = "";
            return;
        }
        var candidatos = alvos();
        if (candidatos.isEmpty() && item().alvo() != Pocao.Alvo.EQUIPE) {
            mensagem = "Não há um alvo elegível.";
            return;
        }
        Personagem alvo = candidatos.isEmpty() ? null : candidatos.get(alvoAtual);
        if (!usar.test(item(), alvo)) {
            mensagem = "A poção não pôde ser aplicada.";
        }
    }

    private void voltar() {
        if (escolhendoAlvo) {
            escolhendoAlvo = false;
            mensagem = "";
        } else {
            voltar.run();
        }
    }

    public void desenhar(Graphics2D g) {
        g.setColor(new Color(20, 24, 30, 245));
        g.fillRoundRect(54, 52, 852, 392, 16, 16);
        TemasDaInterface.moldura(g, 54, 52, 852, 392, 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        g.drawString("Mochila", 76, 94);
        if (itens.isEmpty()) {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            g.drawString("Sua mochila não tem poções disponíveis.", 76, 153);
        } else {
            for (int i = 0; i < itens.size(); i++) {
                Pocao pocao = itens.get(i);
                int y = TOPO + i * ALTURA_ITEM;
                faixa(g, 76, y, 390, ALTURA_ITEM - 2, i == itemAtual);
                g.drawString(pocao.nome() + "  ×" + inventario.quantidade(pocao.id()), 108, y + 16);
                RepositorioDeIconesDeItens.desenhar(g, pocao.id(), 83, y + 1, 21);
            }
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            desenharDescricao(g, item().descricao());
            if (!podeUsarItem()) {
                g.drawString("Disponível para uso em batalha.", 492, TOPO_ALVOS + 16);
            }
            if (escolhendoAlvo) {
                desenharAlvos(g);
            }
            g.setColor(Color.WHITE);
            g.drawString(mensagem, 492, 376);
            botaoSelecionar.setHabilitado(podeUsarItem());
            botaoSelecionar.desenhar(g);
        }
        if (!amuletos.isEmpty()) {
            g.setColor(Color.LIGHT_GRAY);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            g.drawString("Amuletos", 76, 381);
            int x = 143;
            for (Amuleto amuleto : amuletos) {
                RepositorioDeIconesDeItens.desenhar(g, amuleto.id(), x, 365, 21);
                String quantidade = "×" + inventario.quantidade(amuleto.id());
                g.drawString(quantidade, x + 22, 381);
                x += 32 + g.getFontMetrics().stringWidth(quantidade);
            }
        }
        botaoVoltar.desenhar(g);
    }

    private void desenharAlvos(Graphics2D g) {
        var candidatos = alvos();
        if (candidatos.isEmpty()) {
            g.drawString(item().alvo() == Pocao.Alvo.EQUIPE ? "Alvo: equipe aliada" : "Nenhum alvo elegível.",
                    492, TOPO_ALVOS + 16);
        }
        for (int i = 0; i < candidatos.size(); i++) {
            Personagem aliado = candidatos.get(i);
            int y = TOPO_ALVOS + i * ALTURA_ALVO;
            faixa(g, 492, y, 334, ALTURA_ALVO - 2, i == alvoAtual);
            IdentificacaoDePersonagem.desenhar(g, aliado, "",
                    "  PV " + aliado.getPvAtual() + "/" + aliado.getPvMaximo(), 501, y + 16, 20);
        }
    }

    private static void desenharDescricao(Graphics2D g, String texto) {
        String linha = "";
        int y = 142;
        for (String palavra : texto.split(" ")) {
            String candidata = linha.isEmpty() ? palavra : linha + " " + palavra;
            if (g.getFontMetrics().stringWidth(candidata) > 332) {
                g.drawString(linha, 492, y);
                y += 21;
                linha = palavra;
            } else {
                linha = candidata;
            }
        }
        g.drawString(linha, 492, y);
    }

    private static void faixa(Graphics2D g, int x, int y, int largura, int altura, boolean selecionada) {
        g.setColor(selecionada ? new Color(61, 105, 125) : new Color(57, 63, 72));
        g.fillRoundRect(x, y, largura, altura, 7, 7);
        TemasDaInterface.moldura(g, x, y, largura, altura, 5);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
    }

    public void aoClicar(int x, int y) {
        if (!escolhendoAlvo && x >= 76 && x < 466 && y >= TOPO && y < TOPO + ALTURA_ITEM * itens.size()) {
            itemAtual = (y - TOPO) / ALTURA_ITEM;
            mensagem = "";
        } else if (escolhendoAlvo && x >= 492 && x < 826 && y >= TOPO_ALVOS
                && y < TOPO_ALVOS + ALTURA_ALVO * alvos().size()) {
            alvoAtual = (y - TOPO_ALVOS) / ALTURA_ALVO;
            mensagem = "";
        }
        if (!itens.isEmpty()) {
            botaoSelecionar.clicar(x, y);
        }
        botaoVoltar.clicar(x, y);
    }

    public void aoMoverMouse(int x, int y) {
        botaoVoltar.atualizarHover(x, y);
        botaoSelecionar.atualizarHover(x, y);
    }

    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_ENTER -> avancar();
            case KeyEvent.VK_ESCAPE -> voltar();
            case KeyEvent.VK_UP -> mover(-1);
            case KeyEvent.VK_DOWN -> mover(1);
            default -> { }
        }
    }

    private void mover(int deslocamento) {
        if (escolhendoAlvo && !alvos().isEmpty()) {
            alvoAtual = Math.floorMod(alvoAtual + deslocamento, alvos().size());
        } else if (!escolhendoAlvo && !itens.isEmpty()) {
            itemAtual = Math.floorMod(itemAtual + deslocamento, itens.size());
        }
        mensagem = "";
    }
}
