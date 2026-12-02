package br.folclore.ui;

import br.folclore.batalha.Batalha;
import br.folclore.batalha.ResultadoBatalha;
import br.folclore.exploracao.NpcDeMapa;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.componentes.NormalizadorDeNomes;
import br.folclore.ui.telas.Tela;
import br.folclore.ui.telas.TelaBatalha;
import br.folclore.ui.telas.TelaCreditos;
import br.folclore.ui.telas.TelaDerrota;
import br.folclore.ui.telas.TelaDialogo;
import br.folclore.ui.telas.TelaVitoria;

public final class FluxoDeGinasio {
    private final GerenciadorDeTelas gerenciador;
    private final SessaoDeJogo sessao;
    private final int indiceGinasio;
    private final Runnable voltarAoGinasio;
    private final Runnable voltarAoSpawn;

    public FluxoDeGinasio(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, int indiceGinasio,
                         Runnable voltarAoGinasio, Runnable voltarAoSpawn) {
        this.gerenciador = gerenciador;
        this.sessao = sessao;
        this.indiceGinasio = indiceGinasio;
        this.voltarAoGinasio = voltarAoGinasio;
        this.voltarAoSpawn = voltarAoSpawn;
    }

    public void desafiar(Tela telaDeFundo) {
        Personagem oponente = sessao.getProximoEncontro();
        if (oponente == null) {
            return;
        }
        abrirDesafio(telaDeFundo, oponente);
    }

    public boolean desafiarNpc(Tela telaDeFundo, NpcDeMapa npc) {
        Personagem oponente = sessao.getProximoEncontro();
        if (oponente == null || sessao.getEncontrosVencidos() != npc.indiceEncontro()
                || !npc.id().equals(NormalizadorDeNomes.paraId(oponente.getNome()))) {
            return false;
        }
        abrirDesafio(telaDeFundo, oponente);
        return true;
    }

    private void abrirDesafio(Tela telaDeFundo, Personagem oponente) {
        Runnable iniciar = () -> iniciarBatalha(oponente, telaDeFundo);
        if (oponente.ehChefe()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo,
                    Roteiro.preGinasio(indiceGinasio), iniciar));
        } else {
            iniciar.run();
        }
    }

    private void iniciarBatalha(Personagem oponente, Tela telaDeFundo) {
        Dificuldade modo = sessao.dificuldadeDaTentativa();
        Batalha batalha = new Batalha(sessao.getEquipe().getTitular(), oponente);
        gerenciador.trocarPara(new TelaBatalha(gerenciador, batalha,
                resultado -> processarResultado(batalha, resultado, telaDeFundo, modo), indiceGinasio));
    }

    private void processarResultado(Batalha batalha, ResultadoBatalha resultado, Tela telaDeFundo,
                                    Dificuldade modo) {
        switch (resultado) {
            case VITORIA -> gerenciador.trocarPara(new TelaVitoria(gerenciador, batalha,
                    () -> continuarAposVitoria(telaDeFundo, batalha.getInimigo(), modo)));
            case FUGA -> voltarAoGinasio.run();
            case DERROTA -> {
                sessao.registrarDerrota();
                gerenciador.trocarPara(new TelaDerrota(gerenciador, voltarAoSpawn));
            }
        }
    }

    private void continuarAposVitoria(Tela telaDeFundo, Personagem oponente, Dificuldade modo) {
        if (oponente != sessao.getProximoEncontro() || modo != sessao.dificuldadeDaTentativa()) {
            voltarAoGinasio.run();
            return;
        }
        if (sessao.registrarVitoriaNoEncontro()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo,
                    Roteiro.aposGinasio(indiceGinasio), () -> aposDialogoDeGinasio(telaDeFundo)));
        } else {
            voltarAoGinasio.run();
        }
    }

    private void aposDialogoDeGinasio(Tela telaDeFundo) {
        if (sessao.jogoConcluido()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo, Roteiro.desfecho(),
                    () -> gerenciador.trocarPara(new TelaCreditos(gerenciador))));
        } else {
            voltarAoSpawn.run();
        }
    }
}
