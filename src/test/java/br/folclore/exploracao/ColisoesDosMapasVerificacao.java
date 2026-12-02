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
