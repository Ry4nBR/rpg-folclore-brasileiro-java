package br.folclore.exploracao;

import java.util.List;

public final class MapaDeColisao {
    private final boolean[][] bloqueios;

    MapaDeColisao(DefinicaoMapa mapa, List<String> linhas) {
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
}
