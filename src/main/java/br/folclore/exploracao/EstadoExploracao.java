package br.folclore.exploracao;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.progressao.ElencoDoJogador;

public final class EstadoExploracao {
    private DefinicaoMapa mapa;
    private String avatarId;
    private double x;
    private double y;
    private Direcao direcao;

    public EstadoExploracao(DefinicaoMapa mapaInicial, String avatarId) {
        if (avatarId == null || !CatalogoDePersonagens.ids().contains(avatarId)) {
            throw new IllegalArgumentException("Avatar de exploração inválido: " + avatarId);
        }
        this.mapa = mapaInicial;
        this.avatarId = avatarId;
        this.x = (mapaInicial.colunaInicial() + 0.5) * mapaInicial.tamanhoTile();
        this.y = (mapaInicial.linhaInicial() + 0.5) * mapaInicial.tamanhoTile();
        this.direcao = mapaInicial.direcaoInicial();
    }

    public String mapaId() {
        return mapa.id();
    }

    DefinicaoMapa mapa() {
        return mapa;
    }

    public String avatarId() {
        return avatarId;
    }

    public boolean escolherAvatar(String id, ElencoDoJogador elenco) {
        if (elenco.aliado(id).isEmpty()) {
            return false;
        }
        avatarId = id;
        return true;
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

    void mudarMapa(DefinicaoMapa mapa, double x, double y, Direcao direcao) {
        this.mapa = mapa;
        atualizarPose(x, y, direcao);
    }
}
