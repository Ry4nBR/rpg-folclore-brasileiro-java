package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.componentes.BalaoDeInteracao;
import br.folclore.ui.telas.TelaExploracao;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

public final class ProximidadeEColisaoVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDeMapas();
        int alvos = 0;
        for (String id : List.of("clareira_inicial", "arena_fogo", "arena_planta", "arena_agua")) {
            var mapa = catalogo.obter(id);
            for (var regiao : mapa.regioes()) {
                var ponto = PortaisVerificacao.pontoDeAproximacao(catalogo, id, regiao);
                conferir(InteracaoPorProximidade.encontrar(mapa, catalogo.npcs(id), ponto.x, ponto.y)
                        .filter(regiao::equals).isPresent(), "E disponivel no piso de aproximacao");
                var corpo = catalogo.npcs(id).stream().filter(npc -> npc.regiao().equals(regiao))
                        .map(NpcDeMapa::areaDosPes).findFirst().orElse(regiao.area());
                conferir(!catalogo.colisao(id).permite(MovimentoDoAvatar.areaDosPes(
                        corpo.getCenterX(), corpo.getCenterY())), "Alvo solido: " + regiao.id());
                verificarBarreira(catalogo, mapa, corpo);
                alvos++;
            }
        }
        conferir(alvos == 16, "Seis portais e dez NPCs com aproximacao e colisao");
        var alpha = new RegiaoDeInteracao("alpha", RegiaoDeInteracao.Tipo.PORTAL, 100, 100, 20, 20);
        var beta = new RegiaoDeInteracao("beta", RegiaoDeInteracao.Tipo.PORTAL, 140, 100, 20, 20);
        var teste = new DefinicaoMapa("teste", "/mapas/clareira_inicial.png", null, 20, 15, 48, 9, 10,
                Direcao.NORTE, -1, List.of(beta, alpha), null);
        conferir(InteracaoPorProximidade.encontrar(teste, List.of(), 130, 110).orElseThrow().equals(alpha),
                "Empate escolhe alvo estavel");
        conferir(InteracaoPorProximidade.encontrar(teste, List.of(), 82, 82).isEmpty(),
                "Diagonal fora do raio nao mostra dica");
        conferir(InteracaoPorProximidade.encontrar(teste, List.of(), 150, 110).orElseThrow().equals(beta),
                "Apenas o alvo mais proximo e escolhido");
        verificarDicas(catalogo);
    }

    private static void verificarBarreira(CatalogoDeMapas catalogo, DefinicaoMapa mapa, Rectangle corpo) {
        double[][] inicios = {{corpo.getMinX() - 20, corpo.getCenterY()}, {corpo.getMaxX() + 20, corpo.getCenterY()},
                {corpo.getCenterX(), corpo.getMinY() - 20}, {corpo.getCenterX(), corpo.getMaxY() + 20}};
        Direcao[] direcoes = {Direcao.LESTE, Direcao.OESTE, Direcao.SUL, Direcao.NORTE};
        int verificadas = 0;
        for (int i = 0; i < inicios.length; i++) {
            double x = inicios[i][0], y = inicios[i][1];
            if (!catalogo.colisao(mapa.id()).permite(MovimentoDoAvatar.areaDosPes(x, y))) continue;
            var estado = new EstadoExploracao(mapa, "saci");
            estado.atualizarPose(x, y, direcoes[i]);
            var movimento = new MovimentoDoAvatar(estado, catalogo.colisao(mapa.id()));
            for (int tick = 0; tick < 25; tick++) movimento.atualizar(direcoes[i], .05, true);
            conferir(!corpo.intersects(MovimentoDoAvatar.areaDosPes(estado.x(), estado.y())),
                    "Corrida nao atravessa corpo solido");
            conferir(catalogo.colisao(mapa.id()).permite(MovimentoDoAvatar.areaDosPes(estado.x(), estado.y())),
                    "Parada permanece em piso livre");
            verificadas++;
        }
        conferir(verificadas > 0, "Corpo tem aproximacao cardinal para verificar colisao");
    }

    private static void verificarDicas(CatalogoDeMapas catalogo) throws Exception {
        var mapa = catalogo.obter("clareira_inicial");
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var estado = new EstadoExploracao(mapa, "saci");
        int[] interacoes = {0};
        var tela = new TelaExploracao(catalogo, sessao, estado, regiao -> interacoes[0]++);
        PortaisVerificacao.toque(tela, KeyEvent.VK_E);
        conferir(interacoes[0] == 0, "E longe dos alvos nao interage");
        var cuca = catalogo.npcs(mapa.id()).get(0);
        var perto = PortaisVerificacao.pontoDeAproximacao(catalogo, mapa.id(), cuca.regiao());
        estado.atualizarPose(perto.x, perto.y, Direcao.NORTE);
        RenderizacaoDaExploracaoVerificacao.salvar(tela, "dica-e-cuca");
        tela.aoPressionarTecla(KeyEvent.VK_E);
        tela.aoPressionarTecla(KeyEvent.VK_E);
        conferir(interacoes[0] == 1, "Segurar E nao repete conversa");
        tela.aoSoltarTecla(KeyEvent.VK_E);
        var portal = mapa.regioes().stream().filter(regiao -> regiao.id().equals("clareira_fogo")).findFirst().orElseThrow();
        perto = PortaisVerificacao.pontoDeAproximacao(catalogo, mapa.id(), portal);
        estado.atualizarPose(perto.x, perto.y, Direcao.OESTE);
        RenderizacaoDaExploracaoVerificacao.salvar(tela, "dica-e-portal");
        PortaisVerificacao.toque(tela, KeyEvent.VK_E);
        RenderizacaoDaExploracaoVerificacao.salvar(tela, "dica-e-confirmacao");
        var imagem = new BufferedImage(960, 540, BufferedImage.TYPE_INT_ARGB);
        var g = imagem.createGraphics();
        try {
            for (int[] canto : new int[][]{{-100, -100}, {2000, 2000}}) {
                var area = BalaoDeInteracao.desenhar(g, canto[0], canto[1], true);
                conferir(new Rectangle(0, 0, 960, 540).contains(area), "Balao permanece na tela");
            }
        } finally {
            g.dispose();
        }
    }
}
