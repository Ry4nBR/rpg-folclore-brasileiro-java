package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import br.folclore.ui.telas.TelaExploracao;
import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

public final class MiniMapaEPrimeiroPlanoVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDeMapas();
        var mapa = catalogo.obter("arena_fogo");
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        sessao.visitarArena(0);
        var estado = new EstadoExploracao(mapa, "saci");
        var tela = new TelaExploracao(catalogo, sessao, estado);
        var cena = RenderizacaoDaExploracaoVerificacao.salvar(tela, "fogo-minimapa");
        conferir(cena.getWidth() == 1200, "A barra fica fora dos 960 pixels da area jogavel");
        conferir(cena.getRGB(1008, 139) == new Color(255, 74, 74).getRGB(), "Minimapa localiza Mae de Ouro");
        conferir(cena.getRGB(1152, 120) == new Color(255, 74, 74).getRGB(), "Minimapa localiza Batatao");
        conferir(cena.getRGB(1085, 62) == new Color(255, 74, 74).getRGB(), "Minimapa localiza Mula");
        conferir(cena.getRGB(1075, 148) == new Color(70, 230, 255).getRGB(), "Minimapa localiza jogador");
        int[] margem = cena.getRGB(972, 222, 216, 6, null, 0, 216);
        int fundoLateral = new Color(24, 31, 29).getRGB();
        conferir(java.util.Arrays.stream(margem).allMatch(pixel -> pixel == fundoLateral),
                "A legenda e a moldura cabem acima dos botões laterais");
        sessao.registrarVitoriaNoEncontro();
        cena = RenderizacaoDaExploracaoVerificacao.salvar(tela, "fogo-minimapa-vitoria");
        conferir(cena.getRGB(1008, 139) == Color.GRAY.getRGB(), "Inimigo vencido fica cinza");
        var camadas = PrimeiroPlanoDoMapa.carregar(mapa);
        conferir(camadas.size() == 3, "Tres arvores internas com primeiro plano");
        int[] centros = {125, 215, 188};
        for (int i = 0; i < camadas.size(); i++) {
            var arvore = camadas.get(i);
            verificarOrdem(catalogo, tela, estado, arvore, centros[i], arvore.profundidade() - 50, true, i);
            verificarOrdem(catalogo, tela, estado, arvore, centros[i], arvore.profundidade() + 6, false, i);
        }
    }

    private static void verificarOrdem(CatalogoDeMapas catalogo, TelaExploracao tela, EstadoExploracao estado,
                                       PrimeiroPlanoDoMapa.Elemento arvore, int x, int y, boolean atras, int indice)
            throws Exception {
        estado.atualizarPose(x, y, Direcao.SUL);
        var cena = RenderizacaoDaExploracaoVerificacao.salvar(tela,
                "fogo-arvore-" + indice + (atras ? "-atras" : "-frente"));
        var mapa = catalogo.obter("arena_fogo");
        var camera = new ProjecaoDoMapa(mapa, 960, 540, ConfiguracoesUi.ZOOM_MAPA);
        camera.acompanhar(x, y);
        var fundo = new BufferedImage(960, 540, BufferedImage.TYPE_INT_RGB);
        var comAvatar = new BufferedImage(960, 540, BufferedImage.TYPE_INT_RGB);
        var g = fundo.createGraphics();
        camera.desenhar(g, catalogo.carregarImagem("arena_fogo", true));
        g.dispose();
        var sprites = new RepositorioDeSpritesDeExploracao();
        var folha = sprites.obter("saci");
        double escala = sprites.escala() / camera.zoom();
        g = comAvatar.createGraphics();
        g.drawImage(fundo, 0, 0, null);
        camera.desenhar(g, folha.repouso(Direcao.SUL), x - folha.ancoraX() * escala,
                y - folha.ancoraY() * escala, escala);
        g.dispose();
        var contorno = camera.paraTela(arvore.contorno());
        var npcsNaFrente = catalogo.npcs(mapa.id()).stream().filter(npc -> npc.y() > y).map(npc -> {
            var pose = npc.pose();
            double escalaNpc = pose.escala() * sprites.escala() / camera.zoom();
            // Na folha, o arredondamento da grade pode acrescentar um pixel ao quadro inicial.
            return camera.paraTela(new Rectangle2D.Double(npc.x() - pose.ancoraX() * escalaNpc,
                    npc.y() - pose.ancoraY() * escalaNpc, (pose.imagem().getWidth() + 1) * escalaNpc,
                    (pose.imagem().getHeight() + 1) * escalaNpc));
        }).toList();
        int sobrepostos = 0;
        for (int py = 0; py < 540; py++) {
            for (int px = 0; px < 730; px++) {
                int pixelComAvatar = comAvatar.getRGB(px, py);
                if (contorno.contains(px - 1, py - 1, 3, 3) && pixelComAvatar != fundo.getRGB(px, py)) {
                    int amostraX = px, amostraY = py;
                    if (npcsNaFrente.stream().anyMatch(area -> area.contains(amostraX, amostraY))) {
                        continue;
                    }
                    sobrepostos++;
                    conferir(cena.getRGB(px, py) == (atras ? fundo.getRGB(px, py) : pixelComAvatar),
                            "Profundidade da arvore " + indice + (atras ? " por tras" : " pela frente"));
                }
            }
        }
        conferir(sobrepostos > 20, "Personagem cruza visualmente o tronco " + indice);
    }
}
