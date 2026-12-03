package br.folclore.exploracao;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public final class RecursosDeMapaVerificacao {
    private static final byte[] ASSINATURA_PNG = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private RecursosDeMapaVerificacao() {
    }

    public static void main(String[] args) throws IOException {
        var catalogo = new CatalogoDeMapas();
        for (String mapa : new String[]{"clareira_inicial", "arena_fogo", "arena_planta", "arena_agua"}) {
            var definicao = catalogo.obter(mapa);
            verificarPng(definicao.imagem());
            var restaurada = catalogo.carregarImagem(mapa);
            System.out.printf("%s: %d x %d%n", definicao.imagem(), restaurada.getWidth(), restaurada.getHeight());
            if (definicao.indiceArena() >= 0) {
                String destruida = "/mapas/" + mapa + "_destruida.png";
                verificarPng(destruida);
                conferir(destruida.equals(definicao.imagemDestruida()) && catalogo.carregarImagem(mapa, 0) != restaurada,
                        "Variante destruída de " + mapa);
                conferir(catalogo.carregarImagem(mapa, definicao.indiceArena() + 1) == restaurada,
                        "Variante restaurada de " + mapa);
            } else {
                conferir(catalogo.carregarImagem(mapa, 0) == restaurada, "Clareira tem uma única imagem");
            }
        }
    }

    private static void verificarPng(String caminho) throws IOException {
        try (InputStream fluxo = RecursosDeMapaVerificacao.class.getResourceAsStream(caminho)) {
            conferir(fluxo != null && Arrays.equals(fluxo.readNBytes(ASSINATURA_PNG.length), ASSINATURA_PNG),
                    "PNG ausente ou inválido: " + caminho);
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
