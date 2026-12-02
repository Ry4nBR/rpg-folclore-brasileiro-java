package br.folclore.ui.telas;

import br.folclore.batalha.Batalha;
import br.folclore.batalha.ResultadoBatalha;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.Roteiro;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class TelaGinasio implements Tela {
    private final GerenciadorDeTelas gerenciador;
    private final SessaoDeJogo sessao;
    private final int indiceGinasio;
    private final BufferedImage fundo;
    private final Botao botaoDesafiar;
    private final Botao botaoSpawnMedico;

    public TelaGinasio(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, int indiceGinasio) {
        this.gerenciador = gerenciador;
        this.sessao = sessao;
        this.indiceGinasio = indiceGinasio;
        fundo = indiceGinasio == 0
                ? CarregadorDeImagens.carregar("/fundos/ginasio_fogo.png")
                : indiceGinasio == 1
                        ? CarregadorDeImagens.carregar("/fundos/ginasio_planta.png")
                        : indiceGinasio == 2
                                ? CarregadorDeImagens.carregar("/mapas/arena_agua.png")
                                : null;
        String rotuloDesafio = sessao.getEncontrosVencidos() == 2
                ? "Enfrentar o Chefe"
                : "Desafiar";
        botaoDesafiar = new Botao(380, 400, 200, 50, rotuloDesafio, this::desafiar);
        botaoSpawnMedico = new Botao(40, 460, 200, 40, "Spawn Médico",
                this::voltarAoSpawnMedico);
    }

    @Override
    public void atualizar() {
    }

    @Override
    public void desenhar(Graphics2D g) {
        if (fundo != null) {
            int altura = ConfiguracoesUi.ALTURA;
            int largura = fundo.getWidth() * altura / fundo.getHeight();
            int esquerda = (ConfiguracoesUi.LARGURA - largura) / 2;
            g.drawImage(fundo, esquerda, 0, largura, altura, null);
        }
        if (sessao.getGinasioAtual() != null) {
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 36));
            g.setColor(Color.WHITE);
            String nome = sessao.getGinasioAtual().getNome();
            FontMetrics metricas = g.getFontMetrics();
            g.drawString(nome, (960 - metricas.stringWidth(nome)) / 2, 70);

            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
            String progresso = "Desafio " + (sessao.getEncontrosVencidos() + 1) + " de 3";
            metricas = g.getFontMetrics();
            g.drawString(progresso, (960 - metricas.stringWidth(progresso)) / 2, 105);
        }
        botaoDesafiar.desenhar(g);
        botaoSpawnMedico.desenhar(g);
    }

    @Override
    public void aoClicar(int x, int y) {
        botaoDesafiar.clicar(x, y);
        botaoSpawnMedico.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoDesafiar.atualizarHover(x, y);
        botaoSpawnMedico.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
    }

    private void desafiar() {
        Personagem proximoEncontro = sessao.getProximoEncontro();
        if (proximoEncontro == null) {
            return;
        }
        Runnable iniciarBatalha = () -> {
            Batalha batalha = new Batalha(sessao.getEquipe().getTitular(), proximoEncontro);
            gerenciador.trocarPara(new TelaBatalha(gerenciador, batalha,
                    resultado -> processarResultado(batalha, resultado)));
        };
        if (proximoEncontro.ehChefe()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, this,
                    Roteiro.preGinasio(indiceGinasio), iniciarBatalha));
        } else {
            iniciarBatalha.run();
        }
    }

    private void voltarAoSpawnMedico() {
        gerenciador.trocarPara(new TelaSpawnMedico(gerenciador, sessao));
    }

    private void processarResultado(Batalha batalha, ResultadoBatalha resultado) {
        if (resultado == ResultadoBatalha.VITORIA) {
            gerenciador.trocarPara(new TelaVitoria(gerenciador, batalha, this::continuarAposVitoria));
        } else if (resultado == ResultadoBatalha.FUGA) {
            gerenciador.trocarPara(new TelaGinasio(gerenciador, sessao, indiceGinasio));
        } else if (resultado == ResultadoBatalha.DERROTA) {
            sessao.registrarDerrota();
            gerenciador.trocarPara(new TelaDerrota(gerenciador,
                    () -> gerenciador.trocarPara(new TelaSpawnMedico(gerenciador, sessao))));
        }
    }

    private void continuarAposVitoria() {
        boolean ginasioVencido = sessao.registrarVitoriaNoEncontro();
        if (ginasioVencido) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, this,
                    Roteiro.aposGinasio(indiceGinasio), this::aposDialogoDeGinasio));
        } else {
            gerenciador.trocarPara(new TelaGinasio(gerenciador, sessao, indiceGinasio));
        }
    }

    private void aposDialogoDeGinasio() {
        if (sessao.jogoConcluido()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, this, Roteiro.desfecho(),
                    () -> gerenciador.trocarPara(new TelaCreditos(gerenciador))));
        } else {
            gerenciador.trocarPara(new TelaSpawnMedico(gerenciador, sessao));
        }
    }
}
