package br.folclore.ui.telas;

import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.itens.Pocao;
import br.folclore.itens.UsoDePocao;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.BarraDeXp;
import br.folclore.ui.componentes.IdentificacaoDePersonagem;
import br.folclore.ui.componentes.PainelDePocoes;
import br.folclore.ui.componentes.RepositorioDeRetratos;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

public class TelaEquipe implements Tela {
    private static final int TOPO_LISTAS = 103;
    private static final int ALTURA_ATIVO = 49;
    private static final int ALTURA_RESERVA = 27;
    private static final int ESQUERDA_ATIVOS = 35;
    private static final int ESQUERDA_RESERVA = 541;
    private static final int LARGURA_ATIVOS = 472;
    private static final int LARGURA_RESERVA = 384;
    private static final int TAMANHO_SLOT = 22;
    private static final Color PAINEL = new Color(45, 55, 50);
    private static final Color SELECAO = new Color(66, 103, 84);

    private final SessaoDeJogo sessao;
    private final Runnable voltar;
    private final EstadoExploracao estado;
    private final CheckpointDaClareira checkpoint;
    private final Botao botaoVoltar;
    private final Botao botaoTitular;
    private final Botao botaoRemover;
    private final Botao botaoAdicionar;
    private final Botao botaoRevigorar;
    private final Botao botaoAvatar;
    private final Botao botaoSalvar;
    private final Botao botaoMochila;
    private final Botao botaoAmuletos;
    private final boolean servicosDaClareira;
    private final TelaExploracao exploracao;
    private PainelDePocoes painelDePocoes;
    private boolean focoNaReserva;
    private int ativoSelecionado;
    private int reservaSelecionada;
    private String mensagem = "";

    public TelaEquipe(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, EstadoExploracao estado, Runnable voltar) {
        this(gerenciador, sessao, estado, voltar, estado == null ? null : new CheckpointDaClareira(sessao));
    }

    public TelaEquipe(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, EstadoExploracao estado, Runnable voltar,
                      CheckpointDaClareira checkpoint) {
        this(gerenciador, sessao, estado, voltar, checkpoint, null);
    }

    public static TelaEquipe naExploracao(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao,
                                         EstadoExploracao estado, Runnable voltar, CheckpointDaClareira checkpoint,
                                         TelaExploracao exploracao) {
        return new TelaEquipe(gerenciador, sessao, estado, voltar, checkpoint, exploracao);
    }

    private TelaEquipe(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, EstadoExploracao estado, Runnable voltar,
                       CheckpointDaClareira checkpoint, TelaExploracao exploracao) {
        this.sessao = sessao;
        this.voltar = voltar;
        this.estado = estado;
        this.checkpoint = checkpoint;
        this.exploracao = exploracao;
        servicosDaClareira = exploracao == null;
        botaoVoltar = new Botao(35, 475, 132, 40, "Voltar", voltar);
        botaoTitular = new Botao(184, 475, 155, 40, "Tornar titular", this::tornarTitular);
        botaoRemover = new Botao(356, 475, 151, 40, "Remover", this::remover);
        botaoAdicionar = new Botao(541, 475, 171, 40, "Adicionar", this::adicionar);
        botaoRevigorar = new Botao(729, 475, 196, 40, "Revigorar equipe", this::revigorar);
        botaoAvatar = new Botao(570, 25, 189, 40, "Usar no mapa (V)", this::escolherAvatar);
        botaoSalvar = new Botao(407, 25, 146, 40, "Salvar jogo", this::salvar);
        botaoRevigorar.setHabilitado(servicosDaClareira);
        botaoSalvar.setHabilitado(servicosDaClareira);
        botaoMochila = new Botao(730, 426, 195, 34, "Mochila (M)", this::abrirMochila);
        botaoAmuletos = new Botao(541, 426, 173, 34, "Amuletos", () -> {
            var candidatos = focoNaReserva ? reserva() : ativos();
            if (candidatos.isEmpty()) {
                mensagem = "Escolha um aliado para equipar.";
            } else {
                Personagem aliado = candidatos.get(focoNaReserva ? reservaSelecionada : ativoSelecionado);
                gerenciador.trocarPara(new TelaAmuletos(sessao, aliado, () -> gerenciador.trocarPara(this), checkpoint));
            }
        });
    }

    private void abrirMochila() {
        if (estado != null) {
            painelDePocoes = new PainelDePocoes(sessao.inventario(), ativos(), null, false,
                    this::usarPocao, () -> painelDePocoes = null);
        }
    }

