package br.folclore.ui.componentes;

import br.folclore.modelo.Personagem;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public final class IdentificacaoDePersonagem {
    private static final int ESPACO = 6;
    private static final Color FUNDO_SLOT = new Color(22, 29, 27);
    private static final Color BORDA_SLOT = new Color(150, 133, 95);

    private IdentificacaoDePersonagem() {}

    public static void desenhar(Graphics2D g, Personagem personagem, int x, int linhaBase, int tamanho) {
        desenhar(g, personagem, "", "", x, linhaBase, tamanho);
    }

    public static void desenhar(Graphics2D g, Personagem personagem, String prefixo, String complemento,
                                int x, int linhaBase, int tamanho) {
        var fonte = g.getFontMetrics();
        int y = linhaBase - (fonte.getAscent() - fonte.getDescent() + tamanho) / 2;
        RepositorioDeRetratos.desenhar(g, personagem, x, y, tamanho);
        String nome = prefixo + personagem.getNome();
        int textoX = x + tamanho + ESPACO;
        g.drawString(nome, textoX, linhaBase);
        int slotX = textoX + fonte.stringWidth(nome) + ESPACO;
        int tamanhoSlot = Math.min(tamanho, 22);
        desenharSlot(g, personagem, slotX, y + (tamanho - tamanhoSlot) / 2, tamanhoSlot);
        g.drawString(complemento, slotX + tamanhoSlot, linhaBase);
    }

    public static int largura(Graphics2D g, String texto, int tamanho) {
        return tamanho + 2 * ESPACO + Math.min(tamanho, 22) + g.getFontMetrics().stringWidth(texto);
    }

    public static void desenharSlot(Graphics2D g, Personagem personagem, int x, int y, int tamanho) {
        Graphics2D quadro = (Graphics2D) g.create();
        try {
            quadro.setStroke(new BasicStroke(1));
            quadro.setColor(FUNDO_SLOT);
            quadro.fillRoundRect(x, y, tamanho, tamanho, 4, 4);
            quadro.setColor(BORDA_SLOT);
            if (!TemasDaInterface.moldura(quadro, x, y, tamanho, tamanho, 4)) {
                quadro.drawRoundRect(x, y, tamanho - 1, tamanho - 1, 4, 4);
            }
            personagem.amuletoEquipado().ifPresent(amuleto ->
                    RepositorioDeIconesDeItens.desenhar(quadro, amuleto.id(), x + 1, y + 1, tamanho - 2));
        } finally {
            quadro.dispose();
        }
    }
}
