package br.folclore.exploracao;

public record DefinicaoMapa(String id, String imagem, int colunas, int linhas, int tamanhoTile) {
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
    }

    public int largura() {
        return colunas * tamanhoTile;
    }

    public int altura() {
        return linhas * tamanhoTile;
    }
}
