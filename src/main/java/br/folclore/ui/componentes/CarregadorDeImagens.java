package br.folclore.ui.componentes;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class CarregadorDeImagens {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final BufferedImage SUBSTITUTA = criarSubstituta();

    private CarregadorDeImagens() {
    }

    public static synchronized BufferedImage carregar(String caminho) {
        BufferedImage imagem = carregarDisponivel(caminho);
        if (imagem != null) {
            return imagem;
        }
        if (!CACHE.containsKey(caminho)) {
            System.err.println("Imagem nao encontrada: " + caminho);
            CACHE.put(caminho, SUBSTITUTA);
        }
        return SUBSTITUTA;
    }

    public static synchronized BufferedImage carregarDisponivel(String caminho) {
        BufferedImage imagemCacheada = CACHE.get(caminho);
        if (imagemCacheada != null) {
            return imagemCacheada == SUBSTITUTA ? null : imagemCacheada;
        }

        try (InputStream recurso = CarregadorDeImagens.class.getResourceAsStream(caminho)) {
            if (recurso != null) {
                BufferedImage imagem = ImageIO.read(recurso);
                if (imagem != null) {
                    CACHE.put(caminho, imagem);
                    return imagem;
                }
            }
        } catch (IOException e) {
            System.err.println("Falha ao carregar imagem: " + caminho);
        }

        return null;
    }

    private static BufferedImage criarSubstituta() {
        BufferedImage substituta = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = substituta.createGraphics();
        try {
            g.setColor(java.awt.Color.MAGENTA);
            g.fillRect(0, 0, 32, 32);
        } finally {
            g.dispose();
        }
        return substituta;
    }
}
