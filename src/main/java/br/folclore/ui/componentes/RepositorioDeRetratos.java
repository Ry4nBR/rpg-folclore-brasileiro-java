package br.folclore.ui.componentes;

import br.folclore.modelo.Personagem;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class RepositorioDeRetratos {
    private static final String DIRETORIO_RETRATOS = "/retratos/";

    static {
        obter("batatao");
        obter("boto_cor_de_rosa");
        obter("caipora");
        obter("capelobo");
        obter("cuca");
        obter("curupira");
        obter("honorato");
        obter("iara");
        obter("saci");
        obter("lobisomem");
        obter("mae_de_ouro");
        obter("mula_sem_cabeca");
        obter("negrinho_do_pastoreio");
    }

    private RepositorioDeRetratos() {
    }

    public static BufferedImage obter(String id) {
        return CarregadorDeImagens.carregar(DIRETORIO_RETRATOS + id + "_portrait.png");
    }

    public static void desenhar(Graphics2D g, Personagem personagem, int x, int y, int tamanho) {
        var imagem = CarregadorDeImagens.carregarDisponivel(
                DIRETORIO_RETRATOS + NormalizadorDeNomes.paraId(personagem.getNome()) + "_portrait.png");
        if (imagem != null) {
            g.drawImage(imagem, x, y, tamanho, tamanho, null);
        }
    }
}
