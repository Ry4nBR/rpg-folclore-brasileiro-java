package br.folclore.ui.telas;

import br.folclore.exploracao.AnimacaoDeCaminhada;
import br.folclore.exploracao.CatalogoDeMapas;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.exploracao.DefinicaoMapa;
import br.folclore.exploracao.EntradaDeExploracao;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.MapaDeColisao;
import br.folclore.exploracao.MovimentoDoAvatar;
import br.folclore.exploracao.NpcDeMapa;
import br.folclore.exploracao.Portal;
import br.folclore.exploracao.PrimeiroPlanoDoMapa;
import br.folclore.exploracao.InteracaoPorProximidade;
import br.folclore.exploracao.RegiaoDeInteracao;
import br.folclore.exploracao.RepositorioDeSpritesDeExploracao;
import br.folclore.exploracao.TransicaoDeMapa;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.itens.UsoDePocao;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.FluxoDeGinasio;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.temas.TemasDaInterface;
import br.folclore.ui.componentes.CaixaDeTexto;
import br.folclore.ui.componentes.ConfirmacaoSimNao;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import br.folclore.ui.componentes.MiniMapa;
import br.folclore.ui.componentes.BarraDaExploracao;
import br.folclore.ui.componentes.PainelDePocoes;
import br.folclore.ui.componentes.BalaoDeInteracao;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class TelaExploracao implements Tela {
    private final SessaoDeJogo sessao;
    private final EstadoExploracao estado;
    private final EntradaDeExploracao entrada = new EntradaDeExploracao();
    private MovimentoDoAvatar movimento;
    private long ultimaAtualizacao = System.nanoTime();
    private ProjecaoDoMapa projecao;
    private MiniMapa miniMapa;
    private final BarraDaExploracao barra = new BarraDaExploracao(
            this::abrirMochila, this::abrirEquipe, this::abrirOpcoes, this::salvarPeloAtalho);
    private PainelDePocoes painelDePocoes;
    private BufferedImage imagem;
    private boolean cenarioDestruido;
    private final RepositorioDeSpritesDeExploracao sprites = new RepositorioDeSpritesDeExploracao();
    private RepositorioDeSpritesDeExploracao.Folha folha;
    private AnimacaoDeCaminhada animacao;
    private String avatarDesenhado;
    private Shape solidosDeDepuracao;
    private Shape gradeDeDepuracao;
    private DefinicaoMapa mapa;
    private List<NpcDeMapa> npcs;
    private List<PrimeiroPlanoDoMapa.Elemento> primeiroPlano;
    private final CatalogoDeMapas catalogo;
    private final TransicaoDeMapa transicao;
    private final GerenciadorDeTelas gerenciador;
    private final CheckpointDaClareira checkpoint;
    private final Consumer<RegiaoDeInteracao> interagir;
    private final Runnable voltarAoMenu;
    private ConfirmacaoSimNao confirmacao;
    private CaixaDeTexto aviso;
    private long fimDoAviso;
    private boolean ativa = true;

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado) {
        this(catalogo, sessao, estado, regiao -> {});
    }

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                          Consumer<RegiaoDeInteracao> interagir) {
        this(catalogo, sessao, estado, null, null, interagir, () -> {});
    }

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                          GerenciadorDeTelas gerenciador) {
        this(catalogo, sessao, estado, gerenciador, new CheckpointDaClareira(sessao));
    }

    public TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                          GerenciadorDeTelas gerenciador, CheckpointDaClareira checkpoint) {
        this(catalogo, sessao, estado, gerenciador, checkpoint,
                () -> gerenciador.trocarPara(new TelaInicial(gerenciador)));
    }

    TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                    GerenciadorDeTelas gerenciador, CheckpointDaClareira checkpoint, Runnable voltarAoMenu) {
        this(catalogo, sessao, estado, gerenciador, checkpoint, regiao -> {}, voltarAoMenu);
    }

    private TelaExploracao(CatalogoDeMapas catalogo, SessaoDeJogo sessao, EstadoExploracao estado,
                           GerenciadorDeTelas gerenciador, CheckpointDaClareira checkpoint,
                           Consumer<RegiaoDeInteracao> interagir, Runnable voltarAoMenu) {
        this.sessao = sessao;
        this.estado = estado;
        this.catalogo = catalogo;
        this.gerenciador = gerenciador;
        this.checkpoint = checkpoint;
        this.voltarAoMenu = voltarAoMenu;
        if (gerenciador != null) {
            sessao.vincularExploracao(estado);
        }
        transicao = new TransicaoDeMapa(catalogo);
        this.interagir = interagir;
        DefinicaoMapa mapaInicial = catalogo.obter(estado.mapaId());
        atualizarAvatar();
        montarCenario(mapaInicial, catalogo.carregarImagem(mapaInicial.id(),
                mapaInicial.usaImagemDestruida(sessao.progressoDeArenas())));
    }

    private void atualizarAvatar() {
        if (!estado.avatarId().equals(avatarDesenhado)) {
            folha = sprites.obter(estado.avatarId());
            animacao = new AnimacaoDeCaminhada(folha);
            avatarDesenhado = estado.avatarId();
        }
    }

    private void montarCenario(DefinicaoMapa mapa, BufferedImage imagem) {
        this.mapa = mapa;
        npcs = catalogo.npcs(mapa.id()).stream().sorted(Comparator.comparingInt(NpcDeMapa::y)).toList();
        aplicarCenario(imagem, mapa.usaImagemDestruida(sessao.progressoDeArenas()));
        primeiroPlano = PrimeiroPlanoDoMapa.carregar(mapa);
        projecao = new ProjecaoDoMapa(mapa, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA,
                ConfiguracoesUi.ZOOM_MAPA);
        projecao.acompanhar(estado.x(), estado.y());
    }

    private void aplicarCenario(BufferedImage imagem, boolean destruido) {
        miniMapa = new MiniMapa(mapa, imagem, npcs);
        this.imagem = imagem;
        cenarioDestruido = destruido;
        MapaDeColisao colisao = catalogo.colisao(mapa.id(), destruido);
        movimento = new MovimentoDoAvatar(estado, colisao);
        if (Boolean.getBoolean("folclore.exploracao.debug")) {
            Path2D solidos = new Path2D.Double();
            colisao.paraCadaTrechoSolido(trecho -> solidos.append(trecho, false));
            solidosDeDepuracao = solidos;
            gradeDeDepuracao = criarGrade(mapa);
        } else {
            solidosDeDepuracao = null;
            gradeDeDepuracao = null;
        }
    }

    private void sincronizarCenario() {
        boolean destruido = mapa.usaImagemDestruida(sessao.progressoDeArenas());
        if (destruido != cenarioDestruido) {
            aplicarCenario(catalogo.carregarImagem(mapa.id(), destruido), destruido);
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
        perguntar("Deseja se teleportar para " + destino + "?", responder);
    }

    private void perguntar(String pergunta, Consumer<Boolean> responder) {
        entrada.suspender();
        animacao.parar();
        aviso = null;
        confirmacao = new ConfirmacaoSimNao(areaDaCaixa(), pergunta, sim -> {
            confirmacao = null;
            responder.accept(sim);
        });
    }

    private Rectangle areaDaCaixa() {
        Rectangle areaMapa = projecao.area().getBounds();
        int largura = Math.min(areaMapa.width - 24, 470);
        int altura = 104;
        return new Rectangle(areaMapa.x + (areaMapa.width - largura) / 2,
                areaMapa.y + areaMapa.height - altura - 16, largura, altura);
    }

    private void mostrarAviso(String mensagem) {
        Rectangle area = areaDaCaixa();
        aviso = new CaixaDeTexto(area.x, area.y, area.width, area.height);
        aviso.definirTexto(mensagem);
        aviso.completar();
        fimDoAviso = System.nanoTime() + 4_000_000_000L;
    }

    private void interagirCom(RegiaoDeInteracao regiao) {
        var portal = catalogo.portal(mapa.id(), regiao.id());
        if (regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL && portal.isPresent()) {
            confirmarTeleporte(portal.get());
        } else if (regiao.tipo() == RegiaoDeInteracao.Tipo.NPC && mapa.indiceArena() >= 0 && gerenciador != null) {
            npcs.stream().filter(npc -> npc.regiao().equals(regiao)).findFirst().ifPresent(this::conversarNaArena);
        } else if (regiao.tipo() == RegiaoDeInteracao.Tipo.NPC && regiao.id().equals("cuca")
                && gerenciador != null) {
            gerenciador.trocarPara(new TelaConversaDaCuca(this, this::abrirMenuDaClareira,
                    this::retomarExploracao));
        } else {
            interagir.accept(regiao);
        }
    }

    private void abrirMenuDaClareira() {
        gerenciador.trocarPara(new TelaMenuClareira(gerenciador, sessao, estado, this::retomarExploracao, checkpoint));
    }

    private void abrirEquipe() {
        gerenciador.trocarPara(TelaEquipe.naExploracao(gerenciador, sessao, estado, this::retomarExploracao,
                checkpoint, this));
    }

    private void abrirOpcoes() {
        gerenciador.trocarPara(new TelaConfiguracoes(TemasDaInterface.global(), this::retomarExploracao, this));
    }

    private void abrirMochila() {
        entrada.suspender();
        animacao.parar();
        painelDePocoes = new PainelDePocoes(sessao.inventario(), sessao.getEquipe().getMembros(), null, false,
                (pocao, alvo) -> {
                    if (!UsoDePocao.consumirRecuperacao(sessao.inventario(), pocao, alvo)) {
                        return false;
                    }
                    painelDePocoes = null;
                    mostrarAviso(pocao.nome() + " usada em " + alvo.getNome() + ".");
                    salvarCheckpoint();
                    return true;
                }, () -> painelDePocoes = null);
    }

    private boolean barraInterativa() {
        return gerenciador != null && ativa && confirmacao == null && painelDePocoes == null;
    }

    private void conversarNaArena(NpcDeMapa npc) {
        int fase = sessao.getEncontrosVencidos();
        var fluxo = new FluxoDeGinasio(gerenciador, sessao, mapa.indiceArena(),
                this::retomarExploracao, this::recuperarNaClareira, checkpoint, this::mostrarAviso);
        if (npc.indiceEncontro() < fase) {
            if (sessao.podeDisputarRevanche(mapa.indiceArena())) {
                perguntar("Deseja enfrentar este adversário em uma revanche?", sim -> {
                    if (sim) {
                        fluxo.desafiarRevanche(this, npc);
                    }
                });
            } else {
                mostrarAviso("Você já venceu este desafio nesta dificuldade.");
            }
            return;
        }
        if (npc.indiceEncontro() > fase) {
            mostrarAviso("Vença o desafio anterior para enfrentar este adversário.");
            return;
        }
        if (!fluxo.desafiarNpc(this, npc)) {
            mostrarAviso("Este desafio ainda não está disponível.");
        }
    }

    private void retomarExploracao() {
        ativa = true;
        entrada.limpar();
        atualizarAvatar();
        animacao.parar();
        aviso = null;
        ultimaAtualizacao = System.nanoTime();
        gerenciador.trocarPara(this);
    }

    private void recuperarNaClareira() {
        transicao.retornarAClareira(estado, this::montarCenario);
        retomarExploracao();
        salvarCheckpoint();
    }

    private void salvarCheckpoint() {
        if (checkpoint != null && !checkpoint.salvar()) {
            mostrarAviso("Falha ao salvar o progresso.");
        }
    }

    private void salvarPeloAtalho() {
        if (checkpoint != null) {
            mostrarAviso(checkpoint.salvar() ? "Progresso salvo." : "Falha ao salvar o progresso.");
        }
    }

    private void oferecerSaida() {
        perguntar("Salvar o progresso e voltar ao menu inicial?", sim -> {
            if (sim) {
                if (checkpoint.salvar()) {
                    voltarAoMenu.run();
                } else {
                    mostrarAviso("Não foi possível salvar. Você continua no mapa.");
                }
            }
        });
    }

    void registrarEntradaNaClareira() {
        salvarCheckpoint();
    }

    private void confirmarTeleporte(Portal portal) {
        String bloqueio = transicao.motivoBloqueio(sessao, portal);
        if (bloqueio != null) {
            mostrarAviso(bloqueio);
            return;
        }
        String destino = switch (portal.destino()) {
            case "arena_fogo" -> "Arena de Fogo";
            case "arena_planta" -> "Arena de Planta";
            case "arena_agua" -> "Arena de Água";
            case "clareira_inicial" -> "Clareira";
            default -> portal.destino();
        };
        mostrarConfirmacao(destino, sim -> {
            if (sim) {
                try {
                    transicao.efetivar(sessao, estado, portal, this::montarCenario);
                    if (estado.mapaId().equals("clareira_inicial")) {
                        salvarCheckpoint();
                    }
                } catch (IllegalStateException e) {
                    mostrarAviso(e.getMessage());
                } catch (IllegalArgumentException e) {
                    mostrarAviso("Não foi possível viajar para " + destino + ". Tente novamente.");
                }
            }
        });
    }

    @Override
    public void atualizar() {
        sincronizarCenario();
        long agora = System.nanoTime();
        double segundos = (agora - ultimaAtualizacao) / 1_000_000_000.0;
        ultimaAtualizacao = agora;
        if (aviso != null && agora - fimDoAviso >= 0) {
            aviso = null;
        }
        if (confirmacao != null || painelDePocoes != null) {
            return;
        }
        boolean moveu = movimento.atualizar(entrada.direcaoAtiva(folha.aceitaDiagonais()),
                MovimentoDoAvatar.limitarSegundos(segundos) / projecao.zoom(), entrada.correndo());
        animacao.atualizar(estado.direcao(), moveu,
                MovimentoDoAvatar.limitarSegundos(segundos) * (entrada.correndo() ? 2 : 1));
    }

    @Override
    public int largura() {
        return ConfiguracoesUi.LARGURA + ConfiguracoesUi.LARGURA_BARRA_EXPLORACAO;
    }

    @Override
    public void desenhar(Graphics2D g) {
        sincronizarCenario();
        projecao.acompanhar(estado.x(), estado.y());
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        projecao.desenhar(g, imagem);
        desenharPersonagens(g);
        if (gradeDeDepuracao != null) {
            g.setColor(new Color(210, 36, 60, 112));
            g.fill(projecao.paraTela(solidosDeDepuracao));
            g.setColor(new Color(255, 255, 255, 120));
            g.draw(projecao.paraTela(gradeDeDepuracao));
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
        desenharBarra(g, barraInterativa());
        if (ativa && confirmacao == null && aviso == null && painelDePocoes == null) {
            desenharDicaDeInteracao(g);
        }
        if (confirmacao != null) {
            confirmacao.desenhar(g);
        }
        if (aviso != null) {
            aviso.desenhar(g);
        }
        if (painelDePocoes != null) {
            painelDePocoes.desenhar(g);
        }
    }

    void desenharBarra(Graphics2D g, boolean interativa) {
        barra.desenhar(g, sessao.getEquipe(), interativa);
        miniMapa.desenhar(g, estado, projecao, sessao);
    }

    private void desenharPersonagens(Graphics2D g) {
        record Desenho(double profundidade, Runnable desenhar) {}
        var desenhos = new ArrayList<Desenho>();
        desenhos.add(new Desenho(estado.y(), () -> desenharAvatar(g)));
        for (NpcDeMapa npc : npcs) {
            desenhos.add(new Desenho(npc.y(), () -> {
                var pose = npc.pose();
                double escala = pose.escala() * sprites.escala() / projecao.zoom();
                projecao.desenhar(g, pose.quadroAtual(), npc.x() - pose.ancoraX() * escala,
                        npc.y() - pose.ancoraY() * escala, escala);
            }));
        }
        for (var elemento : primeiroPlano) {
            desenhos.add(new Desenho(elemento.profundidade(), () -> {
                var camada = (Graphics2D) g.create();
                try {
                    camada.clip(projecao.paraTela(elemento.contorno()));
                    projecao.desenhar(camada, imagem);
                } finally {
                    camada.dispose();
                }
            }));
        }
        desenhos.sort(Comparator.comparingDouble(Desenho::profundidade));
        desenhos.forEach(desenho -> desenho.desenhar().run());
    }

    private void desenharDicaDeInteracao(Graphics2D g) {
        InteracaoPorProximidade.encontrar(mapa, npcs, estado.x(), estado.y()).ifPresent(regiao -> {
            double x = regiao.area().getCenterX(), y = regiao.y();
            var npc = npcs.stream().filter(item -> item.regiao().equals(regiao)).findFirst();
            if (npc.isPresent()) {
                var personagem = npc.get();
                x = personagem.x();
                y = personagem.y() - personagem.pose().ancoraY() * personagem.pose().escala()
                        * sprites.escala() / projecao.zoom();
            } else {
                // Mantem o aviso do portal acima da cabeca do jogador ao encostar nele.
                y -= folha.ancoraY() * escalaDoAvatar();
            }
            var ponto = projecao.paraTela(x, y);
            BalaoDeInteracao.desenhar(g, ponto.getX(), ponto.getY(), regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL);
        });
    }

    private void desenharAvatar(Graphics2D g) {
        double escala = escalaDoAvatar();
        projecao.desenhar(g, animacao.quadro(estado.direcao()), estado.x() - folha.ancoraX() * escala,
                estado.y() - folha.ancoraY() * escala, escala, folha.preservaResolucao());
    }

    private double escalaDoAvatar() {
        return folha.escalaVisual() * sprites.escala() / projecao.zoom();
    }

    @Override
    public void aoClicar(int x, int y) {
        if (painelDePocoes != null) {
            painelDePocoes.aoClicar(x, y);
        } else if (confirmacao != null) {
            confirmacao.aoClicar(x, y);
        } else if (barraInterativa()) {
            barra.aoClicar(x, y);
        }
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        if (painelDePocoes != null) {
            painelDePocoes.aoMoverMouse(x, y);
        } else if (confirmacao != null) {
            confirmacao.aoMoverMouse(x, y);
        } else if (barraInterativa()) {
            barra.aoMoverMouse(x, y);
        }
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (painelDePocoes != null) {
            if (entrada.bloquearAteSoltar(codigo)) {
                painelDePocoes.aoPressionarTecla(codigo);
            }
            return;
        }
        if (confirmacao != null) {
            if (entrada.bloquearAteSoltar(codigo)) {
                confirmacao.aoPressionarTecla(codigo);
            }
            return;
        }
        if (codigo == KeyEvent.VK_ESCAPE && gerenciador != null && checkpoint != null) {
            if (entrada.bloquearAteSoltar(codigo)) {
                oferecerSaida();
            }
            return;
        }
        if (entrada.pressionar(codigo)) {
            InteracaoPorProximidade.encontrar(mapa, npcs, estado.x(), estado.y()).ifPresent(this::interagirCom);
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
        ativa = false;
        entrada.limpar();
        animacao.parar();
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
