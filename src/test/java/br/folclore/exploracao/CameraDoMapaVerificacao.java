package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

public final class CameraDoMapaVerificacao {
    public static void main(String[] args) {
        var catalogo = new CatalogoDeMapas();
        var mapa = catalogo.obter("clareira_inicial");
        var camera = new ProjecaoDoMapa(mapa, 960, 540, ConfiguracoesUi.ZOOM_MAPA);
        camera.acompanhar(468, 360);
        conferir(camera.paraTela(468, 360).distance(480, 270) < .001, "Camera centraliza o jogador");
        conferir(camera.area().equals(new java.awt.geom.Rectangle2D.Double(0, 0, 960, 540)),
                "Mapa ampliado ocupa toda a janela");
        var ponto = camera.paraTela(510, 310);
        conferir(camera.paraMapa(ponto.getX(), ponto.getY()).distance(510, 310) < .001,
                "Conversao entre tela e mundo com camera deslocada");
        camera.acompanhar(0, 0);
        conferir(camera.paraTela(0, 0).distance(0, 0) < .001, "Limites norte e oeste sem bordas vazias");
        camera.acompanhar(mapa.largura(), mapa.altura());
        conferir(camera.paraTela(mapa.largura(), mapa.altura()).distance(960, 540) < .001,
                "Limites sul e leste sem bordas vazias");
        camera.acompanhar(468, 300);
        var original = new ProjecaoDoMapa(mapa, 960, 540);
        var sprites = new RepositorioDeSpritesDeExploracao();
        int maiorLargura = 0;
        for (String id : List.of("saci", "lobisomem", "negrinho_do_pastoreio")) {
            var folha = sprites.obter(id);
            for (Direcao direcao : Direcao.values()) {
                for (int quadro = -1; quadro < folha.passos(); quadro++) {
                    var pose = quadro < 0 ? folha.repouso(direcao) : folha.passo(direcao, quadro);
                    var antes = limites(renderizar(original, pose, folha.ancoraX(), folha.ancoraY(), sprites.escala()));
                    var depois = limites(renderizar(camera, pose, folha.ancoraX(), folha.ancoraY(),
                            sprites.escala() / camera.zoom()));
                    conferir(Math.abs(antes.width - depois.width) <= 1
                                    && Math.abs(antes.height - depois.height) <= 1,
                            "Zoom preserva tamanho aparente de " + id + " em " + direcao);
                    maiorLargura = Math.max(maiorLargura, depois.width);
                }
            }
        }
        double larguraEstrada = camera.paraTela(487, 300).getX() - camera.paraTela(447, 300).getX();
        conferir(larguraEstrada >= 3 * maiorLargura, "Estrada central comporta tres avatares lado a lado");
        for (int x : new int[]{453, 466, 480}) {
            conferir(catalogo.colisao(mapa.id()).permite(MovimentoDoAvatar.areaDosPes(x, 300)),
                    "Tres faixas caminhaveis na estrada central");
        }
        for (String id : List.of("clareira_inicial", "arena_fogo", "arena_planta", "arena_agua")) {
            for (var npc : catalogo.npcs(id)) {
                var pose = npc.pose();
                double escala = pose.escala() * sprites.escala();
                var antes = limites(renderizar(original, pose.imagem(), pose.ancoraX(), pose.ancoraY(), escala));
                var depois = limites(renderizar(camera, pose.imagem(), pose.ancoraX(), pose.ancoraY(),
                        escala / camera.zoom()));
                conferir(Math.abs(antes.width - depois.width) <= 1 && Math.abs(antes.height - depois.height) <= 1,
                        "Camera preserva tamanho aparente do NPC " + npc.id());
            }
        }
    }

    private static BufferedImage renderizar(ProjecaoDoMapa camera, BufferedImage pose,
                                            int ancoraX, int ancoraY, double escala) {
        var imagem = new BufferedImage(960, 540, BufferedImage.TYPE_INT_ARGB);
        var g = imagem.createGraphics();
        try {
            camera.desenhar(g, pose, 468 - ancoraX * escala, 300 - ancoraY * escala, escala);
        } finally {
            g.dispose();
        }
        return imagem;
    }

    private static Rectangle limites(BufferedImage imagem) {
        int minX = imagem.getWidth(), minY = imagem.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < imagem.getHeight(); y++) {
            for (int x = 0; x < imagem.getWidth(); x++) {
                if ((imagem.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        return new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }
}
