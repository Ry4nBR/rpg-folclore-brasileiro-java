package br.folclore.batalha;

import static br.folclore.batalha.PocoesEmBatalhaVerificacao.conferir;
import static br.folclore.batalha.PocoesEmBatalhaVerificacao.estoque;
import static br.folclore.batalha.PocoesEmBatalhaVerificacao.reforcar;
import br.folclore.itens.Amuleto;
import br.folclore.itens.CatalogoDeAmuletos;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.modelo.Batatao;
import br.folclore.modelo.Lobisomem;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import java.util.List;

public final class EfeitosEquipadosVerificacao {
    private static final CatalogoDeAmuletos AMULETOS = new CatalogoDeAmuletos();

    public static void main(String[] args) {
        verificarTatu();
        verificarOncaEJurema();
        verificarUirapuru();
    }

    private static void verificarTatu() {
        var saci = new Saci();
        var lobo = new Lobisomem();
        saci.definirAmuleto(amuleto("tatu"));
        lobo.definirAmuleto(amuleto("tatu"));
        var equipe = new Equipe(saci);
        equipe.recrutar(lobo);
        var oponente = new Batatao();
        reforcar(oponente, 100, 999);
        var batalha = Batalha.comTitular(equipe, oponente);
        batalha.iniciar();
        atacarETomarReacao(batalha);
        conferir(saci.getPvAtual() == 1 + saci.getPvMaximo() / 5, "Primeira proteção do Saci");
        atacarETomarReacao(batalha);
        conferir(!saci.estaVivo() && batalha.acaoTrocar(lobo), "Saci gasta o Tatu uma vez");
        var seiva = new CatalogoDePocoes().buscar("seiva_jequitiba").orElseThrow();
        batalha.acaoPocao(estoque(seiva), seiva, saci);
        batalha.executarTurnoDoInimigo();
        conferir(lobo.getPvAtual() == 1 + lobo.getPvMaximo() / 5, "Outro portador ainda está protegido");
        batalha.acaoTrocar(saci);
        batalha.executarTurnoDoInimigo();
        conferir(!saci.estaVivo(), "Reanimação não recarrega o Tatu");
        saci.revigorar();
        var outra = Batalha.comTitular(equipe, oponente);
        outra.iniciar();
        atacarETomarReacao(outra);
        conferir(saci.estaVivo(), "Outra batalha recarrega a proteção");
    }

    private static void verificarOncaEJurema() {
        var saci = new Saci();
        var oponente = new Batatao();
        reforcar(saci, 20, 300);
        reforcar(oponente, 20, 300);
        int base = saci.preverDanoAtaqueBasico(oponente);
        saci.definirAmuleto(amuleto("onca"));
        var batalha = new Batalha(saci, oponente);
        batalha.iniciar();
        conferir(batalha.preverAtaqueBasico() == base + 2 && saci.getAtaque() == 20, "Onça muda o Ataque efetivo");
        saci.definirAmuleto(amuleto("jurema"));
        reforcar(saci, 150, 300);
        saci.receberDano(40);
        oponente.receberDano(200);
        batalha.acaoAtacar();
        conferir(oponente.getPvAtual() == 0 && saci.getPvAtual() == 280, "100 pontos de dano recuperam 20");
    }

    private static void verificarUirapuru() {
        var saci = new Saci();
        var lobo = new Lobisomem();
        lobo.definirAmuleto(amuleto("uirapuru"));
        lobo.receberDano(lobo.getPvAtual());
        var distribuicao = ResultadoBatalha.VITORIA.distribuirXp(saci, List.of(saci, lobo), 21);
        conferir(distribuicao.size() == 2 && distribuicao.get(0).quantidade() == 21
                && distribuicao.get(1).aliado() == lobo && distribuicao.get(1).quantidade() == 10,
                "Uirapuru compartilha com portador ativo nocauteado");
    }

    private static Amuleto amuleto(String id) {
        return AMULETOS.buscar("amuleto_" + id).orElseThrow();
    }

    private static void atacarETomarReacao(Batalha batalha) {
        batalha.acaoAtacar();
        batalha.executarTurnoDoInimigo();
    }
}
