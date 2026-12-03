package br.folclore.exploracao;

import java.awt.geom.Rectangle2D;
import java.util.List;

public final class MovimentoDoAvatar {
    private static final double VELOCIDADE = 144;
    private static final double MAXIMO_SEGUNDOS_POR_TICK = 0.05;
    private static final double MEIA_LARGURA_PES = 6;
    private static final double MEIA_ALTURA_PES = 4;
    private final EstadoExploracao estado;
    private final MapaDeColisao colisao;

    public MovimentoDoAvatar(EstadoExploracao estado) {
        this(estado, new MapaDeColisao(estado.mapa(), List.of()));
    }

    public MovimentoDoAvatar(EstadoExploracao estado, MapaDeColisao colisao) {
        this.estado = estado;
        this.colisao = colisao;
    }

    public boolean atualizar(Direcao direcao, double segundos) {
        return atualizar(direcao, segundos, false);
    }

    public boolean atualizar(Direcao direcao, double segundos, boolean correndo) {
        if (direcao == null) {
            return false;
        }
        double distancia = VELOCIDADE * limitarSegundos(segundos) * (correndo ? 2 : 1);
        double deslocamentoX = switch (direcao) {
            case OESTE -> -distancia;
            case LESTE -> distancia;
            case NORTE, SUL -> 0;
        };
        double deslocamentoY = switch (direcao) {
            case NORTE -> -distancia;
            case SUL -> distancia;
            case OESTE, LESTE -> 0;
        };
        int passos = (int) Math.ceil(distancia);
        double x = estado.x();
        double y = estado.y();
        for (int i = 0; i < passos; i++) {
            double candidatoX = limitar(x + deslocamentoX / passos, MEIA_LARGURA_PES, estado.mapa().largura());
            double candidatoY = limitar(y + deslocamentoY / passos, MEIA_ALTURA_PES, estado.mapa().altura());
            if (!colisao.permite(areaDosPes(candidatoX, candidatoY))) {
                break;
            }
            x = candidatoX;
            y = candidatoY;
        }
        boolean moveu = x != estado.x() || y != estado.y();
        estado.atualizarPose(x, y, direcao);
        return moveu;
    }

    public static Rectangle2D areaDosPes(double x, double y) {
        return new Rectangle2D.Double(x - MEIA_LARGURA_PES, y - MEIA_ALTURA_PES,
                2 * MEIA_LARGURA_PES, 2 * MEIA_ALTURA_PES);
    }

    private static double limitar(double posicao, double margem, int tamanho) {
        return Math.max(margem, Math.min(tamanho - margem, posicao));
    }

    public static double limitarSegundos(double segundos) {
        return Math.min(MAXIMO_SEGUNDOS_POR_TICK, Math.max(0, segundos));
    }
}
