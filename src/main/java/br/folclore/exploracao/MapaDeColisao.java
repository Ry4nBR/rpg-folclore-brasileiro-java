package br.folclore.exploracao;

import java.awt.geom.Rectangle2D;
import java.awt.Rectangle;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.function.Consumer;

public final class MapaDeColisao {
    private final boolean[][] bloqueios;
    private final DefinicaoMapa mapa;
    private final BitSet[] pixelsSolidos;
    private final boolean temMascara;

    MapaDeColisao(DefinicaoMapa mapa, List<String> linhas) {
        this(mapa, linhas, List.of());
    }

    MapaDeColisao(DefinicaoMapa mapa, List<String> linhas, List<String> refinamentos) {
        this(mapa, linhas, refinamentos, List.of());
    }

    MapaDeColisao(DefinicaoMapa mapa, List<String> linhas, List<String> refinamentos,
                  List<String> caminhos) {
        this.mapa = mapa;
        temMascara = !linhas.isEmpty();
        bloqueios = new boolean[mapa.linhas()][mapa.colunas()];
        pixelsSolidos = new BitSet[mapa.altura()];
        for (int y = 0; y < mapa.altura(); y++) {
            pixelsSolidos[y] = new BitSet(mapa.largura());
        }
        lerTiles(linhas);
        abrirCaminhos(caminhos);
        aplicarRefinamentos(refinamentos);
    }

    // Poligonos em coordenadas do mundo permitem acompanhar curvas e pontes da arte.
    private void abrirCaminhos(List<String> caminhos) {
        if (!caminhos.isEmpty() && !temMascara) {
            throw new IllegalArgumentException("Caminhos exigem uma mascara em " + mapa.id());
        }
        for (String regra : caminhos) {
            String[] campos = regra.split(",", -1);
            if (campos.length < 6 || campos.length % 2 != 0) {
                throw new IllegalArgumentException("Poligono de caminho invalido em " + mapa.id());
            }
            Polygon caminho = new Polygon();
            for (int i = 0; i < campos.length; i += 2) {
                int x = Integer.parseInt(campos[i].trim());
                int y = Integer.parseInt(campos[i + 1].trim());
                if (x < 0 || y < 0 || x > mapa.largura() || y > mapa.altura()) {
                    throw new IllegalArgumentException("Caminho fora do mapa " + mapa.id());
                }
                caminho.addPoint(x, y);
            }
            Rectangle limites = caminho.getBounds();
            if (limites.isEmpty()) {
                throw new IllegalArgumentException("Caminho sem area em " + mapa.id());
            }
            for (int y = limites.y; y < limites.y + limites.height; y++) {
                for (int x = limites.x; x < limites.x + limites.width; x++) {
                    if (caminho.contains(x + 0.5, y + 0.5)) {
                        pixelsSolidos[y].clear(x);
                    }
                }
            }
        }
    }

    boolean temMascara() {
        return temMascara;
    }

    private void lerTiles(List<String> linhas) {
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
                if (bloqueios[y][x]) {
                    int tile = mapa.tamanhoTile();
                    preencher(new Rectangle(x * tile, y * tile, tile, tile), true);
                }
            }
        }
    }

    private void aplicarRefinamentos(List<String> refinamentos) {
        List<Rectangle> anteriores = new ArrayList<>();
        int tile = mapa.tamanhoTile();
        for (String regra : refinamentos) {
            try {
                String[] campos = regra.split(",", -1);
                if (campos.length != 7 || !campos[6].matches("[.#]")) {
                    throw new IllegalArgumentException("Formato inválido");
                }
                int coluna = Integer.parseInt(campos[0]);
                int linha = Integer.parseInt(campos[1]);
                int x = Integer.parseInt(campos[2]);
                int y = Integer.parseInt(campos[3]);
                int largura = Integer.parseInt(campos[4]);
                int altura = Integer.parseInt(campos[5]);
                if (coluna < 0 || coluna >= mapa.colunas() || linha < 0 || linha >= mapa.linhas()
                        || x < 0 || y < 0 || largura <= 0 || altura <= 0
                        || (long) x + largura > tile || (long) y + altura > tile) {
                    throw new IllegalArgumentException("Retângulo fora do tile");
                }
                var area = new Rectangle(coluna * tile + x, linha * tile + y, largura, altura);
                if (anteriores.stream().anyMatch(area::intersects)) {
                    throw new IllegalArgumentException("Retângulos sobrepostos");
                }
                anteriores.add(area);
                preencher(area, campos[6].equals("#"));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Refinamento inválido em " + mapa.id() + ": " + regra, e);
            }
        }
    }

    private void preencher(Rectangle area, boolean solido) {
        for (int y = area.y; y < area.y + area.height; y++) {
            pixelsSolidos[y].set(area.x, area.x + area.width, solido);
        }
    }

    void posicionarNpcs(List<NpcDeMapa> npcs) {
        for (NpcDeMapa npc : npcs) {
            Rectangle pes = npc.areaDosPes();
            if (!permite(pes)) {
                throw new IllegalArgumentException("Posição bloqueada para o NPC " + npc.id());
            }
            if (mapa.regioes().stream().anyMatch(regiao -> pes.intersects(regiao.area()))) {
                throw new IllegalArgumentException("Pés do NPC sobre uma região de interação: " + npc.id());
            }
            preencher(pes, true);
        }
        if (!npcs.isEmpty()) {
            double x = (mapa.colunaInicial() + 0.5) * mapa.tamanhoTile();
            double y = (mapa.linhaInicial() + 0.5) * mapa.tamanhoTile();
            if (!permite(MovimentoDoAvatar.areaDosPes(x, y))) {
                throw new IllegalArgumentException("Surgimento bloqueado em " + mapa.id());
            }
        }
    }

    void bloquearPortais() {
        for (var regiao : mapa.regioes()) {
            if (regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL) {
                if (regiao.area().getMaxX() > mapa.largura() || regiao.area().getMaxY() > mapa.altura()) {
                    throw new IllegalArgumentException("Portal fora do mapa: " + regiao.id());
                }
                preencher(regiao.area(), true);
            }
        }
    }

    public boolean bloqueado(int coluna, int linha) {
        return bloqueios[linha][coluna];
    }

    public void paraCadaTrechoSolido(Consumer<Rectangle> desenhar) {
        for (int y = 0; y < pixelsSolidos.length; y++) {
            BitSet linha = pixelsSolidos[y];
            for (int x = linha.nextSetBit(0); x >= 0;) {
                int fim = linha.nextClearBit(x);
                desenhar.accept(new Rectangle(x, y, fim - x, 1));
                x = linha.nextSetBit(fim);
            }
        }
    }

    public boolean permite(Rectangle2D pes) {
        if (pes.getMinX() < 0 || pes.getMinY() < 0
                || pes.getMaxX() > mapa.largura() || pes.getMaxY() > mapa.altura()) {
            return false;
        }
        for (int y = (int) pes.getMinY(); y < pes.getMaxY(); y++) {
            int solido = pixelsSolidos[y].nextSetBit((int) pes.getMinX());
            if (solido >= 0 && solido < pes.getMaxX()) {
                return false;
            }
        }
        return true;
    }
}
