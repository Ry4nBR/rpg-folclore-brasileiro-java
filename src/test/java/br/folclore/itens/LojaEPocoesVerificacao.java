package br.folclore.itens;

import br.folclore.batalha.Batalha;
import br.folclore.modelo.MaeDeOuro;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import java.nio.file.Files;

public final class LojaEPocoesVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDePocoes();
        int[] precos = {10, 20, 50, 10, 15, 50, 20, 50, 30, 70};
        int[] percentuais = {20, 40, 100, 10, 15, 20, 10, 25, 40, 100};
        conferir(catalogo.todas().size() == 10, "Dez variantes");
        for (int i = 0; i < precos.length; i++) {
            var pocao = catalogo.todas().get(i);
            conferir(pocao.preco() == precos[i] && pocao.percentual() == percentuais[i], pocao.nome());
        }
        verificarCompra("tonico_pitanga", "tonico_pitanga");
        verificarCompra("tonico_pitanga", "elixir_guarana");
    }

    private static void verificarCompra(String primeiro, String segundo) throws Exception {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        conferir(!sessao.comprarPocao(primeiro, 1).comprou(), "Sessão inicial sem saldo");
        var alvo = new MaeDeOuro();
        alvo.receberDano(alvo.getPvAtual() - 1);
        var luta = Batalha.comTitular(sessao.getEquipe(), alvo);
        luta.iniciar();
        luta.acaoAtacar();
        conferir(sessao.creditarVitoria(luta) && sessao.moedas() == 20, "Pagamento no Fácil");
        conferir(!sessao.creditarVitoria(luta) && sessao.moedas() == 20, "Pagamento único");
        conferir(sessao.comprarPocao(primeiro, 1).comprou() && sessao.comprarPocao(segundo, 1).comprou()
                && sessao.moedas() == 0, "Saldo financia duas poções básicas");
        var arquivo = Files.createTempFile("folclore-compra-", ".properties");
        try {
            conferir(GerenciadorDeSave.salvar(arquivo, sessao.exportarEstado()), "Compra gravada");
            var restaurada = SessaoDeJogo.restaurar(GerenciadorDeSave.carregar(arquivo).orElseThrow());
            conferir(restaurada.moedas() == 0 && restaurada.inventario().quantidades().equals(sessao.inventario().quantidades()),
                    "Estoque e saldo restaurados");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
