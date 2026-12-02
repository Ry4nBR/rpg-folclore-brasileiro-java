package br.folclore.exploracao;

import java.awt.image.BufferedImage;

public final class AnimacaoDeCaminhada {
    private final RepositorioDeSpritesDeExploracao.Folha folha;
    private Direcao direcaoEmMovimento;
    private int passo;
    private double segundosNoPasso;

    public AnimacaoDeCaminhada(RepositorioDeSpritesDeExploracao.Folha folha) {
        this.folha = folha;
    }

    public void atualizar(Direcao direcao, boolean moveu, double segundos) {
        if (!moveu) {
            parar();
            return;
        }
        if (direcao != direcaoEmMovimento) {
            parar();
            direcaoEmMovimento = direcao;
            return;
        }
        segundosNoPasso += segundos;
        double duracao = folha.duracaoPasso();
        int avancos = (int) (segundosNoPasso / duracao);
        passo = (passo + avancos) % folha.passos();
        segundosNoPasso -= avancos * duracao;
    }

    public void parar() {
        direcaoEmMovimento = null;
        passo = 0;
        segundosNoPasso = 0;
    }

    public BufferedImage quadro(Direcao direcao) {
        return direcao == direcaoEmMovimento ? folha.passo(direcao, passo) : folha.repouso(direcao);
    }
}
