package br.folclore.ui.componentes;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class RepositorioDeSprites {
    private static final String DIRETORIO_SPRITES = "/sprites/";
    private static final Map<String, BufferedImage> SPRITES = new HashMap<>();

    static {
        CatalogoDePersonagens.ids().forEach(RepositorioDeSprites::obter);
    }

    private RepositorioDeSprites() {}

    public static synchronized BufferedImage obter(String id) {
        return SPRITES.computeIfAbsent(id, RepositorioDeSprites::carregar);
    }

    private static BufferedImage carregar(String id) {
        String arquivo = "iara".equals(id) ? "iara.png" : id + "_sprite.png";
        BufferedImage original = CarregadorDeImagens.carregar(DIRETORIO_SPRITES + arquivo);
        int lado = PosicoesDeBatalha.TAMANHO_SPRITE;
        double escala = (double) lado / Math.max(original.getWidth(), original.getHeight());
        int largura = (int) Math.round(original.getWidth() * escala);
        int altura = (int) Math.round(original.getHeight() * escala);
        BufferedImage sprite = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sprite.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(original, (lado - largura) / 2, lado - altura, largura, altura, null);
        } finally {
            g.dispose();
        }
        return sprite;
    }

    public static void desenhar(Graphics2D g, Personagem personagem, int x, int y, boolean espelhado) {
        BufferedImage sprite = obter(CatalogoDePersonagens.idDe(personagem));
        int tamanho = PosicoesDeBatalha.TAMANHO_SPRITE;
        int origemInicialX = espelhado ? sprite.getWidth() : 0;
        int origemFinalX = espelhado ? 0 : sprite.getWidth();

        g.drawImage(sprite, x, y, x + tamanho, y + tamanho,
                origemInicialX, 0, origemFinalX, sprite.getHeight(), null);
    }
}