    private boolean usarPocao(Pocao pocao, Personagem alvo) {
        if (!ativos().contains(alvo)
                || !UsoDePocao.consumirRecuperacao(sessao.inventario(), pocao, alvo)) {
            return false;
        }
        painelDePocoes = null;
        mensagem = pocao.nome() + " usada em " + alvo.getNome() + ".";
        registrarAlteracao();
        return true;
    }

    private void salvar() {
        mensagem = checkpoint.salvar() ? "Jogo salvo." : "Falha ao salvar o jogo.";
    }

    private void escolherAvatar() {
        if (estado == null) {
            return;
        }
        var candidatos = focoNaReserva ? reserva() : ativos();
        if (candidatos.isEmpty()) {
            mensagem = "Selecione um personagem desbloqueado.";
            return;
        }
        var aliado = candidatos.get(focoNaReserva ? reservaSelecionada : ativoSelecionado);
        String anterior = estado.avatarId();
        if (estado.escolherAvatar(CatalogoDePersonagens.idDe(aliado), sessao.elenco())) {
            mensagem = aliado.getNome() + " é o personagem do mapa.";
            if (!anterior.equals(estado.avatarId())) {
                registrarAlteracao();
            }
        } else {
            mensagem = "Este personagem ainda não foi desbloqueado.";
        }
    }

    private void revigorar() {
        sessao.getEquipe().revigorarTodos();
        mensagem = "PV e usos dos golpes da equipe restaurados.";
    }

    private List<Personagem> ativos() {
        return sessao.getEquipe().getMembros();
    }

    private List<Personagem> reserva() {
        var ativos = ativos();
        var elenco = sessao.elenco();
        return elenco.idsDisponiveis().stream().map(id -> elenco.aliado(id).orElseThrow())
                .filter(personagem -> !ativos.contains(personagem)).toList();
    }

    private void tornarTitular() {
        if (focoNaReserva) {
            mensagem = "Selecione um aliado da equipe ativa.";
            return;
        }
        var anterior = sessao.getEquipe().getTitular();
        if (sessao.getEquipe().trocarTitular(ativoSelecionado)) {
            ativoSelecionado = 0;
            mensagem = sessao.getEquipe().getTitular().getNome() + " é o titular.";
            if (anterior != sessao.getEquipe().getTitular()) {
                registrarAlteracao();
            }
        } else {
            mensagem = "Escolha um aliado consciente.";
        }
    }

    private void remover() {
        Personagem selecionado = ativos().get(ativoSelecionado);
        if (sessao.removerDaEquipe(CatalogoDePersonagens.idDe(selecionado))) {
            mensagem = selecionado.getNome() + " foi para a reserva.";
            ativoSelecionado = Math.min(ativoSelecionado, ativos().size() - 1);
            registrarAlteracao();
        } else {
            mensagem = "Escolha outro titular antes de removê-lo.";
        }
    }

    private void adicionar() {
        var candidatos = reserva();
        if (candidatos.isEmpty()) {
            mensagem = "Nenhum aliado na reserva.";
            return;
        }
        var selecionado = candidatos.get(reservaSelecionada);
        if (sessao.incluirNaEquipe(CatalogoDePersonagens.idDe(selecionado))) {
            mensagem = selecionado.getNome() + " entrou na equipe.";
            ativoSelecionado = ativos().size() - 1;
            reservaSelecionada = Math.max(0, Math.min(reservaSelecionada, candidatos.size() - 2));
            registrarAlteracao();
        } else {
            mensagem = "As seis vagas estão ocupadas.";
        }
    }

    private void registrarAlteracao() {
        if (checkpoint != null && !checkpoint.salvar()) {
            mensagem = "Alteração aplicada. Falha ao salvar o jogo.";
        }
    }

    @Override
    public void atualizar() {}

