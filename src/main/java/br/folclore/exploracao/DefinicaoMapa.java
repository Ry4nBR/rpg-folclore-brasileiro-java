package br.folclore.exploracao;

public record DefinicaoMapa(String id, String imagem, int colunas, int linhas, int tamanhoTile,
                           int colunaInicial, int linhaInicial, Direcao direcaoInicial, int indiceArena) {
    public DefinicaoMapa(String id, String imagem, int colunas, int linhas, int tamanhoTile,
                         int colunaInicial, int linhaInicial, Direcao direcaoInicial) {
        this(id, imagem, colunas, linhas, tamanhoTile, colunaInicial, linhaInicial, direcaoInicial, -1);
    }

    public DefinicaoMapa {
        if (id == null || !id.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("ID de mapa inválido: " + id);
        }
        if (imagem == null || !imagem.startsWith("/mapas/") || !imagem.endsWith(".png")) {
            throw new IllegalArgumentException("Caminho de imagem inválido: " + imagem);
        }
        if (colunas != 20 || linhas != 15 || tamanhoTile != 48) {
            throw new IllegalArgumentException("O mapa " + id + " precisa ter grade 20 × 15 e tiles de 48 pixels.");
        }
        if (colunaInicial < 0 || colunaInicial >= colunas || linhaInicial < 0
                || linhaInicial >= linhas || direcaoInicial == null) {
            throw new IllegalArgumentException("Ponto inicial inválido no mapa " + id);
        }
        if (indiceArena < -1 || indiceArena > 2) {
            throw new IllegalArgumentException("Índice de arena inválido no mapa " + id);
        }
    }

    public int largura() {
        return colunas * tamanhoTile;
    }

    public int altura() {
        return linhas * tamanhoTile;
    }
}
