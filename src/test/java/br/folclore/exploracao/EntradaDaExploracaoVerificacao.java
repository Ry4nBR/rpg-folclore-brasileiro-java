package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.modelo.NegrinhoDoPastoreio;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.telas.TelaExploracao;
import java.awt.event.KeyEvent;

public final class EntradaDaExploracaoVerificacao {
    public static void main(String[] args) {
        var entrada = new EntradaDeExploracao();
        int[] letras = {KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_W};
        int[] setas = {KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_UP};
        for (Direcao direcao : Direcao.cardinais()) {
            int indice = direcao.ordinal();
            entrada.pressionar(letras[indice]);
            entrada.pressionar(setas[indice]);
            entrada.soltar(letras[indice]);
            conferir(entrada.direcaoAtiva() == direcao, "Teclas equivalentes de " + direcao);
            entrada.soltar(setas[indice]);
            conferir(entrada.direcaoAtiva() == null, "Soltar teclas");
        }

        entrada.pressionar(KeyEvent.VK_SHIFT);
        conferir(entrada.correndo() && entrada.direcaoAtiva() == null, "Shift prepara corrida sem mover sozinho");
        entrada.soltar(KeyEvent.VK_SHIFT);
        conferir(!entrada.correndo(), "Soltar Shift encerra corrida");
        entrada.pressionar(KeyEvent.VK_SHIFT);
        entrada.suspender();
        entrada.pressionar(KeyEvent.VK_SHIFT);
        conferir(!entrada.correndo(), "Modal exige soltar Shift antes de correr novamente");
        entrada.soltar(KeyEvent.VK_SHIFT);
        entrada.pressionar(KeyEvent.VK_SHIFT);
        conferir(entrada.correndo(), "Nova pressao de Shift permite corrida");
        entrada.limpar();
        conferir(!entrada.correndo(), "Perder foco limpa Shift");
        var catalogo = new CatalogoDeMapas();
        var mapa = catalogo.obter("clareira_inicial");
        var estado = new EstadoExploracao(mapa, "saci");
        var movimento = new MovimentoDoAvatar(estado, catalogo.colisao(mapa.id()));
        for (Direcao direcao : Direcao.cardinais()) {
            estado.atualizarPose(456, 504, Direcao.NORTE);
            movimento.atualizar(direcao, .025);
            double dx = estado.x() - 456;
            double dy = estado.y() - 504;
            conferir(switch (direcao) {
                case SUL -> dx == 0 && dy > 0;
                case NORTE -> dx == 0 && dy < 0;
                case LESTE -> dx > 0 && dy == 0;
                case OESTE -> dx < 0 && dy == 0;
                default -> false;
            }, "Eixo e sinal para " + direcao);
        }

        estado.atualizarPose(456, 504, Direcao.NORTE);
        var gerenciador = new GerenciadorDeTelas();
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var tela = new TelaExploracao(catalogo, sessao, estado);
        gerenciador.trocarPara(tela);
        gerenciador.aoPressionarTecla(KeyEvent.VK_W);
        gerenciador.aoPressionarTecla(KeyEvent.VK_D);
        gerenciador.aoPressionarTecla(KeyEvent.VK_W);
        gerenciador.atualizar();
        conferir(estado.direcao() == Direcao.LESTE && estado.y() == 504, "Repetição não muda prioridade");
        double x = estado.x();
        tela.mostrarConfirmacao("Arena de Fogo", sim -> {});
        gerenciador.aoPressionarTecla(KeyEvent.VK_A);
        gerenciador.atualizar();
        conferir(estado.x() == x, "Modal congela movimento");
        gerenciador.aoPressionarTecla(KeyEvent.VK_ESCAPE);
        gerenciador.aoPressionarTecla(KeyEvent.VK_D);
        gerenciador.atualizar();
        conferir(estado.x() == x, "Tecla antiga fica bloqueada ao fechar");
        gerenciador.aoPerderFoco();
        gerenciador.atualizar();
        conferir(estado.x() == x, "Perder foco encerra avanço");
        gerenciador.aoPressionarTecla(KeyEvent.VK_D);
        gerenciador.atualizar();
        conferir(estado.x() > x, "Nova pressão após foco");

        var folha = new RepositorioDeSpritesDeExploracao().obter("saci");
        var animacao = new AnimacaoDeCaminhada(folha);
        animacao.atualizar(Direcao.LESTE, true, .01);
        conferir(animacao.quadro(Direcao.LESTE) == folha.passo(Direcao.LESTE, 0), "Passo ao mover");
        animacao.atualizar(Direcao.LESTE, false, .01);
        conferir(animacao.quadro(Direcao.LESTE) == folha.repouso(Direcao.LESTE), "Repouso ao parar");
        verificarDiagonais(catalogo);
    }

    private static void verificarDiagonais(CatalogoDeMapas catalogo) {
        var mapa = catalogo.obter("clareira_inicial");
        var sessao = new SessaoDeJogo(new Equipe(new NegrinhoDoPastoreio()));
        var estado = new EstadoExploracao(mapa, "negrinho_do_pastoreio");
        var tela = new TelaExploracao(catalogo, sessao, estado);
        int[][] teclas = {{KeyEvent.VK_W, KeyEvent.VK_D}, {KeyEvent.VK_W, KeyEvent.VK_A},
                {KeyEvent.VK_S, KeyEvent.VK_D}, {KeyEvent.VK_S, KeyEvent.VK_A}};
        Direcao[] direcoes = {Direcao.NORDESTE, Direcao.NOROESTE, Direcao.SUDESTE, Direcao.SUDOESTE};
        for (int i = 0; i < teclas.length; i++) {
            tela.aoPressionarTecla(teclas[i][0]);
            tela.aoPressionarTecla(teclas[i][1]);
            tela.atualizar();
            conferir(estado.direcao() == direcoes[i], "Combinação WASD usa a diagonal " + direcoes[i]);
            tela.aoSoltarTecla(teclas[i][1]);
            tela.atualizar();
            conferir(estado.direcao() == direcoes[i].cardinal(), "Soltar um eixo retoma a direção cardinal");
            tela.aoSoltarTecla(teclas[i][0]);
        }

        var entrada = new EntradaDeExploracao();
        entrada.pressionar(KeyEvent.VK_UP);
        entrada.pressionar(KeyEvent.VK_RIGHT);
        conferir(entrada.direcaoAtiva() == Direcao.LESTE && entrada.direcaoAtiva(true) == Direcao.NORDESTE,
                "As setas também combinam quando a folha suporta diagonais");

        var linhas = java.util.stream.IntStream.range(0, mapa.linhas())
                .mapToObj(linha -> linha == 7 ? ".".repeat(10) + "#" + ".".repeat(mapa.colunas() - 11)
                        : ".".repeat(mapa.colunas())).toList();
        var colisao = new MapaDeColisao(mapa, linhas);
        estado.atualizarPose(474, 360, Direcao.NORTE);
        conferir(!new MovimentoDoAvatar(estado, colisao).atualizar(Direcao.NORDESTE, .05, true)
                && estado.x() == 474 && estado.y() == 360, "Colisão bloqueia o avanço diagonal no obstáculo");
    }
}
