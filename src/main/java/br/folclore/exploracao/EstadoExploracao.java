package br.folclore.exploracao;

import java.util.Set;

public final class EstadoExploracao {
    private static final Set<String> AVATARES = Set.of("saci", "lobisomem", "negrinho_do_pastoreio");

    private final String mapaId;
    private final String avatarId;
    private double x;
    private double y;
    private Direcao direcao;

    public EstadoExploracao(DefinicaoMapa mapaInicial, String avatarId) {
        if (avatarId == null || !AVATARES.contains(avatarId)) {
            throw new IllegalArgumentException("Avatar de exploração inválido: " + avatarId);
        }
        this.mapaId = mapaInicial.id();
        this.avatarId = avatarId;
        this.x = (mapaInicial.colunaInicial() + 0.5) * mapaInicial.tamanhoTile();
        this.y = (mapaInicial.linhaInicial() + 0.5) * mapaInicial.tamanhoTile();
        this.direcao = mapaInicial.direcaoInicial();
    }

    public String mapaId() {
        return mapaId;
    }

    public String avatarId() {
        return avatarId;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public Direcao direcao() {
        return direcao;
    }

    void atualizarPose(double x, double y, Direcao direcao) {
        this.x = x;
        this.y = y;
        this.direcao = direcao;
    }
}
