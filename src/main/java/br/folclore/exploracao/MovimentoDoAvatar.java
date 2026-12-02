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
        double distancia = VELOCIDADE * Math.min(MAXIMO_SEGUNDOS_POR_TICK, Math.max(0, segundos));
        double deslocamentoY = switch (direcao) {
            case NORTE -> -distancia;
            case SUL -> distancia;
            case OESTE, LESTE -> 0;
        };
        estado.atualizarPose(estado.x(), estado.y() + deslocamentoY, direcao);
        return deslocamentoY != 0;
    }
}
