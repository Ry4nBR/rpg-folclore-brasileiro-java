package br.folclore.itens;

import br.folclore.modelo.Lobisomem;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;

public final class AmuletosVerificacao {
    public static void main(String[] args) {
        var catalogo = new CatalogoDeAmuletos();
        int[] parametros = {50, 20, 10, 20, 50};
        for (Amuleto item : catalogo.todos()) {
            conferir(item.percentual() == parametros[item.efeito().ordinal()], item.nome());
        }
        var equipe = new Equipe(new Saci());
        equipe.recrutar(new Lobisomem());
        var sessao = new SessaoDeJogo(equipe);
        sessao.inventario().adicionar("amuleto_tatu", 1);
        sessao.inventario().adicionar("amuleto_figa", 1);
        conferir(sessao.equiparAmuleto("lobisomem", "amuleto_tatu"), "Equipar do estoque");
        conferir(!sessao.equiparAmuleto("saci", "amuleto_tatu"), "Sem segunda unidade");
        conferir(!sessao.equiparAmuleto("saci", "tonico_pitanga"), "Poção não é amuleto");
        conferir(sessao.equiparAmuleto("lobisomem", "amuleto_figa")
                && sessao.inventario().quantidade("amuleto_tatu") == 1, "Substituir devolve item anterior");
        conferir(sessao.removerDaEquipe("lobisomem"), "Portador passa à reserva");
        var carregada = SessaoDeJogo.restaurar(sessao.exportarEstado());
        conferir(carregada.elenco().aliado("lobisomem").orElseThrow().amuletoEquipado().orElseThrow()
                .id().equals("amuleto_figa"), "Slot da reserva preservado");
        conferir(carregada.retirarAmuleto("lobisomem") && carregada.inventario().quantidade("amuleto_figa") == 1,
                "Retirar devolve uma unidade");
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
