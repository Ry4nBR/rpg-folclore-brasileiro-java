package br.folclore.ui.componentes;

import java.awt.image.BufferedImage;
import java.util.Map;

public final class RepositorioDeFundosDeBatalha {
    private static final String FUNDO_GENERICO = "/fundos/batalha_generico.png";
    private static final Map<Integer, String> FUNDOS_POR_GINASIO = Map.of(
            2, "/fundos/arena_agua.png",
            0, "/fundos/arena_fogo.png",
            1, "/fundos/arena_planta.png");

    private RepositorioDeFundosDeBatalha() {
    }

    public static BufferedImage obter(int indiceGinasio) {
        String caminho = FUNDOS_POR_GINASIO.get(indiceGinasio);
        if (caminho != null) {
            BufferedImage fundo = CarregadorDeImagens.carregar(caminho);
            if (fundo.getWidth() > fundo.getHeight()) {
                return fundo;
            }
        }
        return CarregadorDeImagens.carregar(FUNDO_GENERICO);
    }
}
