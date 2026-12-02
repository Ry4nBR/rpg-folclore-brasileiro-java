package br.folclore.exploracao;

public final class MovimentoDoAvatar {
    private static final double VELOCIDADE = 144;
    private static final double MAXIMO_SEGUNDOS_POR_TICK = 0.05;
    static final double MEIA_LARGURA_PES = 6;
    static final double MEIA_ALTURA_PES = 4;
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
        double x = limitar(estado.x() + deslocamentoX, MEIA_LARGURA_PES, estado.mapa().largura());
        double y = limitar(estado.y() + deslocamentoY, MEIA_ALTURA_PES, estado.mapa().altura());
        boolean moveu = x != estado.x() || y != estado.y();
        estado.atualizarPose(x, y, direcao);
        return moveu;
    }

    private static double limitar(double posicao, double margem, int tamanho) {
        return Math.max(margem, Math.min(tamanho - margem, posicao));
    }

    public static double limitarSegundos(double segundos) {
        return Math.min(MAXIMO_SEGUNDOS_POR_TICK, Math.max(0, segundos));
    }
}
