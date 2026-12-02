package br.folclore.ui.telas;

import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.modelo.Atributo;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.BarraDeXp;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class TelaMelhoriaDeAtributos implements Tela {
    private final SessaoDeJogo sessao;
    private final BufferedImage fundo;
    private final Botao botaoPv;
    private final Botao botaoAtaque;
    private final Botao botaoDefesa;
    private final Botao botaoVelocidade;
    private final Botao botaoVoltar;
    private final Botao botaoAnterior;
    private final Botao botaoProximo;
    private final Botao botaoFonte;
    private boolean usarPonto;
    private int selecionado;
    private final Runnable voltar;
    private final CheckpointDaClareira checkpoint;
    private String mensagemNotificacao;

    public TelaMelhoriaDeAtributos(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao) {
        this(sessao, () -> gerenciador.trocarPara(new TelaSpawnMedico(gerenciador, sessao)),
                "/fundos/spawn_medico.png", null);
    }

    public TelaMelhoriaDeAtributos(SessaoDeJogo sessao, Runnable voltar) {
        this(sessao, voltar, null);
    }

    public TelaMelhoriaDeAtributos(SessaoDeJogo sessao, Runnable voltar, CheckpointDaClareira checkpoint) {
        this(sessao, voltar, "/fundos/menu_clareira.png", checkpoint);
    }

    private TelaMelhoriaDeAtributos(SessaoDeJogo sessao, Runnable voltar, String imagem,
                                    CheckpointDaClareira checkpoint) {
        this.sessao = sessao;
        this.voltar = voltar;
        this.checkpoint = checkpoint;
        selecionado = sessao.getEquipe().getMembros().indexOf(sessao.getEquipe().getTitular());
        fundo = CarregadorDeImagens.carregar(imagem);
        botaoPv = new Botao(600, 185, 180, 40, "+ PV", () -> melhorar(Atributo.PV, "PV"));
        botaoAtaque = new Botao(600, 235, 180, 40, "+ Ataque", () -> melhorar(Atributo.ATAQUE, "Ataque"));
        botaoDefesa = new Botao(600, 285, 180, 40, "+ Defesa", () -> melhorar(Atributo.DEFESA, "Defesa"));
        botaoVelocidade = new Botao(600, 335, 180, 40, "+ Velocidade",
                () -> melhorar(Atributo.VELOCIDADE, "Velocidade"));
        botaoVoltar = new Botao(380, 465, 200, 45, "Voltar", voltar);
        botaoAnterior = new Botao(550, 85, 108, 34, "Anterior", () -> selecionar(-1));
        botaoProximo = new Botao(669, 85, 111, 34, "Próximo", () -> selecionar(1));
        botaoFonte = new Botao(525, 132, 255, 34, "Alternar XP / ponto (P)", this::alternarFonte);
        atualizar();
    }

    @Override
    public void atualizar() {
        boolean podeMelhorar = usarPonto ? sessao.pontosDeStatus() > 0 : aliado().podeMelhorar();
        botaoPv.setHabilitado(podeMelhorar);
        botaoAtaque.setHabilitado(podeMelhorar);
        botaoDefesa.setHabilitado(podeMelhorar);
        botaoVelocidade.setHabilitado(podeMelhorar);
        boolean temEscolha = sessao.getEquipe().getMembros().size() > 1;
        botaoAnterior.setHabilitado(temEscolha);
        botaoProximo.setHabilitado(temEscolha);
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(fundo, 0, 0, 960, 540, null);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, 960, 540);

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        g.setColor(Color.WHITE);
        String titulo = "Evoluir status";
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(titulo, (960 - metricas.stringWidth(titulo)) / 2, 60);

        Personagem selecionado = aliado();
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        g.drawString(selecionado.getNome(), 80, 110);
        g.drawString("XP disponível: " + selecionado.getXp() + " (custo "
                + Personagem.CUSTO_MELHORIA_XP + ")", 80, 145);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        g.drawString("Pontos de status: " + sessao.pontosDeStatus() + "   Usando: " + (usarPonto ? "ponto" : "XP"),
                80, 173);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        g.drawString("PV máximo: " + selecionado.getPvMaximo(), 80, 215);
        g.drawString("Ataque: " + selecionado.getAtaque(), 80, 265);
        g.drawString("Defesa: " + selecionado.getDefesa(), 80, 315);
        g.drawString("Velocidade: " + selecionado.getVelocidade(), 80, 365);
        BarraDeXp.desenhar(g, 80, 384, 465, 23, selecionado.progressaoDeNivel());
        botaoAnterior.desenhar(g);
        botaoProximo.desenhar(g);
        botaoFonte.desenhar(g);
        botaoPv.desenhar(g);
        botaoAtaque.desenhar(g);
        botaoDefesa.desenhar(g);
        botaoVelocidade.desenhar(g);
        botaoVoltar.desenhar(g);
        if (mensagemNotificacao != null) {
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
            g.setColor(Color.WHITE);
            g.drawString(mensagemNotificacao, 80, 435);
        }
    }

    @Override
    public void aoClicar(int x, int y) {
        botaoAnterior.clicar(x, y);
        botaoProximo.clicar(x, y);
        botaoFonte.clicar(x, y);
        botaoPv.clicar(x, y);
        botaoAtaque.clicar(x, y);
        botaoDefesa.clicar(x, y);
        botaoVelocidade.clicar(x, y);
        botaoVoltar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoAnterior.atualizarHover(x, y);
        botaoProximo.atualizarHover(x, y);
        botaoFonte.atualizarHover(x, y);
        botaoPv.atualizarHover(x, y);
        botaoAtaque.atualizarHover(x, y);
        botaoDefesa.atualizarHover(x, y);
        botaoVelocidade.atualizarHover(x, y);
        botaoVoltar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_ESCAPE -> voltar.run();
            case KeyEvent.VK_LEFT -> selecionar(-1);
            case KeyEvent.VK_RIGHT -> selecionar(1);
            case KeyEvent.VK_P -> alternarFonte();
            default -> { }
        }
    }

    private Personagem aliado() {
        return sessao.getEquipe().getMembros().get(selecionado);
    }

    private void selecionar(int deslocamento) {
        selecionado = Math.floorMod(selecionado + deslocamento, sessao.getEquipe().getMembros().size());
        mensagemNotificacao = null;
        atualizar();
    }

    private void melhorar(Atributo atributo, String rotulo) {
        boolean melhorou = usarPonto ? sessao.gastarPontoDeStatus(aliado(), atributo)
                : aliado().melhorarAtributo(atributo);
        mensagemNotificacao = melhorou ? rotulo + " aumentou!"
                : (usarPonto ? "Pontos de status insuficientes." : "XP insuficiente.");
        if (melhorou && checkpoint != null && !checkpoint.salvar()) {
            mensagemNotificacao = "Melhoria aplicada. Falha ao salvar o jogo.";
        }
        atualizar();
    }

    private void alternarFonte() {
        usarPonto = !usarPonto;
        mensagemNotificacao = null;
        atualizar();
    }
}
