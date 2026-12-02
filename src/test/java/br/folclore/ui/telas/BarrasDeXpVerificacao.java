package br.folclore.ui.telas;

import br.folclore.batalha.Batalha;
import br.folclore.modelo.Curupira;
import br.folclore.modelo.Lobisomem;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.ui.GerenciadorDeTelas;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public final class BarrasDeXpVerificacao {
    public static void main(String[] args) {
        var saci = new Saci();
        var lobo = new Lobisomem();
        lobo.ganharExperiencia(1050);
        var equipe = new Equipe(saci);
        equipe.recrutar(lobo);
        var batalha = Batalha.comTitular(equipe, new Curupira());
        var tela = new TelaBatalha(new GerenciadorDeTelas(), batalha, resultado -> {});
        int antes = amostrarBarra(tela);
        tela.aoPressionarTecla(KeyEvent.VK_ENTER);
        tela.aoPressionarTecla(KeyEvent.VK_ENTER);
        tela.aoPressionarTecla(KeyEvent.VK_T);
        tela.aoPressionarTecla(KeyEvent.VK_1);
        int depois = amostrarBarra(tela);
        if (batalha.getJogador() != lobo || antes == depois || depois != 0xff346a90) {
            throw new AssertionError("Barra de nível máximo não acompanha aliado em campo");
        }
    }

    private static int amostrarBarra(Tela tela) {
        var imagem = new BufferedImage(960, 540, BufferedImage.TYPE_INT_RGB);
        var g = imagem.createGraphics();
        try {
            tela.desenhar(g);
        } finally {
            g.dispose();
        }
        return imagem.getRGB(895, 386);
    }
}
