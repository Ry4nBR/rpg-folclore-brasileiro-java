package br.folclore.ui.telas;

import br.folclore.exploracao.CatalogoDeMapas;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.Roteiro;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Files;

public class TelaInicial implements Tela {

    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/menu_iniciar.png");
    private final GerenciadorDeTelas gerenciador;
    private final Path arquivoSave;
    private final Botao botaoNovoJogo;
    private final Botao botaoContinuar;
    private final Botao botaoConfiguracoes;
    private final Botao botaoSair;
    private int indiceSelecionado;
    private String mensagemNotificacao;
    private long mensagemExpiraEm;

    public TelaInicial(GerenciadorDeTelas gerenciador) {
        this(gerenciador, Path.of(GerenciadorDeSave.ARQUIVO));
    }

    public TelaInicial(GerenciadorDeTelas gerenciador, Path arquivoSave) {
        this(gerenciador, arquivoSave, () -> System.exit(0));
    }

    TelaInicial(GerenciadorDeTelas gerenciador, Path arquivoSave, Runnable sair) {
        this.gerenciador = gerenciador;
        this.arquivoSave = arquivoSave;
        botaoNovoJogo = new Botao(380, 250, 200, 50, "Novo Jogo",
                () -> gerenciador.trocarPara(new TelaDialogo(
                        gerenciador,
                        this,
                        Roteiro.introducao(),
                        () -> gerenciador.trocarPara(new TelaSelecaoPersonagem(
                                this::iniciarNovoJogo, this::voltarAoMenu)), this::voltarAoMenu)));
        botaoContinuar = new Botao(380, 315, 200, 50, "Continuar",
                this::continuarJogo);
        botaoContinuar.setHabilitado(Files.exists(arquivoSave));
        botaoConfiguracoes = new Botao(380, 380, 200, 50, "Configurações", () ->
                gerenciador.trocarPara(new TelaConfiguracoes(TemasDaInterface.global(), () -> gerenciador.trocarPara(this))));
        botaoSair = new Botao(380, 445, 200, 50, "Sair (Esc)", sair);
    }

    @Override
    public void atualizar() {
        if (mensagemNotificacao != null && System.currentTimeMillis() >= mensagemExpiraEm) {
            mensagemNotificacao = null;
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 40));
        String titulo = "RPG do Folclore Brasileiro";
        FontMetrics metricas = g.getFontMetrics();
        int x = (ConfiguracoesUi.LARGURA - metricas.stringWidth(titulo)) / 2;
        g.setColor(Color.WHITE);
        g.drawString(titulo, x, 180);
        botaoNovoJogo.desenhar(g);
        botaoContinuar.desenhar(g);
        botaoConfiguracoes.desenhar(g);
        botaoSair.desenhar(g);
        if (mensagemNotificacao != null) {
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
            FontMetrics metricasMensagem = g.getFontMetrics();
            g.setColor(Color.WHITE);
            g.drawString(mensagemNotificacao,
                    (ConfiguracoesUi.LARGURA - metricasMensagem.stringWidth(mensagemNotificacao)) / 2, 520);
        }
    }

    @Override
    public void aoClicar(int x, int y) {
        botaoNovoJogo.clicar(x, y);
        botaoContinuar.clicar(x, y);
        botaoConfiguracoes.clicar(x, y);
        botaoSair.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoNovoJogo.atualizarHover(x, y);
        botaoContinuar.atualizarHover(x, y);
        botaoConfiguracoes.atualizarHover(x, y);
        botaoSair.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        if (codigo == KeyEvent.VK_ESCAPE) {
            botaoSair.clicar(480, 470);
            return;
        } else if (codigo == KeyEvent.VK_UP) {
            indiceSelecionado = (indiceSelecionado + 3) % 4;
        } else if (codigo == KeyEvent.VK_DOWN) {
            indiceSelecionado = (indiceSelecionado + 1) % 4;
        } else if (codigo == KeyEvent.VK_ENTER) {
            switch (indiceSelecionado) {
                case 0 -> botaoNovoJogo.clicar(480, 275);
                case 1 -> botaoContinuar.clicar(480, 340);
                case 2 -> botaoConfiguracoes.clicar(480, 405);
                case 3 -> botaoSair.clicar(480, 470);
                default -> {
                }
            }
        }

        botaoNovoJogo.atualizarHover(480, indiceSelecionado == 0 ? 275 : -1);
        botaoContinuar.atualizarHover(480, indiceSelecionado == 1 ? 340 : -1);
        botaoConfiguracoes.atualizarHover(480, indiceSelecionado == 2 ? 405 : -1);
        botaoSair.atualizarHover(480, indiceSelecionado == 3 ? 470 : -1);
    }

    private void continuarJogo() {
        var dados = GerenciadorDeSave.carregar(arquivoSave);
        if (dados.isEmpty()) {
            exibirErroDeCarregamento();
            return;
        }

        try {
            entrarNaClareira(SessaoDeJogo.restaurar(dados.get()));
        } catch (IllegalArgumentException e) {
            exibirErroDeCarregamento();
        }
    }

    private void iniciarNovoJogo(Personagem personagem) {
        try {
            entrarNaClareira(new SessaoDeJogo(new Equipe(personagem)));
        } catch (IllegalArgumentException e) {
            notificar("Não foi possível iniciar a exploração.");
            gerenciador.trocarPara(this);
        }
    }

    private void entrarNaClareira(SessaoDeJogo sessao) {
        CatalogoDeMapas catalogo = new CatalogoDeMapas();
        catalogo.validarParaExploracao();
        EstadoExploracao estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), sessao.avatarId());
        CheckpointDaClareira checkpoint = new CheckpointDaClareira(sessao, arquivoSave);
        TelaExploracao tela = new TelaExploracao(catalogo, sessao, estado, gerenciador, checkpoint, this::voltarAoMenu);
        tela.registrarEntradaNaClareira();
        gerenciador.trocarPara(tela);
    }

    private void voltarAoMenu() {
        botaoContinuar.setHabilitado(Files.exists(arquivoSave));
        indiceSelecionado = 0;
        gerenciador.trocarPara(this);
    }

    private void exibirErroDeCarregamento() {
        notificar("Não foi possível carregar o jogo salvo.");
    }

    private void notificar(String mensagem) {
        mensagemNotificacao = mensagem;
        mensagemExpiraEm = System.currentTimeMillis() + 3000;
    }
}
