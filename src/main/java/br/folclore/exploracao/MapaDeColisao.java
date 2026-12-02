package br.folclore.exploracao;

import java.awt.geom.Rectangle2D;
import java.util.List;

public final class MapaDeColisao {
    private final boolean[][] bloqueios;
    private final DefinicaoMapa mapa;

    MapaDeColisao(DefinicaoMapa mapa, List<String> linhas) {
        this.mapa = mapa;
        bloqueios = new boolean[mapa.linhas()][mapa.colunas()];
        if (linhas.isEmpty()) {
            return;
        }
        if (linhas.size() != mapa.linhas()) {
            throw new IllegalArgumentException("Número de linhas inválido na máscara de " + mapa.id());
        }
        for (int y = 0; y < mapa.linhas(); y++) {
            String linha = linhas.get(y);
            if (linha.length() != mapa.colunas()) {
                throw new IllegalArgumentException("Largura inválida na linha " + y + " da máscara de " + mapa.id());
            }
            for (int x = 0; x < mapa.colunas(); x++) {
                bloqueios[y][x] = switch (linha.charAt(x)) {
                    case '.' -> false;
                    case '#' -> true;
                    default -> throw new IllegalArgumentException("Símbolo inválido na máscara de "
                            + mapa.id() + " na célula (" + x + ", " + y + ")");
                };
            }
        }
    }

    public boolean bloqueado(int coluna, int linha) {
        return bloqueios[linha][coluna];
    }

    public boolean permite(Rectangle2D pes) {
        if (pes.getMinX() < 0 || pes.getMinY() < 0
                || pes.getMaxX() > mapa.largura() || pes.getMaxY() > mapa.altura()) {
            return false;
        }
        int tile = mapa.tamanhoTile();
        int ultimaLinha = (int) Math.ceil(pes.getMaxY() / tile) - 1;
        int ultimaColuna = (int) Math.ceil(pes.getMaxX() / tile) - 1;
        for (int linha = (int) (pes.getMinY() / tile); linha <= ultimaLinha; linha++) {
            for (int coluna = (int) (pes.getMinX() / tile); coluna <= ultimaColuna; coluna++) {
                if (bloqueado(coluna, linha)) {
                    return false;
                }
            }
        }
        return true;
    }
}
