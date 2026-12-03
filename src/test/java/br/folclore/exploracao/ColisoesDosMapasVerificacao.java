package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.telas.TelaExploracao;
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
                    int[][] madeira = {{125, 300}, {210, 250}, {200, 500},
                            {560, 236}, {690, 307}, {450, 400}};
                    for (int[] ponto : madeira) {
                        conferir(visitados[ponto[1] * mapa.largura() + ponto[0]],
                                "Arvore ou tronco deve permitir passagem: " + ponto[0] + "," + ponto[1]);
                    }
                    estado.atualizarPose(400, 400, Direcao.LESTE);
                    var movimento = new MovimentoDoAvatar(estado, colisao);
                    for (int passo = 0; passo < 90; passo++) {
                        conferir(movimento.atualizar(Direcao.LESTE, .01), "Caminhar sobre o tronco caido");
                    }
                    conferir(estado.x() > 529, "Atravessar o tronco sem bloqueio invisivel");
                }
                for (var regiao : mapa.regioes()) {
                    boolean acessivel = false;
                    for (int y = regiao.y(); y < regiao.y() + regiao.altura() && !acessivel; y++) {
                        for (int x = regiao.x(); x < regiao.x() + regiao.largura(); x++) {
                            if (visitados[y * mapa.largura() + x]) {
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
                {468, 190}, {78, 370}, {720, 371}, {765, 371}, {810, 371}, {855, 371}, {901, 369},
                {770, 145}, {680, 230}, {280, 310}, {185, 148}, {490, 555}, {650, 610}, {724, 596}};
        for (int[] ponto : caminhos) {
            conferir(visitados[ponto[1] * mapa.largura() + ponto[0]],
                    "Novo caminho inacessivel em " + ponto[0] + "," + ponto[1]);
        }
        int[][] obstaculos = {{380, 285}, {550, 285}, {380, 420}, {550, 420},
                {780, 330}, {780, 410}, {468, 80}, {724, 535}, {780, 616}};
        for (int[] ponto : obstaculos) {
            conferir(!colisao.permite(MovimentoDoAvatar.areaDosPes(ponto[0], ponto[1])),
                    "Obstaculo liberado em " + ponto[0] + "," + ponto[1]);
        }
        for (var regiao : mapa.regioes()) {
            conferir(colisao.permite(MovimentoDoAvatar.areaDosPes(
                    regiao.area().getCenterX(), regiao.area().getCenterY())),
                    "Centro da interacao precisa de piso: " + regiao.id());
        }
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
