package br.folclore.ui.componentes;

import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.exploracao.DefinicaoMapa;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.NpcDeMapa;
import br.folclore.exploracao.RegiaoDeInteracao;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

public final class MiniMapa {
    private static final int X = ConfiguracoesUi.LARGURA + 24, Y = 38, LARGURA = 192, ALTURA = 144;
    private static final int MOLDURA_X = X - 19, MOLDURA_Y = Y - 35, TAMANHO_MOLDURA = 230;
    private static final BufferedImage MOLDURA = CarregadorDeImagens.carregarDisponivel("/fundos/moldura_mapa.png");
    private static final Color JOGADOR = new Color(70, 230, 255);
    private static final Color INIMIGO = new Color(255, 74, 74);
    private static final Color PORTAL = new Color(218, 144, 255);
    private final DefinicaoMapa mapa;
    private final List<NpcDeMapa> npcs;
    private final BufferedImage miniatura = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);

    public MiniMapa(DefinicaoMapa mapa, BufferedImage imagem, List<NpcDeMapa> npcs) {
        this.mapa = mapa;
        this.npcs = List.copyOf(npcs);
        var g = miniatura.createGraphics();
        try {
            g.drawImage(imagem, 0, 0, LARGURA, ALTURA, null);
        } finally {
            g.dispose();
        }
    }

    public void desenhar(Graphics2D g, EstadoExploracao estado, ProjecaoDoMapa camera, SessaoDeJogo sessao) {
        var quadro = (Graphics2D) g.create();
        try {
            if (MOLDURA == null || TemasDaInterface.personalizado()) {
                quadro.setColor(new Color(15, 19, 19, 235));
                quadro.fillRoundRect(X - 12, 12, LARGURA + 24, 202, 12, 12);
            }
            quadro.drawImage(miniatura, X, Y, null);
            if (!TemasDaInterface.moldura(quadro, X - 12, 12, LARGURA + 24, 202, 16) && MOLDURA != null) {
                quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                quadro.drawImage(MOLDURA, MOLDURA_X, MOLDURA_Y, TAMANHO_MOLDURA, TAMANHO_MOLDURA, null);
            }
            quadro.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            int tituloX = X + (LARGURA - quadro.getFontMetrics().stringWidth("Minimapa")) / 2;
            desenharRotulo(quadro, "Minimapa", tituloX, 29, Color.WHITE);
            var canto = camera.paraMapa(0, 0);
            var fim = camera.paraMapa(ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
            quadro.setStroke(new BasicStroke(1.5f));
            quadro.setColor(Color.WHITE);
            quadro.draw(new Rectangle2D.Double(px(canto.getX()), py(canto.getY()),
                    (fim.getX() - canto.getX()) * LARGURA / mapa.largura(),
                    (fim.getY() - canto.getY()) * ALTURA / mapa.altura()));
            for (var regiao : mapa.regioes()) {
                if (regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL) {
                    ponto(quadro, regiao.area().getCenterX(), regiao.area().getCenterY(), PORTAL, 3);
                }
            }
            for (var npc : npcs) {
                boolean inimigo = npc.indiceEncontro() >= 0;
                boolean vencido = inimigo && npc.indiceEncontro() < sessao.getEncontrosVencidos();
                ponto(quadro, npc.x(), npc.y(), vencido ? Color.GRAY : inimigo ? INIMIGO : Color.GREEN, 5);
                if (inimigo) {
                    quadro.setColor(Color.WHITE);
                    quadro.drawString(Integer.toString(npc.indiceEncontro() + 1),
                            (int) px(npc.x()) + 7, (int) py(npc.y()) + 4);
                }
            }
            ponto(quadro, estado.x(), estado.y(), JOGADOR, 4);
            quadro.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            desenharRotulo(quadro, "Você", X + 24, 196, JOGADOR);
            desenharRotulo(quadro, mapa.indiceArena() >= 0 ? "Inimigos" : "Cuca", X + 73, 196,
                    mapa.indiceArena() >= 0 ? INIMIGO : Color.GREEN);
            desenharRotulo(quadro, "Portais", X + 135, 196, PORTAL);
            desenharRotulo(quadro, "Cinza: desafio vencido", X + 38, 209, Color.WHITE);
        } finally {
            quadro.dispose();
        }
    }

    private static void desenharRotulo(Graphics2D g, String texto, int x, int y, Color cor) {
        g.setColor(Color.BLACK);
        g.drawString(texto, x + 1, y + 1);
        g.setColor(cor);
        g.drawString(texto, x, y);
    }

    private double px(double x) { return X + x * LARGURA / mapa.largura(); }
    private double py(double y) { return Y + y * ALTURA / mapa.altura(); }

    private void ponto(Graphics2D g, double x, double y, Color cor, int raio) {
        int telaX = (int) Math.round(px(x)), telaY = (int) Math.round(py(y));
        g.setColor(Color.BLACK);
        g.fillOval(telaX - raio - 1, telaY - raio - 1, 2 * raio + 3, 2 * raio + 3);
        g.setColor(cor);
        g.fillOval(telaX - raio, telaY - raio, 2 * raio + 1, 2 * raio + 1);
    }
}
