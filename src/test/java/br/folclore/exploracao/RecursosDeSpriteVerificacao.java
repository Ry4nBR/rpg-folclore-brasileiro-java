package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.CatalogoDePersonagens;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public final class RecursosDeSpriteVerificacao {
    private RecursosDeSpriteVerificacao() {}

    public static void main(String[] args) {
        var repositorio = new RepositorioDeSpritesDeExploracao();
        var ids = new ArrayList<>(CatalogoDePersonagens.ids());
        ids.add("cuca");
        var passosEspeciais = Map.of("saci", 2, "mae_de_ouro", 2, "capelobo", 2, "honorato", 2,
                "cuca", 2, "mula_sem_cabeca", 8, "negrinho_do_pastoreio", 8);
        for (String id : ids) {
            var folha = repositorio.obter(id);
            boolean negrinho = id.equals("negrinho_do_pastoreio");
            int quadroPx = negrinho ? 168 : 48;
            conferir(folha.aceitaDiagonais() == negrinho && folha.direcoes().size() == (negrinho ? 8 : 4),
                    "Direções disponíveis de " + id);
            if (negrinho) {
                conferir(folha.ancoraX() == 84 && folha.ancoraY() == 163 && folha.preservaResolucao()
                                && Math.abs(folha.escalaVisual() * quadroPx - 64) < .001,
                        "Ancora fixa e escala visual do Negrinho");
                conferir(folha.direcoes().size() * (folha.passos() + 1) == 72, "72 quadros do Negrinho");
            } else {
                conferir(folha.repouso(Direcao.NORDESTE) == folha.repouso(Direcao.NORTE),
                        "Trocar de avatar durante uma diagonal mantém uma pose válida de " + id);
            }
            conferir(folha.passos() == passosEspeciais.getOrDefault(id, 4), "Quantidade de quadros de " + id);
            for (Direcao direcao : folha.direcoes()) {
                verificarQuadro(folha.repouso(direcao), quadroPx, id, direcao);
                var ciclo = new AnimacaoDeCaminhada(folha);
                ciclo.atualizar(direcao, true, 0);
                for (int passo = 0; passo < folha.passos(); passo++) {
                    var quadro = folha.passo(direcao, passo);
                    verificarQuadro(quadro, quadroPx, id, direcao);
                    conferir(ciclo.quadro(direcao) == quadro, "Sequência de caminhada de " + id);
                    ciclo.atualizar(direcao, true, folha.duracaoPasso());
                }
                conferir(ciclo.quadro(direcao) == folha.passo(direcao, 0), "Loop de caminhada de " + id);
                ciclo.parar();
                conferir(ciclo.quadro(direcao) == folha.repouso(direcao), "Repouso de " + id);
            }
        }
        System.out.println("OK: folhas de movimento dos 12 personagens do elenco e da Cuca.");
    }

    private static void verificarQuadro(BufferedImage quadro, int quadroPx, String id, Direcao direcao) {
        conferir(quadro.getWidth() == quadroPx && quadro.getHeight() == quadroPx, "Dimensões de " + id);
        int[] pixels = quadro.getRGB(0, 0, quadroPx, quadroPx, null, 0, quadroPx);
        conferir(Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) > 127)
                        && Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) == 0),
                "Figura transparente de " + id + " para " + direcao);
        if (id.equals("negrinho_do_pastoreio")) {
            for (int y = 0; y < quadroPx; y++) {
                conferir((quadro.getRGB(0, y) >>> 24) < 128 && (quadro.getRGB(quadroPx - 1, y) >>> 24) < 128,
                        "Sem pixels de outras colunas no quadro do Negrinho para " + direcao);
            }
        }
    }
}
