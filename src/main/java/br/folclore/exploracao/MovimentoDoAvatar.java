package br.folclore.exploracao;

public final class MovimentoDoAvatar {
    private static final double VELOCIDADE = 144;
    private static final double MAXIMO_SEGUNDOS_POR_TICK = 0.05;
    private final EstadoExploracao estado;

    public MovimentoDoAvatar(EstadoExploracao estado) {
        this.estado = estado;
    }

    public boolean atualizar(Direcao direcao, double segundos) {
        if (direcao == null) {
            return false;
        }
        double distancia = VELOCIDADE * limitarSegundos(segundos);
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
        estado.atualizarPose(estado.x() + deslocamentoX, estado.y() + deslocamentoY, direcao);
        return deslocamentoX != 0 || deslocamentoY != 0;
    }

    public static double limitarSegundos(double segundos) {
        return Math.min(MAXIMO_SEGUNDOS_POR_TICK, Math.max(0, segundos));
    }
}
