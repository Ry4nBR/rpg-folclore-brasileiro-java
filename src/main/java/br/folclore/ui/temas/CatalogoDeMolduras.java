package br.folclore.ui.temas;

import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CatalogoDeMolduras {
    public record Tema(String id, String nome) {}

    public static final Tema ORIGINAL = new Tema("original", "Original");
    private static final List<Tema> TEMAS = List.of(
            ORIGINAL,
            new Tema("folhagem", "Folhagem"), new Tema("flores_brancas", "Flores brancas"),
            new Tema("flores_vermelhas", "Flores vermelhas"), new Tema("violetas", "Violetas"),
            new Tema("vitoria_regia", "Vitória-régia"), new Tema("chamas", "Chamas"),
            new Tema("lua_e_estrelas", "Lua e estrelas"), new Tema("penas_coloridas", "Penas coloridas"),
            new Tema("flores_douradas", "Flores douradas"), new Tema("pitangas", "Pitanga"),
            new Tema("frutos_roxos", "Frutos roxos"), new Tema("guarana", "Guaraná"),
            new Tema("citrus", "Cítrus"), new Tema("pimentas", "Pimentas"),
            new Tema("onca", "Onça"), new Tema("serpente", "Serpente"),
            new Tema("lagoa_florida", "Lagoa florida"), new Tema("cachoeiras", "Cachoeiras"),
            new Tema("cogumelos_dourados", "Cogumelos dourados"), new Tema("cristais", "Cristais"),
            new Tema("resina", "Resina"), new Tema("cogumelos_vermelhos", "Cogumelos vermelhos"),
            new Tema("penas_vermelhas", "Penas vermelhas"), new Tema("cabacas", "Cabaças"),
            new Tema("ossos", "Ossos"), new Tema("presas", "Presas"),
            new Tema("conchas", "Conchas"), new Tema("penas_azuis", "Penas azuis"),
            new Tema("lacos", "Laços"), new Tema("ondas", "Ondas"),
            new Tema("ventos_dourados", "Ventos dourados"), new Tema("folhas_douradas", "Folhas douradas"));
    // As folgas entre os desenhos variam na folha original de 1774 × 887.
    private static final int[] X = {0, 237, 453, 669, 889, 1110, 1328, 1544, 1774};
    private static final int[] Y = {0, 233, 446, 660, 887};
    private static final Map<Tema, Moldura9Slice> MOLDURAS = carregar();

    private CatalogoDeMolduras() {}

    public static List<Tema> temas() {
        return TEMAS.stream().filter(tema -> tema.equals(ORIGINAL) || MOLDURAS.containsKey(tema)).toList();
    }

    public static boolean desenhar(Graphics2D g, Tema tema, int x, int y, int largura, int altura, int canto) {
        var moldura = MOLDURAS.get(tema);
        if (moldura == null) {
            return false;
        }
        moldura.desenhar(g, x, y, largura, altura, canto);
        return true;
    }

    private static Map<Tema, Moldura9Slice> carregar() {
        var folha = CarregadorDeImagens.carregarDisponivel("/molduras/sprite_molduras.png");
        if (folha == null || folha.getWidth() != X[X.length - 1] || folha.getHeight() != Y[Y.length - 1]) {
            return Map.of();
        }
        Map<Tema, Moldura9Slice> molduras = new LinkedHashMap<>();
        for (int linha = 0; linha < Y.length - 1; linha++) {
            for (int coluna = 0; coluna < X.length - 1; coluna++) {
                var celula = folha.getSubimage(X[coluna], Y[linha], X[coluna + 1] - X[coluna], Y[linha + 1] - Y[linha]);
                var imagem = recortarTransparencia(celula);
                if (imagem != null) {
                    molduras.put(TEMAS.get(1 + linha * (X.length - 1) + coluna), new Moldura9Slice(imagem));
                }
            }
        }
        return Map.copyOf(molduras);
    }

    private static BufferedImage recortarTransparencia(BufferedImage celula) {
        int esquerda = celula.getWidth(), topo = celula.getHeight(), direita = -1, base = -1;
        for (int y = 0; y < celula.getHeight(); y++) {
            for (int x = 0; x < celula.getWidth(); x++) {
                if ((celula.getRGB(x, y) >>> 24) >= 16) {
                    esquerda = Math.min(esquerda, x);
                    direita = Math.max(direita, x);
                    topo = Math.min(topo, y);
                    base = Math.max(base, y);
                }
            }
        }
        if (direita - esquerda < 7 || base - topo < 7) {
            return null;
        }
        return celula.getSubimage(esquerda, topo, direita - esquerda + 1, base - topo + 1);
    }
}
