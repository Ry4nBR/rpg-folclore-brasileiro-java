package br.folclore.ui.componentes;

import br.folclore.modelo.ProgressaoDeNivel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class BarraDeXp {
    private static final Color FUNDO = new Color(29, 37, 53);
    private static final Color PROGRESSO = new Color(52, 106, 144);
    private static final Color LIMITE = new Color(83, 91, 118);

    private BarraDeXp() {}

    public static void desenhar(Graphics2D g, int x, int y, int largura, int altura, ProgressaoDeNivel nivel) {
        if (largura <= 2 || altura <= 2) {
            return;
        }
        Graphics2D contexto = (Graphics2D) g.create();
        try {
            int preenchido = nivel.nivelMaximo() ? largura - 2
                    : (int) ((long) (largura - 2) * nivel.xpNoNivel() / nivel.custoDoProximoNivel());
            contexto.setColor(FUNDO);
            contexto.fillRect(x, y, largura, altura);
            contexto.setColor(PROGRESSO);
            contexto.fillRect(x + 1, y + 1, preenchido, altura - 2);
            contexto.setColor(LIMITE);
            contexto.drawRect(x, y, largura - 1, altura - 1);

            String texto = nivel.nivelMaximo() ? "Nível máximo"
                    : "Nv. " + nivel.nivel() + "   " + nivel.xpNoNivel() + "/" + nivel.custoDoProximoNivel() + " XP";
            int tamanho = Math.min(13, altura - 4);
            contexto.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamanho));
            var metricas = contexto.getFontMetrics();
            if (metricas.stringWidth(texto) > largura - 8) {
                texto = "Nv. " + nivel.nivel();
            }
            contexto.clipRect(x + 1, y + 1, largura - 2, altura - 2);
            contexto.setColor(Color.WHITE);
            contexto.drawString(texto, x + (largura - metricas.stringWidth(texto)) / 2,
                    y + (altura - metricas.getHeight()) / 2 + metricas.getAscent());
        } finally {
            contexto.dispose();
        }
    }
}
