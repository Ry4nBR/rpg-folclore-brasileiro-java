package br.folclore.ui.telas;

import br.folclore.exploracao.CatalogoDeMapas;
import br.folclore.exploracao.Direcao;
import br.folclore.exploracao.EntradaDeExploracao;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.MovimentoDoAvatar;
import br.folclore.exploracao.RepositorioDeSpritesDeExploracao;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class TelaExploracao implements Tela {
    private final SessaoDeJogo sessao;
    private final EstadoExploracao estado;
    private final EntradaDeExploracao entrada = new EntradaDeExploracao();
    private final MovimentoDoAvatar movimento;
    private long ultimaAtualizacao = System.nanoTime();
    private final ProjecaoDoMapa projecao;
    private final BufferedImage imagem;
    private final RepositorioDeSpritesDeExploracao.Folha folha;

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado) {
        this.sessao = sessao;
        this.estado = estado;
        movimento = new MovimentoDoAvatar(estado);
        String mapaId = estado.mapaId();
        projecao = new ProjecaoDoMapa(catalogo.obter(mapaId), ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        imagem = catalogo.carregarImagem(mapaId);
        folha = new RepositorioDeSpritesDeExploracao().obter(estado.avatarId());
    }

    public SessaoDeJogo sessao() {
        return sessao;
    }

    public EstadoExploracao estado() {
        return estado;
    }

    @Override
    public void atualizar() {
        long agora = System.nanoTime();
        double segundos = (agora - ultimaAtualizacao) / 1_000_000_000.0;
        ultimaAtualizacao = agora;
        movimento.atualizar(entrada.direcaoAtiva(), segundos);
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        projecao.desenhar(g, imagem);
        projecao.desenhar(g, folha.repouso(Direcao.SUL), estado.x() - folha.ancoraX(),
                estado.y() - folha.ancoraY());
    }

    @Override
    public void aoClicar(int x, int y) {
    }

    @Override
    public void aoMoverMouse(int x, int y) {
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        entrada.pressionar(codigo);
    }

    @Override
    public void aoSoltarTecla(int codigo) {
        entrada.soltar(codigo);
    }

    @Override
    public void aoPerderFoco() {
        entrada.limpar();
    }

    @Override
    public void aoSair() {
        entrada.limpar();
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
