package br.folclore.ui.temas;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

final class Moldura9Slice {
    private final BufferedImage[][] fatias = new BufferedImage[3][3];
    private final int cantoX;
    private final int cantoY;

    Moldura9Slice(BufferedImage imagem) {
        cantoX = imagem.getWidth() * 3 / 8;
        cantoY = imagem.getHeight() * 3 / 8;
        int[] x = {0, cantoX, imagem.getWidth() - cantoX, imagem.getWidth()};
        int[] y = {0, cantoY, imagem.getHeight() - cantoY, imagem.getHeight()};
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 3; coluna++) {
                fatias[linha][coluna] = imagem.getSubimage(x[coluna], y[linha],
                        x[coluna + 1] - x[coluna], y[linha + 1] - y[linha]);
            }
        }
    }

    void desenhar(Graphics2D g, int x, int y, int largura, int altura, int canto) {
        if (largura < 3 || altura < 3 || canto <= 0) {
            return;
        }
        double escala = Math.min((double) canto / Math.max(cantoX, cantoY),
                Math.min((largura - 1) / (2.0 * cantoX), (altura - 1) / (2.0 * cantoY)));
        int dx = Math.max(1, (int) Math.floor(cantoX * escala));
        int dy = Math.max(1, (int) Math.floor(cantoY * escala));
        int[] limitesX = {x, x + dx, x + largura - dx, x + largura};
        int[] limitesY = {y, y + dy, y + altura - dy, y + altura};
        var quadro = (Graphics2D) g.create();
        try {
            quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            for (int linha = 0; linha < 3; linha++) {
                for (int coluna = 0; coluna < 3; coluna++) {
                    var fatia = fatias[linha][coluna];
                    int esquerda = limitesX[coluna], topo = limitesY[linha];
                    int w = limitesX[coluna + 1] - esquerda, h = limitesY[linha + 1] - topo;
                    if (linha == 1 && coluna == 1) {
                        continue;
                    }
                    if (linha == 1) {
                        desenharBorda(quadro, fatia, esquerda, topo, w, h, escala, false);
                    } else if (coluna == 1) {
                        desenharBorda(quadro, fatia, esquerda, topo, w, h, escala, true);
                    } else {
                        quadro.drawImage(fatia, esquerda, topo, w, h, null);
                    }
                }
            }
        } finally {
            quadro.dispose();
        }
    }

    private static void desenharBorda(Graphics2D g, BufferedImage fatia, int x, int y,
                                       int w, int h, double escala, boolean horizontal) {
        int comprimento = horizontal ? w : h;
        int origem = horizontal ? fatia.getWidth() : fatia.getHeight();
        int miolo = Math.max(1, (int) Math.round(origem * escala));
        if (miolo >= comprimento) {
            g.drawImage(fatia, x, y, w, h, null);
            return;
        }
        // Estende as junções da borda e conserva a proporção dos enfeites no centro.
        int inicio = (comprimento - miolo) / 2;
        int fim = inicio + miolo;
        if (horizontal) {
            g.drawImage(fatia, x, y, x + inicio, y + h, 0, 0, 1, fatia.getHeight(), null);
            g.drawImage(fatia, x + inicio, y, miolo, h, null);
            g.drawImage(fatia, x + fim, y, x + w, y + h,
                    origem - 1, 0, origem, fatia.getHeight(), null);
        } else {
            g.drawImage(fatia, x, y, x + w, y + inicio, 0, 0, fatia.getWidth(), 1, null);
            g.drawImage(fatia, x, y + inicio, w, miolo, null);
            g.drawImage(fatia, x, y + fim, x + w, y + h,
                    0, origem - 1, fatia.getWidth(), origem, null);
        }
    }
}
