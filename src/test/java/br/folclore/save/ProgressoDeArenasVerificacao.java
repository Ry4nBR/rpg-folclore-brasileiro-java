package br.folclore.save;

import br.folclore.modelo.Atributo;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import java.nio.file.Files;

public final class ProgressoDeArenasVerificacao {
    public static void main(String[] args) throws Exception {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        for (Dificuldade modo : new Dificuldade[] {Dificuldade.FACIL, Dificuldade.MEDIO}) {
            sessao.selecionarDificuldade(0, modo);
            sessao.visitarArena(0);
            for (int i = 0; i < 3; i++) {
                sessao.registrarVitoriaNoEncontro();
            }
        }
        conferir(sessao.gastarPontoDeStatus(sessao.getEquipe().getTitular(), Atributo.DEFESA), "Gasto de ponto");
        sessao.selecionarDificuldade(0, Dificuldade.DIFICIL);
        sessao.visitarArena(0);
        sessao.registrarVitoriaNoEncontro();
        sessao.visitarArena(1);
        sessao.registrarVitoriaNoEncontro();
        sessao.registrarVitoriaNoEncontro();
        var arquivo = Files.createTempFile("folclore-fases-", ".properties");
        try {
            conferir(GerenciadorDeSave.salvar(arquivo, sessao.exportarEstado()), "Fases gravadas");
            var restaurada = SessaoDeJogo.restaurar(GerenciadorDeSave.carregar(arquivo).orElseThrow());
            restaurada.visitarArena(0);
            conferir(restaurada.dificuldadeDaTentativa() == Dificuldade.DIFICIL
                    && restaurada.getEncontrosVencidos() == 1 && restaurada.pontosDeStatus() == 0, "Carga da fase");
            restaurada.registrarDerrota();
            conferir(restaurada.getEncontrosVencidos() == 0
                    && restaurada.progressoDeArenas().fase(0, Dificuldade.MEDIO) == 3
                    && restaurada.progressoDeArenas().fase(1, Dificuldade.FACIL) == 2, "Só a tentativa derrotada reinicia");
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
