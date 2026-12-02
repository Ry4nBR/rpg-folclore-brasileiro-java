package br.folclore.ui.telas;

import br.folclore.exploracao.AnimacaoDeCaminhada;
import br.folclore.exploracao.CatalogoDeMapas;
import br.folclore.exploracao.DefinicaoMapa;
import br.folclore.exploracao.EntradaDeExploracao;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.MapaDeColisao;
import br.folclore.exploracao.MovimentoDoAvatar;
import br.folclore.exploracao.RegiaoDeInteracao;
import br.folclore.exploracao.RepositorioDeSpritesDeExploracao;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.ConfirmacaoDeTeleporte;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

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
    private final Shape solidosDeDepuracao;
    private final Shape gradeDeDepuracao;
    private final DefinicaoMapa mapa;
    private final Consumer<RegiaoDeInteracao> interagir;
    private ConfirmacaoDeTeleporte confirmacao;

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado) {
        this(catalogo, sessao, estado, regiao -> {});
    }

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                          Consumer<RegiaoDeInteracao> interagir) {
        this.sessao = sessao;
        this.estado = estado;
        this.interagir = interagir;
        String mapaId = estado.mapaId();
        mapa = catalogo.obter(mapaId);
        MapaDeColisao colisao = catalogo.colisao(mapaId);
        movimento = new MovimentoDoAvatar(estado, colisao);
        projecao = new ProjecaoDoMapa(mapa, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        imagem = catalogo.carregarImagem(mapaId);
        folha = new RepositorioDeSpritesDeExploracao().obter(estado.avatarId());
        animacao = new AnimacaoDeCaminhada(folha);
        if (Boolean.getBoolean("folclore.exploracao.debug")) {
            Path2D solidos = new Path2D.Double();
            colisao.paraCadaTrechoSolido(trecho -> solidos.append(trecho, false));
            solidosDeDepuracao = projecao.paraTela(solidos);
            gradeDeDepuracao = projecao.paraTela(criarGrade(mapa));
        } else {
            solidosDeDepuracao = null;
            gradeDeDepuracao = null;
        }
    }

    private static Shape criarGrade(DefinicaoMapa mapa) {
        Path2D grade = new Path2D.Double();
        int tile = mapa.tamanhoTile();
        for (int x = 0; x <= mapa.largura(); x += tile) {
            grade.append(new Line2D.Double(x, 0, x, mapa.altura()), false);
        }
        for (int y = 0; y <= mapa.altura(); y += tile) {
            grade.append(new Line2D.Double(0, y, mapa.largura(), y), false);
        }
        return grade;
    }

    public SessaoDeJogo sessao() {
        return sessao;
    }

    public EstadoExploracao estado() {
        return estado;
    }

    public void mostrarConfirmacao(String destino, Consumer<Boolean> responder) {
        entrada.suspender();
        animacao.parar();
        Rectangle areaMapa = projecao.area().getBounds();
        int largura = Math.min(areaMapa.width - 24, 470);
        int altura = 104;
        var area = new Rectangle(areaMapa.x + (areaMapa.width - largura) / 2,
                areaMapa.y + areaMapa.height - altura - 16, largura, altura);
        confirmacao = new ConfirmacaoDeTeleporte(area, destino, sim -> {
            confirmacao = null;
            responder.accept(sim);
        });
    }

    @Override
    public void atualizar() {
        long agora = System.nanoTime();
        double segundos = (agora - ultimaAtualizacao) / 1_000_000_000.0;
        ultimaAtualizacao = agora;
        if (confirmacao != null) {
            return;
        }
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
        if (gradeDeDepuracao != null) {
            g.setColor(new Color(210, 36, 60, 112));
            g.fill(solidosDeDepuracao);
            g.setColor(new Color(255, 255, 255, 120));
            g.draw(gradeDeDepuracao);
            g.setColor(Color.CYAN);
            g.draw(projecao.paraTela(MovimentoDoAvatar.areaDosPes(estado.x(), estado.y())));
            g.setColor(Color.YELLOW);
            for (RegiaoDeInteracao regiao : mapa.regioes()) {
                Shape area = projecao.paraTela(regiao.area());
                if (regiao.contem(estado.x(), estado.y())) {
                    g.fill(area);
                } else {
                    g.draw(area);
                }
            }
        }
        if (confirmacao != null) {
            confirmacao.desenhar(g);
        }
    }

    @Override
    public void aoClicar(int x, int y) {
    }

    @Override
    public void aoMoverMouse(int x, int y) {
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (confirmacao != null) {
            if (entrada.bloquearAteSoltar(codigo)) {
                confirmacao.aoPressionarTecla(codigo);
            }
            return;
        }
        if (entrada.pressionar(codigo)) {
            mapa.regiaoEm(estado.x(), estado.y()).ifPresent(interagir);
        }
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
