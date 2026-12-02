package br.folclore.exploracao;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import javax.imageio.ImageIO;

public final class RecursosDeSpriteVerificacao {
    private static final int CELULA = 48;
    private static final int DIRECOES = 4;

    private RecursosDeSpriteVerificacao() {
    }

    public static void main(String[] args) throws IOException {
        Map<String, Integer> folhas = Map.of(
                "saci", 3, "lobisomem", 5, "negrinho_do_pastoreiro", 5, "mula_sem_cabeca", 9);
        for (var folha : folhas.entrySet()) {
            String caminho = "/sprites_movimentacao/" + folha.getKey() + "_movimentacao.png";
            try (InputStream fluxo = RecursosDeSpriteVerificacao.class.getResourceAsStream(caminho)) {
                verificar(fluxo, caminho, folha.getValue());
            }
        }
    }

    static void verificar(InputStream fluxo, String caminho, int colunas) throws IOException {
        if (fluxo == null) {
            throw new AssertionError("Folha ausente: " + caminho);
        }
        BufferedImage imagem = ImageIO.read(fluxo);
        if (imagem == null || imagem.getWidth() != colunas * CELULA
                || imagem.getHeight() != DIRECOES * CELULA || !imagem.getColorModel().hasAlpha()) {
            throw new AssertionError("Dimensões ou transparência inválidas: " + caminho);
        }
        for (int linha = 0; linha < DIRECOES; linha++) {
            for (int coluna = 0; coluna < colunas; coluna++) {
                verificarCelula(imagem.getSubimage(coluna * CELULA, linha * CELULA, CELULA, CELULA),
                        caminho + " (linha " + (linha + 1) + ", coluna " + (coluna + 1) + ")");
            }
        }
        System.out.printf("%s: %d quadros válidos.%n", caminho, colunas * DIRECOES);
    }

    private static void verificarCelula(BufferedImage celula, String local) {
        boolean possuiFigura = false;
        for (int y = 0; y < CELULA; y++) {
            for (int x = 0; x < CELULA; x++) {
                if ((celula.getRGB(x, y) >>> 24) == 0) {
                    continue;
                }
                possuiFigura = true;
                if (x == 0 || y == 0 || x == CELULA - 1 || y == CELULA - 1) {
                    throw new AssertionError("Figura encosta na borda: " + local);
                }
            }
        }
        if (!possuiFigura) {
            throw new AssertionError("Quadro vazio: " + local);
        }
    }
}
