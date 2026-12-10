package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;

public final class CorridaVerificacao {
    public static void main(String[] args) {
        var catalogo = new CatalogoDeMapas();
        var mapa = catalogo.obter("clareira_inicial");
        for (Direcao direcao : Direcao.values()) {
            double[] distancias = new double[2];
            for (int corrida = 0; corrida < 2; corrida++) {
                var estado = new EstadoExploracao(mapa, "saci");
                estado.atualizarPose(480, 360, direcao);
                var movimento = new MovimentoDoAvatar(estado);
                for (int tick = 0; tick < 50; tick++) movimento.atualizar(direcao, .01, corrida == 1);
                distancias[corrida] = Math.hypot(estado.x() - 480, estado.y() - 360);
            }
            conferir(Math.abs(distancias[1] - 2 * distancias[0]) < .00001, "Corrida 2x em " + direcao);
            conferir(Math.abs(distancias[0] - 72) < .00001, "Distância normalizada em " + direcao);
        }
        for (boolean correndo : new boolean[]{false, true}) {
            var estado = new EstadoExploracao(catalogo.obter("arena_fogo"), "saci");
            estado.atualizarPose(560, 280, Direcao.NORTE);
            var movimento = new MovimentoDoAvatar(estado, catalogo.colisao("arena_fogo"));
            for (int tick = 0; tick < 50; tick++) movimento.atualizar(Direcao.NORTE, .05, correndo);
            conferir(estado.y() >= 268 && estado.y() < 270, "Corrida respeita tronco sem atravessar");
        }
    }
}
