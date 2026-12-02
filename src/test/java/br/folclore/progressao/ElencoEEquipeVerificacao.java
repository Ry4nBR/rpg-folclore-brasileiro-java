package br.folclore.progressao;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Saci;

public final class ElencoEEquipeVerificacao {
    public static void main(String[] args) {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        conferir(!sessao.incluirNaEquipe("iara"), "Aliado bloqueado");
        for (int arena = 0; arena < 3; arena++) {
            sessao.visitarArena(arena);
            for (int encontro = 0; encontro < 3; encontro++) {
                sessao.registrarVitoriaNoEncontro();
            }
        }
        conferir(sessao.elenco().idsDisponiveis().size() == 12, "Elenco completo após três chefes");
        for (String id : new String[] {"mae_de_ouro", "batatao", "mula_sem_cabeca"}) {
            conferir(sessao.incluirNaEquipe(id), "Adição de " + id);
        }
        var equipe = sessao.getEquipe();
        conferir(equipe.getMembros().size() == 6 && !sessao.incluirNaEquipe("iara"), "Teto de seis");
        equipe.trocarTitular(5);
        var titular = equipe.getTitular();
        conferir(CatalogoDePersonagens.idDe(titular).equals("mula_sem_cabeca"), "Chefe como titular");
        conferir(!sessao.removerDaEquipe("mula_sem_cabeca"), "Escolha substituto antes de remover titular");
        var saci = sessao.elenco().aliado("saci").orElseThrow();
        int xp = saci.getXp();
        conferir(sessao.removerDaEquipe("saci") && sessao.incluirNaEquipe("saci"), "Mover para a reserva e reativar");
        conferir(equipe.getTitular() == titular && equipe.getMembros().get(5) == saci && saci.getXp() == xp,
                "Identidade, titular e XP são preservados");
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
