package br.folclore.batalha;

import br.folclore.ia.DecisaoIA;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.itens.Inventario;
import br.folclore.itens.Pocao;
import br.folclore.modelo.Batatao;
import br.folclore.modelo.Personagem;
import br.folclore.modelo.Saci;

public final class PocoesEmBatalhaVerificacao {
    public static void main(String[] args) {
        var catalogo = new CatalogoDePocoes();
        for (var pocao : catalogo.todas()) {
            switch (pocao.tipo()) {
                case CURA -> verificarCura(pocao);
                case ATAQUE -> verificarAtaque(pocao);
                case DEFESA -> verificarDefesa(pocao);
                case REANIMACAO -> { }
            }
        }
    }

    private static void verificarCura(Pocao pocao) {
        var jogador = new Saci();
        var luta = iniciar(jogador, new Batatao());
        var mochila = estoque(pocao);
        conferir(!luta.acaoPocao(mochila, pocao, jogador), "PV cheio preserva item");
        jogador.receberDano(jogador.getPvAtual() - 1);
        conferir(luta.acaoPocao(mochila, pocao, jogador), "Cura válida");
        int esperado = Math.min(jogador.getPvMaximo(), 1 + jogador.getPvMaximo() * pocao.percentual() / 100);
        conferir(jogador.getPvAtual() == esperado && mochila.quantidade(pocao.id()) == 0
                && luta.getEstado() == EstadoBatalha.TURNO_DO_INIMIGO, "Quantidade, turno e limite de cura");
    }

    private static void verificarAtaque(Pocao pocao) {
        var jogador = new Saci();
        var adversario = new Batatao();
        reforcar(jogador, 20, 600);
        reforcar(adversario, 5, 600);
        var luta = iniciar(jogador, adversario);
        int base = luta.preverAtaqueBasico();
        int bonus = (int) Math.round(20 * pocao.percentual() / 100.0);
        conferir(luta.acaoPocao(estoque(pocao), pocao, jogador), "Poção de Ataque aplicada");
        for (int golpe = 0; golpe < 3; golpe++) {
            luta.executarTurnoDoInimigo();
            int pv = adversario.getPvAtual();
            conferir(luta.preverAtaqueBasico() == base + bonus, "Prévia para golpe " + golpe);
            luta.acaoAtacar();
            conferir(adversario.getPvAtual() == pv - base - bonus, "Ataque com poção");
        }
        conferir(luta.preverAtaqueBasico() == base, "Bônus acaba no terceiro golpe");
    }

    private static void verificarDefesa(Pocao pocao) {
        var jogador = new Saci();
        var adversario = new Batatao();
        reforcar(jogador, 20, 600);
        reforcar(adversario, 60, 600);
        var luta = iniciar(jogador, adversario);
        int base = adversario.preverDanoAtaqueBasico(jogador);
        int esperado = Math.max(1, (int) Math.round(base * (100 - pocao.percentual()) / 100.0));
        conferir(luta.acaoPocao(estoque(pocao), pocao, null), "Proteção da equipe");
        luta.executarTurnoDoInimigo();
        conferir(jogador.getPvAtual() == 600 - esperado, "Reação já usa o redutor");
    }

    static void reforcar(Personagem personagem, int ataque, int vida) {
        var dados = personagem.exportarEstado();
        dados.put("ataque", Integer.toString(ataque));
        dados.put("pv_maximo", Integer.toString(vida));
        dados.put("pv_atual", Integer.toString(vida));
        personagem.restaurarEstado(dados);
    }

    private static Batalha iniciar(Personagem jogador, Personagem oponente) {
        var luta = new Batalha(jogador, oponente, (a, b, turno) -> DecisaoIA.atacar());
        luta.iniciar();
        return luta;
    }

    static Inventario estoque(Pocao pocao) {
        var inventario = new Inventario();
        inventario.adicionar(pocao.id(), 1);
        return inventario;
    }

    static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
