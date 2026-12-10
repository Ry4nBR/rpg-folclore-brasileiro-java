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
    private static final int PAINEL_X = X - 12, PAINEL_Y = 8, PAINEL_LARGURA = LARGURA + 24, PAINEL_ALTURA = 214;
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
            quadro.clipRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA);
            quadro.setColor(new Color(15, 19, 19, 235));
            quadro.fillRoundRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, 12, 12);
            if (!TemasDaInterface.moldura(quadro, PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, 16)
                    && MOLDURA != null) {
                quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                quadro.drawImage(MOLDURA, PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, null);
            }
            quadro.drawImage(miniatura, X, Y, null);
            quadro.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            desenharRotulo(quadro, "Minimapa", X + LARGURA / 2, 28, Color.WHITE);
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
            quadro.setColor(new Color(15, 19, 19, 235));
            quadro.fillRoundRect(X, 185, LARGURA, 30, 8, 8);
            desenharRotulo(quadro, "Você", X + LARGURA / 6, 197, JOGADOR);
            desenharRotulo(quadro, mapa.indiceArena() >= 0 ? "Inimigos" : "Cuca", X + LARGURA / 2, 197,
                    mapa.indiceArena() >= 0 ? INIMIGO : Color.GREEN);
            desenharRotulo(quadro, "Portais", X + LARGURA * 5 / 6, 197, PORTAL);
            desenharRotulo(quadro, "Cinza: desafio vencido", X + LARGURA / 2, 211, Color.WHITE);
        } finally {
            quadro.dispose();
        }
    }

    private static void desenharRotulo(Graphics2D g, String texto, int centroX, int y, Color cor) {
        int x = centroX - g.getFontMetrics().stringWidth(texto) / 2;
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
