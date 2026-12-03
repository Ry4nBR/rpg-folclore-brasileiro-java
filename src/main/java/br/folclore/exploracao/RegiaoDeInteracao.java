package br.folclore.exploracao;

import java.awt.Rectangle;

public record RegiaoDeInteracao(String id, Tipo tipo, int x, int y, int largura, int altura) {
    public enum Tipo { PORTAL, NPC }

    public RegiaoDeInteracao {
        if (id == null || !id.matches("[a-z0-9_]+") || tipo == null || x < 0 || y < 0
                || largura <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Região de interação inválida: " + id);
        }
    }

    public Rectangle area() {
        return new Rectangle(x, y, largura, altura);
    }

    public boolean contem(double x, double y) {
        return x >= this.x && y >= this.y && x < (long) this.x + largura && y < (long) this.y + altura;
    }
}
