package br.folclore.exploracao;

import br.folclore.progressao.ProgressoDeArenas;
import java.util.List;
import java.util.Optional;

public record DefinicaoMapa(String id, String imagem, String imagemDestruida, int colunas, int linhas, int tamanhoTile,
                           int colunaInicial, int linhaInicial, Direcao direcaoInicial, int indiceArena,
                           List<RegiaoDeInteracao> regioes, Pose recuperacao) {
    public DefinicaoMapa(String id, String imagem, int colunas, int linhas, int tamanhoTile,
                         int colunaInicial, int linhaInicial, Direcao direcaoInicial) {
        this(id, imagem, null, colunas, linhas, tamanhoTile, colunaInicial, linhaInicial, direcaoInicial, -1, List.of(),
                null);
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
        if (imagemDestruida != null && (indiceArena < 0 || !imagemDestruida.startsWith("/mapas/")
                || !imagemDestruida.endsWith("_destruida.png") || imagemDestruida.equals(imagem))) {
            throw new IllegalArgumentException("Caminho da imagem destruída inválido: " + imagemDestruida);
        }
        regioes = List.copyOf(regioes);
    }

    public boolean usaImagemDestruida(ProgressoDeArenas progresso) {
        return imagemDestruida != null && !progresso.concluida(indiceArena, progresso.selecionada(indiceArena));
    }

    public Optional<RegiaoDeInteracao> regiaoEm(double x, double y) {
        return regioes.stream().filter(regiao -> regiao.contem(x, y)).findFirst();
    }

    public int largura() {
        return colunas * tamanhoTile;
    }

    public int altura() {
        return linhas * tamanhoTile;
    }

    public record Pose(int x, int y, Direcao direcao) {}
}
