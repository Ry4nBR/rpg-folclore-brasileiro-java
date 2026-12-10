package br.folclore.ui.telas;

import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.itens.Amuleto;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.componentes.Botao;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.IdentificacaoDePersonagem;
import br.folclore.ui.componentes.RepositorioDeIconesDeItens;
import br.folclore.ui.temas.TemasDaInterface;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

public final class TelaAmuletos implements Tela {
    private static final int TOPO = 151;
    private static final int INTERVALO = 45;
    private final SessaoDeJogo sessao;
    private final Personagem aliado;
    private final List<Amuleto> opcoes;
    private final Runnable voltar;
    private final CheckpointDaClareira checkpoint;
    private final Botao botaoVoltar;
    private final Botao botaoEquipar;
    private final Botao botaoRetirar;
    private int selecionado;
    private String mensagem = "";

    public TelaAmuletos(SessaoDeJogo sessao, Personagem aliado, Runnable voltar, CheckpointDaClareira checkpoint) {
        this.sessao = sessao;
        this.aliado = aliado;
        this.voltar = voltar;
        this.checkpoint = checkpoint;
        opcoes = sessao.amuletosDisponiveis();
        botaoVoltar = new Botao(84, 446, 169, 41, "Voltar (Esc)", voltar);
        botaoEquipar = new Botao(479, 446, 203, 41, "Equipar (Enter)", this::equipar);
        botaoRetirar = new Botao(697, 446, 179, 41, "Retirar (Del)", this::retirar);
    }

    private void equipar() {
        Amuleto item = opcoes.get(selecionado);
        if (sessao.equiparAmuleto(CatalogoDePersonagens.idDe(aliado), item.id())) {
            mensagem = item.nome() + " equipado.";
            salvar();
        } else {
            mensagem = "Esse amuleto já está equipado ou indisponível.";
        }
    }

    private void retirar() {
        if (sessao.retirarAmuleto(CatalogoDePersonagens.idDe(aliado))) {
            mensagem = "Amuleto devolvido à mochila.";
            salvar();
        } else {
            mensagem = "Não foi possível retirar o amuleto.";
        }
    }

    private void salvar() {
        if (checkpoint != null && !checkpoint.salvar()) {
            mensagem = "Equipamento alterado. Falha ao salvar.";
        }
    }

    @Override
    public void atualizar() {}

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(CarregadorDeImagens.carregar("/fundos/menu_clareira.png"),
                0, 0, ConfiguracoesUi.LARGURA, ConfiguracoesUi.ALTURA, null);
        g.setColor(new Color(26, 24, 22, 244));
        g.fillRoundRect(61, 38, 838, 475, 20, 20);
        TemasDaInterface.moldura(g, 61, 38, 838, 475, 20);
        g.setColor(new Color(255, 236, 192));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 27));
        IdentificacaoDePersonagem.desenhar(g, aliado, "Amuletos de ", "", 84, 83, 35);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        g.drawString("Equipado: " + aliado.amuletoEquipado().map(Amuleto::nome).orElse("slot vazio"), 84, 116);
        for (int i = 0; i < opcoes.size(); i++) {
            Amuleto item = opcoes.get(i);
            int y = TOPO + i * INTERVALO;
            g.setColor(i == selecionado ? new Color(115, 85, 47) : new Color(58, 47, 41));
            g.fillRoundRect(84, y, 371, 39, 8, 8);
            TemasDaInterface.moldura(g, 84, y, 371, 39, 6);
            g.setColor(Color.WHITE);
            RepositorioDeIconesDeItens.desenhar(g, item.id(), 93, y + 2, 35);
            g.drawString(item.nome(), 138, y + 25);
            g.drawString("×" + sessao.inventario().quantidade(item.id()), 397, y + 25);
        }
        g.setColor(Color.WHITE);
        desenharDescricao(g, opcoes.get(selecionado).descricao());
        g.drawString(mensagem, 84, 414);
        botaoVoltar.desenhar(g);
        botaoEquipar.desenhar(g);
        botaoRetirar.desenhar(g);
    }

    private static void desenharDescricao(Graphics2D g, String descricao) {
        String linha = "";
        int y = 178;
        for (String palavra : descricao.split(" ")) {
            String candidata = linha.isEmpty() ? palavra : linha + " " + palavra;
            if (g.getFontMetrics().stringWidth(candidata) > 373) {
                g.drawString(linha, 479, y);
                y += 25;
                linha = palavra;
            } else {
                linha = candidata;
            }
        }
        g.drawString(linha, 479, y);
    }

    @Override
    public void aoClicar(int x, int y) {
        if (x >= 84 && x < 455 && y >= TOPO && y < TOPO + INTERVALO * opcoes.size()) {
            selecionar((y - TOPO) / INTERVALO);
        }
        botaoVoltar.clicar(x, y);
        botaoEquipar.clicar(x, y);
        botaoRetirar.clicar(x, y);
    }

    @Override
    public void aoMoverMouse(int x, int y) {
        botaoVoltar.atualizarHover(x, y);
        botaoEquipar.atualizarHover(x, y);
        botaoRetirar.atualizarHover(x, y);
    }

    @Override
    public void aoPressionarTecla(int codigo) {
        switch (codigo) {
            case KeyEvent.VK_UP -> selecionar(selecionado - 1);
            case KeyEvent.VK_DOWN -> selecionar(selecionado + 1);
            case KeyEvent.VK_ENTER -> equipar();
            case KeyEvent.VK_DELETE -> retirar();
            case KeyEvent.VK_ESCAPE -> voltar.run();
            default -> { }
        }
    }

    private void selecionar(int indice) {
        selecionado = Math.floorMod(indice, opcoes.size());
        mensagem = "";
    }
}
