package br.folclore.ui.telas;

import br.folclore.exploracao.AnimacaoDeCaminhada;
import br.folclore.exploracao.CatalogoDeMapas;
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
    private final AnimacaoDeCaminhada animacao;

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado) {
        this.sessao = sessao;
        this.estado = estado;
        String mapaId = estado.mapaId();
        movimento = new MovimentoDoAvatar(estado, catalogo.colisao(mapaId));
        projecao = new ProjecaoDoMapa(catalogo.obter(mapaId), ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        imagem = catalogo.carregarImagem(mapaId);
        folha = new RepositorioDeSpritesDeExploracao().obter(estado.avatarId());
        animacao = new AnimacaoDeCaminhada(folha);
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
        boolean moveu = movimento.atualizar(entrada.direcaoAtiva(), segundos);
        animacao.atualizar(estado.direcao(), moveu, MovimentoDoAvatar.limitarSegundos(segundos));
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        projecao.desenhar(g, imagem);
        projecao.desenhar(g, animacao.quadro(estado.direcao()), estado.x() - folha.ancoraX(),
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
        animacao.parar();
    }

    @Override
    public void aoSair() {
        entrada.limpar();
        animacao.parar();
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
