package br.folclore.batalha;

import static br.folclore.batalha.PocoesEmBatalhaVerificacao.conferir;
import static br.folclore.batalha.PocoesEmBatalhaVerificacao.estoque;
import static br.folclore.batalha.PocoesEmBatalhaVerificacao.reforcar;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.modelo.Lobisomem;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;

public final class TrocaDeAliadosVerificacao {
    public static void main(String[] args) {
        verificarTrocaVoluntaria();
        verificarNocauteEReanimacao();
    }

    private static void verificarTrocaVoluntaria() {
        var saci = new Saci();
        var lobo = new Lobisomem();
        var equipe = new Equipe(saci);
        equipe.recrutar(lobo);
        var sessao = new SessaoDeJogo(equipe);
        sessao.visitarArena(0);
        var luta = Batalha.comTitular(equipe, sessao.getProximoEncontro());
        luta.iniciar();
        conferir(!luta.acaoTrocar(saci) && !luta.acaoTrocar(new Saci()), "Ativo atual e reserva não são candidatos");
        conferir(luta.acaoTrocar(lobo) && !luta.acaoTrocar(saci)
                && luta.getEstado() == EstadoBatalha.TURNO_DO_INIMIGO, "Troca consome uma ação");
        luta.executarTurnoDoInimigo();
        conferir(lobo.getPvAtual() < lobo.getPvMaximo() && saci.getPvAtual() == saci.getPvMaximo()
                && equipe.getTitular() == saci, "Reação atinge o substituto");
    }

    private static void verificarNocauteEReanimacao() {
        var saci = new Saci();
        var lobo = new Lobisomem();
        reforcar(lobo, 15, 600);
        var equipe = new Equipe(saci);
        equipe.recrutar(lobo);
        var sessao = new SessaoDeJogo(equipe);
        sessao.visitarArena(0);
        var oponente = sessao.getProximoEncontro();
        reforcar(oponente, 60, 500);
        saci.receberDano(saci.getPvAtual() - 1);
        var luta = Batalha.comTitular(equipe, oponente);
        luta.iniciar();
        luta.acaoAtacar();
        luta.executarTurnoDoInimigo();
        conferir(luta.getEstado() == EstadoBatalha.ESCOLHA_DE_SUBSTITUTO, "Nocaute não encerra a luta");
        conferir(luta.acaoTrocar(lobo) && luta.getEstado() == EstadoBatalha.ESCOLHA_DO_JOGADOR
                && lobo.getPvAtual() == lobo.getPvMaximo(), "Substituição forçada não dá golpe extra");
        var seiva = new CatalogoDePocoes().buscar("seiva_ipe").orElseThrow();
        var mochila = estoque(seiva);
        conferir(luta.acaoPocao(mochila, seiva, saci) && luta.getJogador() == lobo
                && saci.getPvAtual() == saci.getPvMaximo() * 40 / 100, "Reanimação mantém o aliado no banco");
        luta.executarTurnoDoInimigo();
        oponente.receberDano(oponente.getPvAtual() - 1);
        luta.acaoAtacar();
        conferir(luta.vencedor() == lobo, "Golpe final do substituto");
        sessao.registrarVitoriaNoEncontro(luta);
        conferir(lobo.getXp() == oponente.getXpRecompensa() && saci.getXp() == 0, "XP individual");
    }
}
