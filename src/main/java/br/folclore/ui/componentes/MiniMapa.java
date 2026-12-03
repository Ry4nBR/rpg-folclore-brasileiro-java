package br.folclore.ui.componentes;

import br.folclore.exploracao.DefinicaoMapa;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.NpcDeMapa;
import br.folclore.exploracao.RegiaoDeInteracao;
import br.folclore.progressao.SessaoDeJogo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

public final class MiniMapa {
    private static final int X = 744, Y = 38, LARGURA = 192, ALTURA = 144;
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
            quadro.setColor(new Color(15, 19, 19, 235));
            quadro.fillRoundRect(X - 12, 12, LARGURA + 24, 202, 12, 12);
            quadro.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            quadro.setColor(Color.WHITE);
            quadro.drawString("Minimapa", X, 29);
            quadro.drawImage(miniatura, X, Y, null);
            var canto = camera.paraMapa(0, 0);
            var fim = camera.paraMapa(960, 540);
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
            quadro.setColor(JOGADOR);
            quadro.drawString("Você", X, 196);
            quadro.setColor(mapa.indiceArena() >= 0 ? INIMIGO : Color.GREEN);
            quadro.drawString(mapa.indiceArena() >= 0 ? "Inimigos" : "Cuca", X + 45, 196);
            quadro.setColor(PORTAL);
            quadro.drawString("Portais", X + 116, 196);
            quadro.setColor(Color.LIGHT_GRAY);
            quadro.drawString("Cinza: desafio vencido", X, 209);
        } finally {
            quadro.dispose();
        }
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
