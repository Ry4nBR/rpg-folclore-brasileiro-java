package br.folclore.exploracao;

import br.folclore.batalha.EfeitosEquipadosVerificacao;
import br.folclore.batalha.PocoesEmBatalhaVerificacao;
import br.folclore.batalha.TrocaDeAliadosVerificacao;
import br.folclore.itens.AmuletosVerificacao;
import br.folclore.itens.ItensDeVitoriaVerificacao;
import br.folclore.itens.LojaEPocoesVerificacao;
import br.folclore.modelo.EvolucaoDeNivelVerificacao;
import br.folclore.progressao.DificuldadesVerificacao;
import br.folclore.progressao.ElencoEEquipeVerificacao;
import br.folclore.save.MigracaoDeSaveVerificacao;
import br.folclore.save.ProgressoDeArenasVerificacao;
import br.folclore.ui.telas.BarrasDeXpVerificacao;

public final class VerificacoesDaExploracao {
    private VerificacoesDaExploracao() {}

    public static void main(String[] args) throws Exception {
        RenderizacaoDaExploracaoVerificacao.main(args);
        CameraDoMapaVerificacao.main(args);
        MiniMapaEPrimeiroPlanoVerificacao.main(args);
        BarraDaExploracaoVerificacao.main(args);
        EntradaDaExploracaoVerificacao.main(args);
        CorridaVerificacao.main(args);
        ProximidadeEColisaoVerificacao.main(args);
        ColisoesDosMapasVerificacao.main(args);
        PortaisVerificacao.main(args);
        ConversaDaCucaVerificacao.main(args);
        EntradaESaveNaClareiraVerificacao.main(args);
        ResultadosNaExploracaoVerificacao.main(args);
        ElencoEEquipeVerificacao.main(args);
        AvatarVerificacao.main(args);
        LojaEPocoesVerificacao.main(args);
        PocoesEmBatalhaVerificacao.main(args);
        DificuldadesVerificacao.main(args);
        ProgressoDeArenasVerificacao.main(args);
        MigracaoDeSaveVerificacao.main(args);
        TrocaDeAliadosVerificacao.main(args);
        ItensDeVitoriaVerificacao.main(args);
        EvolucaoDeNivelVerificacao.main(args);
        BarrasDeXpVerificacao.main(args);
        AmuletosVerificacao.main(args);
        EfeitosEquipadosVerificacao.main(args);
        System.out.println("OK: exploração, arenas, equipe, loja, níveis, amuletos e save.");
    }
}
