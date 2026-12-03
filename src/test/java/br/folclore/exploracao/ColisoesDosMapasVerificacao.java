package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.telas.TelaExploracao;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.List;

public final class ColisoesDosMapasVerificacao {
    public static void main(String[] args) throws IOException {
        var catalogo = new CatalogoDeMapas();
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        String propriedade = "folclore.exploracao.debug";
        String antes = System.getProperty(propriedade);
        System.setProperty(propriedade, "true");
        try {
            for (String id : List.of("clareira_inicial", "arena_fogo", "arena_planta", "arena_agua")) {
                var mapa = catalogo.obter(id);
                var estado = new EstadoExploracao(mapa, "saci");
                var colisao = catalogo.colisao(id);
                var visitados = visitar(mapa, colisao, (int) estado.x(), (int) estado.y());
                if (id.equals("clareira_inicial")) {
                    verificarNovaClareira(mapa, colisao, visitados);
                }
                if (id.equals("arena_fogo")) {
                    int[][] madeira = {{125, 300}, {210, 250}, {200, 500}};
                    for (int[] ponto : madeira) {
                        conferir(visitados[ponto[1] * mapa.largura() + ponto[0]],
                                "Arvore em pe deve permitir passagem por tras: " + ponto[0] + "," + ponto[1]);
                    }
                    for (int[] ponto : new int[][]{{560, 236}, {690, 307}, {450, 400}}) {
                        conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(ponto[0], ponto[1])),
                                "Tronco caido deve bloquear: " + ponto[0] + "," + ponto[1]);
                    }
                    var movimento = new MovimentoDoAvatar(estado, colisao);
                    // Aproximacao por baixo do tronco superior, usando o movimento real.
                    estado.atualizarPose(560, 280, Direcao.NORTE);
                    for (int passo = 0; passo < 40; passo++) movimento.atualizar(Direcao.NORTE, .01);
                    conferir(estado.y() >= 268 && estado.y() < 280, "Movimento para antes do tronco caido");
                }
                for (var regiao : mapa.regioes()) {
                    boolean acessivel = false;
                    var alcance = InteracaoPorProximidade.areaDeAlcance(regiao);
                    for (int y = Math.max(0, alcance.y); y < Math.min(mapa.altura(), alcance.getMaxY()) && !acessivel; y++) {
                        for (int x = Math.max(0, alcance.x); x < Math.min(mapa.largura(), alcance.getMaxX()); x++) {
                            if (visitados[y * mapa.largura() + x]
                                    && InteracaoPorProximidade.encontrar(mapa, catalogo.npcs(id), x, y)
                                            .filter(regiao::equals).isPresent()) {
                                acessivel = true;
                                break;
                            }
                        }
                    }
                    conferir(acessivel, id + " sem rota para " + regiao.id());
                }
                for (var npc : catalogo.npcs(id)) {
                    conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(npc.x(), npc.y())),
                            "NPC deve bloquear os pés");
                }
                conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(0, 360))
                                && !colisao.permite(MovimentoDoAvatar.areaDosPes(960, 360))
                                && !colisao.permite(MovimentoDoAvatar.areaDosPes(480, 0))
                                && !colisao.permite(MovimentoDoAvatar.areaDosPes(480, 720)),
                        "Bordas de " + id);
                RenderizacaoDaExploracaoVerificacao.salvar(new TelaExploracao(catalogo, sessao, estado), id + "-colisao");
            }
            verificarFogoRestaurado(catalogo, sessao);
        } finally {
            if (antes == null) {
                System.clearProperty(propriedade);
            } else {
                System.setProperty(propriedade, antes);
            }
        }
        conferir(!catalogo.colisao("arena_fogo").permite(MovimentoDoAvatar.areaDosPes(436, 355)), "Labaredas");
        conferir(!catalogo.colisao("arena_agua").permite(MovimentoDoAvatar.areaDosPes(450, 446)), "Água aberta");
        conferir(catalogo.colisao("arena_agua").permite(MovimentoDoAvatar.areaDosPes(258, 448)), "Vitória-régia");
    }

    private static void verificarNovaClareira(DefinicaoMapa mapa, MapaDeColisao colisao, boolean[] visitados) {
        int[][] caminhos = {{468, 275}, {380, 365}, {550, 365}, {468, 440},
                {468, 173}, {104, 370}, {720, 371}, {765, 371}, {810, 371}, {855, 371},
                {770, 145}, {680, 230}, {280, 310}, {185, 148}, {490, 555}, {650, 610}, {724, 596},
                {380, 285}, {550, 285}, {380, 420}, {550, 420}, {780, 616}, {587, 500}};
        for (int[] ponto : caminhos) {
            conferir(visitados[ponto[1] * mapa.largura() + ponto[0]],
                    "Novo caminho inacessivel em " + ponto[0] + "," + ponto[1]);
        }
        int[][] obstaculos = {{780, 330}, {780, 410}, {468, 80},
                {180, 25}, {28, 364}, {944, 364}, {460, 682}, {64, 590}, {940, 615},
                {152, 112}, {770, 110}, {724, 535}, {800, 547}};
        for (int[] ponto : obstaculos) {
            conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(ponto[0], ponto[1])),
                    "Obstaculo liberado em " + ponto[0] + "," + ponto[1]);
        }
        for (var regiao : mapa.regioes()) {
            var area = regiao.area();
            if (regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL) {
                for (int y = area.y; y < area.getMaxY(); y++) {
                    for (int x = area.x; x < area.getMaxX(); x++) {
                        conferir(!colisao.permite(new Rectangle2D.Double(x, y, 1, 1)),
                                "Portal permite passagem em " + regiao.id() + " " + x + "," + y);
                    }
                }
            } else {
                conferir(colisao.permite(MovimentoDoAvatar.areaDosPes(area.getCenterX(), area.getCenterY())),
                        "Aproximação de NPC livre: " + regiao.id());
            }
        }
    }

    private static void verificarFogoRestaurado(CatalogoDeMapas catalogo, SessaoDeJogo sessao) throws IOException {
        var mapa = catalogo.obter("arena_fogo");
        var estado = new EstadoExploracao(mapa, "saci");
        var colisao = catalogo.colisao(mapa.id(), false);
        var visitados = visitar(mapa, colisao, (int) estado.x(), (int) estado.y());
        for (int[] ponto : new int[][]{{125, 300}, {210, 250}, {200, 500}, {436, 355}, {728, 485}, {320, 618}}) {
            conferir(visitados[ponto[1] * mapa.largura() + ponto[0]],
                    "Árvore em pé, grama, planta ou pedra impede passagem: " + ponto[0] + "," + ponto[1]);
        }
        for (int[] ponto : new int[][]{{560, 236}, {690, 307}, {450, 400}}) {
            conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(ponto[0], ponto[1])),
                    "Tronco caído deve bloquear: " + ponto[0] + "," + ponto[1]);
        }
        sessao.visitarArena(0);
        for (int encontro = 0; encontro < 3; encontro++) sessao.registrarVitoriaNoEncontro();
        var tela = new TelaExploracao(catalogo, sessao, estado);
        RenderizacaoDaExploracaoVerificacao.salvar(tela, "arena_fogo-restaurada-colisao");
    }

    private static boolean[] visitar(DefinicaoMapa mapa, MapaDeColisao colisao, int x, int y) {
        int largura = mapa.largura();
        int altura = mapa.altura();
        conferir(colisao.permite(MovimentoDoAvatar.areaDosPes(x, y)), "Surgimento bloqueado em " + mapa.id());
        boolean[] visitados = new boolean[largura * altura];
        var fila = new ArrayDeque<Integer>();
        fila.add(y * largura + x);
        visitados[fila.peek()] = true;
        int[] dx = {0, -1, 1, 0};
        int[] dy = {1, 0, 0, -1};
        while (!fila.isEmpty()) {
            int ponto = fila.remove();
            for (int i = 0; i < dx.length; i++) {
                int px = ponto % largura + dx[i];
                int py = ponto / largura + dy[i];
                if (px < 0 || px >= largura || py < 0 || py >= altura) {
                    continue;
                }
                int destino = py * largura + px;
                if (!visitados[destino] && colisao.permite(MovimentoDoAvatar.areaDosPes(px, py))) {
                    visitados[destino] = true;
                    fila.add(destino);
                }
            }
        }
        return visitados;
    }
}
