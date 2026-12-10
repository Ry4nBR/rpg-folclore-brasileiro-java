package br.folclore.ui.componentes;

import br.folclore.modelo.Personagem;
import java.awt.Graphics2D;

public final class IdentificacaoDePersonagem {
    private static final int ESPACO = 6;

    private IdentificacaoDePersonagem() {}

    public static void desenhar(Graphics2D g, Personagem personagem, int x, int linhaBase, int tamanho) {
        desenhar(g, personagem, "", "", x, linhaBase, tamanho);
    }

    public static void desenhar(Graphics2D g, Personagem personagem, String prefixo, String complemento,
                                int x, int linhaBase, int tamanho) {
        var fonte = g.getFontMetrics();
        int y = linhaBase - (fonte.getAscent() - fonte.getDescent() + tamanho) / 2;
        RepositorioDeRetratos.desenhar(g, personagem, x, y, tamanho);
        g.drawString(prefixo + personagem.getNome() + complemento, x + tamanho + ESPACO, linhaBase);
    }

    public static int largura(Graphics2D g, String texto, int tamanho) {
        return tamanho + ESPACO + g.getFontMetrics().stringWidth(texto);
    }
}
