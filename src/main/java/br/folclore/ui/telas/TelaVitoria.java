package br.folclore.ui.telas;

import br.folclore.batalha.Batalha;
import br.folclore.habilidades.Habilidade;
import br.folclore.itens.Amuleto;
import br.folclore.itens.CatalogoDeAmuletos;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.itens.Pocao;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class TelaVitoria implements Tela {
    private static final CatalogoDePocoes POCOES = new CatalogoDePocoes();
    private static final CatalogoDeAmuletos AMULETOS = new CatalogoDeAmuletos();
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
        g.drawImage(fundo, 0, 0, 960, 540, null);
        g.setColor(new Color(20, 25, 28, 235));
        g.fillRoundRect(115, 37, 730, 474, 20, 20);
        g.setColor(new Color(255, 231, 152));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 38));
        centralizar(g, "Vitória!", 93);

        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        String moedas = "+" + batalha.moedasDaVitoria() + " moedas";
        centralizar(g, batalha.isRevanche() ? moedas : moedas + "    •    +" + batalha.getXpDaVitoria() + " XP", 132);
        Batalha.Saque saque = batalha.saque();
        if (saque != null) {
            centralizar(g, nomeDoItem(saque.itemId()) + " ×" + saque.quantidade(), 164);
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        String extra = recompensaDeCampanha();
        if (extra != null) {
            centralizar(g, extra, 196);
        }
        desenharGanhosDeXp(g);
        botaoContinuar.desenhar(g);
    }

    private void desenharGanhosDeXp(Graphics2D g) {
        int y = 241;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        for (var ganho : batalha.ganhosXp()) {
            int niveis = ganho.nivelDepois() - ganho.nivelAntes();
            String texto = ganho.aliado().getNome() + "  +" + ganho.quantidade() + " XP";
            if (niveis > 0) {
                texto += "    Nível " + ganho.nivelAntes() + " → " + ganho.nivelDepois()
                        + "    +" + 5 * niveis + " PV · +" + niveis + " ATQ, DEF e VEL";
            } else {
                texto += "    Nível " + ganho.nivelDepois();
            }
            centralizar(g, texto, y);
            y += 27;
        }
    }

    private static String nomeDoItem(String id) {
        return POCOES.buscar(id).map(Pocao::nome).orElseGet(
                () -> AMULETOS.buscar(id).map(Amuleto::nome).orElse(id));
    }

    private String recompensaDeCampanha() {
        if (!batalha.isRevanche() && !batalha.liberaPoderNaVitoria() && batalha.getInimigo().ehChefe()) {
            return "+1 ponto de status";
        }
        if (batalha.liberaPoderNaVitoria() && batalha.vencedor() != null
                && !batalha.getInimigo().getHabilidades().isEmpty()) {
            Habilidade habilidade = batalha.getInimigo().getHabilidades().get(0);
            if (batalha.vencedor().getPoderesLiberados().stream().noneMatch(
                    poder -> poder.getNome().equals(habilidade.getNome()))) {
                return "Novo poder liberado: " + habilidade.getNome();
            }
        }
        return null;
    }

    private static void centralizar(Graphics2D g, String texto, int y) {
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(texto, (960 - metricas.stringWidth(texto)) / 2, y);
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
        if (codigo == KeyEvent.VK_ENTER) {
            continuar();
        }
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