    @Override
    public int largura() {
        return exploracao == null ? Tela.super.largura() : exploracao.largura();
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.setColor(new Color(27, 34, 31));
        g.fillRect(0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA);
        TemasDaInterface.moldura(g, 9, 9, ConfiguracoesUi.LARGURA - 18, ConfiguracoesUi.ALTURA - 18, 16);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        g.drawString("Equipe", ESQUERDA_ATIVOS, 49);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 17));
        g.drawString("Ativos  " + ativos().size() + " de " + Equipe.MAX_VAGAS, ESQUERDA_ATIVOS, 89);
        g.drawString("Reserva", ESQUERDA_RESERVA, 89);
        desenharAtivos(g);
        desenharReserva(g);
        desenharInstrucoes(g);
        botaoVoltar.desenhar(g);
        botaoTitular.desenhar(g);
        botaoRemover.desenhar(g);
        botaoAdicionar.desenhar(g);
        if (servicosDaClareira) {
            botaoRevigorar.desenhar(g);
        }
        if (estado != null) {
            botaoAvatar.desenhar(g);
            if (servicosDaClareira) {
                botaoSalvar.desenhar(g);
            }
            botaoMochila.desenhar(g);
            botaoAmuletos.desenhar(g);
            sessao.elenco().aliado(estado.avatarId()).ifPresent(avatar -> {
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                g.setColor(Color.WHITE);
                RepositorioDeRetratos.desenhar(g, avatar, ESQUERDA_ATIVOS, 55, 16);
                g.drawString("No mapa: " + avatar.getNome(), ESQUERDA_ATIVOS + 22, 69);
            });
        }
        if (painelDePocoes != null) {
            painelDePocoes.desenhar(g);
        }
        if (exploracao != null) {
            exploracao.desenharBarra(g, false);
        }
    }

    private void desenharInstrucoes(Graphics2D g) {
        int y = 426;
        int altura = 34;
        g.setColor(PAINEL);
        g.fillRoundRect(ESQUERDA_ATIVOS, y, LARGURA_ATIVOS, altura, 8, 8);
        if (!TemasDaInterface.moldura(g, ESQUERDA_ATIVOS, y, LARGURA_ATIVOS, altura, 9)) {
            g.setColor(new Color(108, 130, 117));
            g.drawRoundRect(ESQUERDA_ATIVOS, y, LARGURA_ATIVOS - 1, altura - 1, 8, 8);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        g.drawString(mensagem.isEmpty() ? "Setas selecionam  Enter confirma  Del remove  Esc volta" : mensagem,
                ESQUERDA_ATIVOS + 11, y + 21);
    }

    private void desenharAtivos(Graphics2D g) {
        var membros = ativos();
        for (int i = 0; i < Equipe.MAX_VAGAS; i++) {
            int y = TOPO_LISTAS + i * ALTURA_ATIVO;
            g.setColor(!focoNaReserva && i == ativoSelecionado ? SELECAO : PAINEL);
            g.fillRoundRect(ESQUERDA_ATIVOS, y, LARGURA_ATIVOS, ALTURA_ATIVO - 4, 8, 8);
            TemasDaInterface.moldura(g, ESQUERDA_ATIVOS, y, LARGURA_ATIVOS, ALTURA_ATIVO - 4, 6);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
            if (i < membros.size()) {
                Personagem membro = membros.get(i);
                RepositorioDeRetratos.desenhar(g, membro, ESQUERDA_ATIVOS + 9, y + 3, 38);
                g.drawString(membro.getNome(), ESQUERDA_ATIVOS + 55, y + 21);
                if (membro == sessao.getEquipe().getTitular()) {
                    g.drawString("Titular", ESQUERDA_ATIVOS + LARGURA_ATIVOS - 80, y + 19);
                }
                g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                g.drawString("PV " + membro.getPvAtual() + "/" + membro.getPvMaximo(), ESQUERDA_ATIVOS + 55, y + 39);
                g.drawString(membro.getXp() + " XP", 190, y + 39);
                desenharProgresso(g, membro, ESQUERDA_ATIVOS + LARGURA_ATIVOS - 12, y + 31, 203);
            } else {
                g.setColor(Color.LIGHT_GRAY);
                g.drawString("Vaga disponível", ESQUERDA_ATIVOS + 13, y + 26);
            }
        }
    }

    private void desenharReserva(Graphics2D g) {
        var candidatos = reserva();
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        if (candidatos.isEmpty()) {
            g.setColor(Color.LIGHT_GRAY);
            g.drawString("Nenhum aliado na reserva.", ESQUERDA_RESERVA + 12, TOPO_LISTAS + 18);
        }
        for (int i = 0; i < candidatos.size(); i++) {
            int y = TOPO_LISTAS + i * ALTURA_RESERVA;
            g.setColor(focoNaReserva && i == reservaSelecionada ? SELECAO : PAINEL);
            g.fillRoundRect(ESQUERDA_RESERVA, y, LARGURA_RESERVA, ALTURA_RESERVA - 2, 6, 6);
            TemasDaInterface.moldura(g, ESQUERDA_RESERVA, y, LARGURA_RESERVA, ALTURA_RESERVA - 2, 5);
            g.setColor(Color.WHITE);
            Personagem aliado = candidatos.get(i);
            RepositorioDeRetratos.desenhar(g, aliado, ESQUERDA_RESERVA + 9, y + 1, 23);
            g.drawString(aliado.getNome(), ESQUERDA_RESERVA + 39, y + 18);
            desenharProgresso(g, aliado, ESQUERDA_RESERVA + LARGURA_RESERVA - 10, y + 12, 104);
        }
        if (focoNaReserva && !candidatos.isEmpty()) {
            Personagem aliado = candidatos.get(reservaSelecionada);
            g.setColor(Color.WHITE);
            g.drawString("XP disponível para melhorias: " + aliado.getXp(), ESQUERDA_RESERVA + 12, 412);
        }
    }

    private static void desenharProgresso(Graphics2D g, Personagem aliado, int direita, int centroY, int larguraXp) {
        int xSlot = direita - TAMANHO_SLOT;
        BarraDeXp.desenhar(g, xSlot - larguraXp - 7, centroY - 8, larguraXp, 17, aliado.progressaoDeNivel());
        IdentificacaoDePersonagem.desenharSlot(g, aliado, xSlot, centroY - TAMANHO_SLOT / 2, TAMANHO_SLOT);
    }

    @Override
    public void aoClicar(int x, int y) {
        if (painelDePocoes != null) {
            painelDePocoes.aoClicar(x, y);
            return;
        }
        if (y >= TOPO_LISTAS && y < TOPO_LISTAS + Equipe.MAX_VAGAS * ALTURA_ATIVO
                && x >= ESQUERDA_ATIVOS && x < ESQUERDA_ATIVOS + LARGURA_ATIVOS) {
            int indice = (y - TOPO_LISTAS) / ALTURA_ATIVO;
            if (indice < ativos().size()) {
                ativoSelecionado = indice;
                focoNaReserva = false;
            }
        } else if (y >= TOPO_LISTAS && x >= ESQUERDA_RESERVA && x < ESQUERDA_RESERVA + LARGURA_RESERVA) {
            int indice = (y - TOPO_LISTAS) / ALTURA_RESERVA;
            if (indice < reserva().size()) {
                reservaSelecionada = indice;
                focoNaReserva = true;
            }
        }
        botaoVoltar.clicar(x, y);
        botaoTitular.clicar(x, y);
        botaoRemover.clicar(x, y);
        botaoAdicionar.clicar(x, y);
        botaoRevigorar.clicar(x, y);
        if (estado != null) {
            botaoAvatar.clicar(x, y);
            botaoSalvar.clicar(x, y);
            botaoMochila.clicar(x, y);
            botaoAmuletos.clicar(x, y);
        }
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        if (painelDePocoes != null) {
            painelDePocoes.aoMoverMouse(x, y);
            return;
        }
        botaoVoltar.atualizarHover(x, y);
        botaoTitular.atualizarHover(x, y);
        botaoRemover.atualizarHover(x, y);
        botaoAdicionar.atualizarHover(x, y);
        botaoRevigorar.atualizarHover(x, y);
        botaoAvatar.atualizarHover(x, y);
        botaoSalvar.atualizarHover(x, y);
        botaoMochila.atualizarHover(x, y);
        botaoAmuletos.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (painelDePocoes != null) {
            painelDePocoes.aoPressionarTecla(codigo);
            return;
        }
        switch (codigo) {
            case KeyEvent.VK_LEFT -> focoNaReserva = false;
            case KeyEvent.VK_RIGHT -> focoNaReserva = true;
            case KeyEvent.VK_UP -> moverSelecao(-1);
            case KeyEvent.VK_DOWN -> moverSelecao(1);
            case KeyEvent.VK_ENTER -> {
                if (focoNaReserva) {
                    adicionar();
                } else {
                    tornarTitular();
                }
            }
            case KeyEvent.VK_DELETE -> {
                if (!focoNaReserva) {
                    remover();
                }
            }
            case KeyEvent.VK_ESCAPE -> voltar.run();
            case KeyEvent.VK_V -> escolherAvatar();
            case KeyEvent.VK_M -> abrirMochila();
            default -> { }
        }
    }

    private void moverSelecao(int passo) {
        if (focoNaReserva) {
            reservaSelecionada = Math.max(0, Math.min(reservaSelecionada + passo, reserva().size() - 1));
        } else {
            ativoSelecionado = Math.max(0, Math.min(ativoSelecionado + passo, ativos().size() - 1));
        }
    }
}
