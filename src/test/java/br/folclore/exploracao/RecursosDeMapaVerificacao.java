package br.folclore.exploracao;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;

public final class RecursosDeMapaVerificacao {
    private static final byte[] ASSINATURA_PNG = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private RecursosDeMapaVerificacao() {
    }

    public static void main(String[] args) throws IOException {
        for (String mapa : new String[]{"clareira_inicial", "arena_fogo", "arena_planta", "arena_agua"}) {
            String caminho = "/mapas/" + mapa + ".png";
            try (InputStream fluxo = RecursosDeMapaVerificacao.class.getResourceAsStream(caminho)) {
                BufferedImage imagem = verificar(fluxo, caminho);
                System.out.printf("%s: %d x %d; projeção lógica: 20 x 15 tiles de 48 px.%n",
                        caminho, imagem.getWidth(), imagem.getHeight());
            }
        }
    }

    static BufferedImage verificar(InputStream fluxo, String caminho) throws IOException {
        if (fluxo == null) {
            throw new AssertionError("Mapa ausente: " + caminho);
        }
        BufferedInputStream entrada = new BufferedInputStream(fluxo);
        entrada.mark(ASSINATURA_PNG.length);
        if (!Arrays.equals(entrada.readNBytes(ASSINATURA_PNG.length), ASSINATURA_PNG)) {
            throw new AssertionError("Mapa não é um PNG: " + caminho);
        }
        entrada.reset();
        BufferedImage imagem;
        try {
            imagem = ImageIO.read(entrada);
        } catch (IOException e) {
            throw new IOException("Falha ao decodificar o mapa: " + caminho, e);
        }
        if (imagem == null || 3L * imagem.getWidth() != 4L * imagem.getHeight()) {
            throw new AssertionError("Mapa inválido ou fora da proporção 4:3: " + caminho);
        }
        return imagem;
    }
}
