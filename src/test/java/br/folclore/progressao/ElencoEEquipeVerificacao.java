package br.folclore.progressao;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Saci;
import java.util.List;
import java.util.stream.Collectors;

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
        var ordemAnterior = List.copyOf(equipe.getMembros());
        equipe.trocarTitular(5);
        var titular = equipe.getTitular();
        conferir(CatalogoDePersonagens.idDe(titular).equals("mula_sem_cabeca"), "Chefe como titular");
        conferir(equipe.getMembros().get(0) == titular
                        && equipe.getMembros().subList(1, 6).equals(ordemAnterior.subList(0, 5)),
                "Move o titular ao topo e preserva a ordem dos outros membros");
        var save = sessao.exportarEstado();
        save.put("equipe.ids", ordemAnterior.stream().map(CatalogoDePersonagens::idDe).collect(Collectors.joining(",")));
        var restaurada = SessaoDeJogo.restaurar(save).getEquipe();
        conferir(CatalogoDePersonagens.idDe(restaurada.getMembros().get(0)).equals("mula_sem_cabeca"),
                "Save anterior com o titular no fim é restaurado com ele no topo");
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
