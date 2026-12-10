package br.folclore.ui.temas;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;

public final class MoldurasVerificacao {
    public static void main(String[] args) {
        var temas = CatalogoDeMolduras.temas();
        conferir(temas.size() == 33 && temas.get(0).equals(CatalogoDeMolduras.ORIGINAL),
                "32 molduras e a aparência original");
        var desenhos = new HashSet<Integer>();
        for (var tema : temas.subList(1, temas.size())) {
            var pequena = desenhar(tema, 120, 55);
            var grande = desenhar(tema, 470, 245);
            int[] canto = pequena.getRGB(0, 0, 15, 15, null, 0, 15);
            conferir(Arrays.equals(canto, grande.getRGB(0, 0, 15, 15, null, 0, 15))
                    && Arrays.stream(canto).anyMatch(pixel -> (pixel >>> 24) > 127), "Canto preservado de " + tema.nome());
            conferir((grande.getRGB(235, 122) >>> 24) == 0, "Centro livre de " + tema.nome());
            conferir(desenhos.add(Arrays.hashCode(pequena.getRGB(0, 0, 120, 55, null, 0, 120))),
                    "Recorte próprio para " + tema.nome());
            desenhar(tema, 7, 5);
        }
    }

    private static BufferedImage desenhar(CatalogoDeMolduras.Tema tema, int largura, int altura) {
        var imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        var g = imagem.createGraphics();
        try {
            conferir(CatalogoDeMolduras.desenhar(g, tema, 0, 0, largura, altura, 15), "Moldura disponível");
        } finally {
            g.dispose();
        }
        return imagem;
    }

    static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
