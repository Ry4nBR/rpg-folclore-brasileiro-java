package br.folclore.itens;

import br.folclore.batalha.Batalha;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.MulaSemCabeca;
import br.folclore.modelo.Saci;
import br.folclore.progressao.CatalogoDeGinasios;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import java.nio.file.Files;
import java.util.random.RandomGenerator;

public final class ItensDeVitoriaVerificacao {
    public static void main(String[] args) throws Exception {
        var pocoes = new CatalogoDePocoes();
        var amuletos = new CatalogoDeAmuletos();
        var tabela = new TabelaDeItensDeOponente(pocoes);
        for (int arena = 0; arena < 3; arena++) {
            for (var oponente : CatalogoDeGinasios.criarArena(arena, Dificuldade.FACIL).getEncontros()) {
                String id = CatalogoDePersonagens.idDe(oponente);
                String comum = tabela.sortear(id, new SorteFixa(false, 0));
                String raro = tabela.sortear(id, new SorteFixa(true, 0));
                conferir(pocoes.buscar(comum).isPresent() && amuletos.buscar(raro).isPresent(), "Tabela de " + id);
            }
        }
        verificarEntrega(49, 2);
        verificarEntrega(50, 1);
    }

    private static void verificarEntrega(int limiar, int quantidade) throws Exception {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        sessao.inventario().adicionar("amuleto_figa", 1);
        sessao.equiparAmuleto("saci", "amuleto_figa");
        var chefe = new MulaSemCabeca();
        chefe.receberDano(chefe.getPvAtual() - 1);
        var combate = Batalha.revanche(sessao.getEquipe(), chefe, Dificuldade.DIFICIL);
        combate.iniciar();
        combate.acaoAtacar();
        var sorte = new SorteFixa(false, limiar);
        conferir(sessao.creditarVitoria(combate, sorte) && !sessao.creditarVitoria(combate, sorte),
                "Crédito único para a batalha");
        conferir(sorte.sorteios == 1 && sorte.testesDaFiga == 1 && sessao.moedas() == 60
                && sessao.inventario().quantidade("tonico_pitanga") == quantidade, "Item e dinheiro da revanche");
        var arquivo = Files.createTempFile("folclore-saque-", ".properties");
        try {
            conferir(GerenciadorDeSave.salvar(arquivo, sessao.exportarEstado()), "Recompensas gravadas");
            var restaurada = SessaoDeJogo.restaurar(GerenciadorDeSave.carregar(arquivo).orElseThrow());
            conferir(restaurada.inventario().quantidade("tonico_pitanga") == quantidade && restaurada.moedas() == 60,
                    "Recompensas restauradas");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static final class SorteFixa implements RandomGenerator {
        private final boolean ultimo;
        private final int valorDaFiga;
        private int sorteios;
        private int testesDaFiga;

        private SorteFixa(boolean ultimo, int valorDaFiga) {
            this.ultimo = ultimo;
            this.valorDaFiga = valorDaFiga;
        }

        @Override
        public long nextLong() {
            throw new AssertionError("Sorteio sem limite");
        }

        @Override
        public long nextLong(long limite) {
            sorteios++;
            return ultimo ? limite - 1 : 0;
        }

        @Override
        public int nextInt(int limite) {
            testesDaFiga++;
            conferir(limite == 100, "Chance percentual");
            return valorDaFiga;
        }
    }
}
