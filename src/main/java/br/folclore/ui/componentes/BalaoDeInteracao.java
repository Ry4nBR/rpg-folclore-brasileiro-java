package br.folclore.ui.componentes;

import br.folclore.ui.temas.TemasDaInterface;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;

public final class BalaoDeInteracao {
    private BalaoDeInteracao() {}

    public static Rectangle desenhar(Graphics2D g, double alvoX, double alvoY, boolean portal) {
        var quadro = (Graphics2D) g.create();
        try {
            String texto = portal ? "[E] Viajar" : "[E] Conversar";
            quadro.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            var metricas = quadro.getFontMetrics();
            int largura = metricas.stringWidth(texto) + 24;
            int x = Math.max(12, Math.min(948 - largura, (int) Math.round(alvoX) - largura / 2));
            int y = Math.max(12, Math.min(492, (int) Math.round(alvoY) - 42));
            var area = new Rectangle(x, y, largura, 30);
            quadro.setColor(new Color(255, 246, 218));
            quadro.fillRoundRect(x, y, largura, 30, 12, 12);
            quadro.fillPolygon(new Polygon(new int[]{x + largura / 2 - 5, x + largura / 2 + 5, x + largura / 2},
                    new int[]{y + 28, y + 28, y + 36}, 3));
            quadro.setColor(new Color(50, 34, 20));
            quadro.setStroke(new BasicStroke(1.5f));
            if (!TemasDaInterface.moldura(quadro, x, y, largura, 30, 8)) {
                quadro.drawRoundRect(x, y, largura, 30, 12, 12);
            }
            quadro.drawString(texto, x + 12, y + 20);
            return area;
        } finally {
            quadro.dispose();
        }
    }
}
