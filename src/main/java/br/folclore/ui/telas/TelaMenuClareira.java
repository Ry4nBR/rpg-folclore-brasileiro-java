package br.folclore.ui.telas;

import br.folclore.exploracao.EstadoExploracao;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.FalaDaCuca;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

public final class TelaMenuClareira implements Tela {
    private static final int LARGURA_BOTAO = 290;
    private static final int ALTURA_BOTAO = 35;
    private static final int TOPO = 69;
    private static final int INTERVALO = 40;
    private static final Opcao[] OPCOES = Opcao.values();
    private final BufferedImage fundo = CarregadorDeImagens.carregar("/fundos/menu_clareira.png");
    private final Map<Opcao, Runnable> acoes = new EnumMap<>(Opcao.class);
    private int selecao;
    private final FalaDaCuca fala = new FalaDaCuca(OPCOES[0].explicacao);

    public enum Opcao {
        EQUIPE("Alterar equipe", "Vamos reunir seus companheiros? Aqui você escolhe quem vai na equipe, "
                + "quem descansa na reserva e quem caminha pelo mapa."),
        STATUS("Evoluir status", "Cada passo fortalece você, meu bem. Use seus pontos de status "
                + "para melhorar os atributos dos seus companheiros."),
        LOJA("Comprar", "Preparei poções e amuletos para a jornada. Aqui você pode consultar os preços "
                + "e comprar o que precisar com suas moedas."),
        DIFICULDADE("Dificuldade das arenas", "Não precisa ter pressa. Escolha a dificuldade de cada arena "
                + "para enfrentar desafios no seu ritmo."),
        CURAR("Curar ferimentos", "Deixe que eu cuide de vocês. Vou restaurar toda a vida de cada integrante "
                + "da sua equipe, até de quem caiu em batalha. Não custa moedas."),
        PODERES("Poderes", "Aqui você pode consultar os poderes do titular e equipar os golpes já liberados."),
        VOLTAR("Voltar", "Siga com cuidado, meu bem. Esta porta estará sempre aberta "
                + "quando você precisar descansar ou conversar.");

        private final String rotulo;
        private final String explicacao;

        Opcao(String rotulo, String explicacao) {
            this.rotulo = rotulo;
            this.explicacao = explicacao;
        }
    }

    public TelaMenuClareira(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, EstadoExploracao estado,
                            Runnable voltar, CheckpointDaClareira checkpoint) {
        ligar(Opcao.VOLTAR, voltar);
        ligar(Opcao.EQUIPE, () -> gerenciador.trocarPara(new TelaEquipe(gerenciador, sessao, estado,
                () -> gerenciador.trocarPara(this), checkpoint)));
        ligar(Opcao.STATUS, () -> gerenciador.trocarPara(new TelaMelhoriaDeAtributos(sessao,
                () -> gerenciador.trocarPara(this), checkpoint)));
        ligar(Opcao.DIFICULDADE, () -> gerenciador.trocarPara(new TelaDificuldades(sessao,
                () -> gerenciador.trocarPara(this), checkpoint)));
        ligar(Opcao.LOJA, () -> gerenciador.trocarPara(new TelaLojaDaCuca(sessao,
                () -> gerenciador.trocarPara(this), checkpoint)));
        ligar(Opcao.PODERES, () -> gerenciador.trocarPara(new TelaPoderes(sessao,
                () -> gerenciador.trocarPara(this), checkpoint)));
        ligar(Opcao.CURAR, () -> {
            sessao.getEquipe().getMembros().forEach(br.folclore.modelo.Personagem::restaurarVidaTotal);
            boolean salvo = checkpoint.salvar();
            fala.dizer("Prontinho, meu bem. Todos da sua equipe estão com a vida completa! "
                    + "Respirem fundo e sigam juntos."
                    + (salvo ? "" : " O progresso não pôde ser salvo. Tente salvar novamente antes de sair."));
        });
    }

    public void ligar(Opcao opcao, Runnable acao) {
        acoes.put(opcao, acao);
    }

    @Override
    public void atualizar() {}

    @Override
    public void desenhar(Graphics2D g) {
        Graphics2D contexto = (Graphics2D) g.create();
        try {
            contexto.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            contexto.drawImage(fundo, 0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
            TemasDaInterface.moldura(contexto, 8, 8, ConfiguracoesUi.LARGURA - 16, ConfiguracoesUi.ALTURA - 16, 17);
            contexto.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
            for (Opcao opcao : OPCOES) {
                desenharOpcao(contexto, opcao);
            }
            fala.desenhar(contexto);
        } finally {
            contexto.dispose();
        }
    }

    private void desenharOpcao(Graphics2D g, Opcao opcao) {
        Rectangle area = area(opcao.ordinal());
        boolean foco = selecao == opcao.ordinal();
        g.setColor(foco ? new Color(78, 58, 30, 247) : new Color(37, 29, 24, 236));
        g.fillRoundRect(area.x, area.y, area.width, area.height, 13, 13);
        g.setStroke(new BasicStroke(foco ? 2.5f : 1.5f));
        g.setColor(foco ? new Color(252, 209, 122) : new Color(167, 120, 70));
        if (!TemasDaInterface.moldura(g, area.x, area.y, area.width, area.height, 11)) {
            g.drawRoundRect(area.x, area.y, area.width, area.height, 13, 13);
        }
        g.setColor(acoes.containsKey(opcao) ? new Color(255, 246, 225) : new Color(221, 206, 183));
        var metricas = g.getFontMetrics();
        int x = area.x + (area.width - metricas.stringWidth(opcao.rotulo)) / 2;
        int y = area.y + (area.height - metricas.getHeight()) / 2 + metricas.getAscent();
        g.drawString(opcao.rotulo, x, y);
    }

    private static Rectangle area(int indice) {
        return new Rectangle((ConfiguracoesUi.LARGURA - LARGURA_BOTAO) / 2,
                TOPO + indice * INTERVALO, LARGURA_BOTAO, ALTURA_BOTAO);
    }

    @Override
    public void aoClicar(int x, int y) {
        for (int indice = 0; indice < OPCOES.length; indice++) {
            if (area(indice).contains(x, y)) {
                selecionar(indice);
                acionar(OPCOES[indice]);
                return;
            }
        }
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        for (int indice = 0; indice < OPCOES.length; indice++) {
            if (area(indice).contains(x, y)) {
                selecionar(indice);
                return;
            }
        }
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_UP -> selecionar(Math.floorMod(selecao - 1, OPCOES.length));
            case KeyEvent.VK_DOWN -> selecionar((selecao + 1) % OPCOES.length);
            case KeyEvent.VK_ENTER -> acionar(OPCOES[selecao]);
            case KeyEvent.VK_ESCAPE -> acionar(Opcao.VOLTAR);
            default -> { }
        }
    }

    private void selecionar(int indice) {
        if (selecao != indice) {
            selecao = indice;
            fala.dizer(OPCOES[indice].explicacao);
        }
    }

    private void acionar(Opcao opcao) {
        Runnable acao = acoes.get(opcao);
        if (acao != null) {
            acao.run();
        }
    }

    @Override
    public boolean aceitaRepeticaoDeTecla() {
        return false;
    }
}
