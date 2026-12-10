package br.folclore.ui;

import br.folclore.batalha.Batalha;
import br.folclore.batalha.ResultadoBatalha;
import br.folclore.exploracao.CheckpointDaClareira;
import br.folclore.exploracao.NpcDeMapa;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.telas.Tela;
import br.folclore.ui.telas.TelaBatalha;
import br.folclore.ui.telas.TelaCreditos;
import br.folclore.ui.telas.TelaDerrota;
import br.folclore.ui.telas.TelaDialogo;
import br.folclore.ui.telas.TelaVitoria;
import java.util.function.Consumer;

public final class FluxoDeGinasio {
    private final GerenciadorDeTelas gerenciador;
    private final SessaoDeJogo sessao;
    private final int indiceGinasio;
    private final Runnable retomarExploracao;
    private final Runnable voltarAposDerrota;
    private final CheckpointDaClareira checkpoint;
    private final Consumer<String> avisar;

    public FluxoDeGinasio(GerenciadorDeTelas gerenciador, SessaoDeJogo sessao, int indiceGinasio,
                         Runnable retomarExploracao, Runnable voltarAposDerrota,
                         CheckpointDaClareira checkpoint, Consumer<String> avisar) {
        this.gerenciador = gerenciador;
        this.sessao = sessao;
        this.indiceGinasio = indiceGinasio;
        this.retomarExploracao = retomarExploracao;
        this.voltarAposDerrota = voltarAposDerrota;
        this.checkpoint = checkpoint;
        this.avisar = avisar;
    }

    public boolean desafiarNpc(Tela telaDeFundo, NpcDeMapa npc) {
        Personagem oponente = sessao.getProximoEncontro();
        if (oponente == null || sessao.getEncontrosVencidos() != npc.indiceEncontro()
                || !npc.id().equals(CatalogoDePersonagens.idDe(oponente))) {
            return false;
        }
        abrirDesafio(telaDeFundo, oponente, false);
        return true;
    }

    public void desafiarRevanche(Tela telaDeFundo, NpcDeMapa npc) {
        if (!sessao.podeDisputarRevanche(indiceGinasio)) {
            avisar.accept("Conclua esta arena na dificuldade atual para disputar uma revanche.");
            return;
        }
        Personagem oponente = sessao.criarOponenteDeRevanche(indiceGinasio, npc.indiceEncontro());
        if (npc.id().equals(CatalogoDePersonagens.idDe(oponente))) {
            abrirDesafio(telaDeFundo, oponente, true);
        }
    }

    private void abrirDesafio(Tela telaDeFundo, Personagem oponente, boolean revanche) {
        if (!sessao.getEquipe().titularConsciente()) {
            avisarTitularInconsciente();
            return;
        }
        Runnable iniciar = () -> iniciarBatalha(oponente, telaDeFundo, revanche);
        if (oponente.ehChefe() && !revanche) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo,
                    Roteiro.preGinasio(indiceGinasio), iniciar, retomarExploracao));
        } else {
            iniciar.run();
        }
    }

    private void iniciarBatalha(Personagem oponente, Tela telaDeFundo, boolean revanche) {
        if (!sessao.getEquipe().titularConsciente()) {
            retomarExploracao.run();
            avisarTitularInconsciente();
            return;
        }
        Dificuldade modo = sessao.dificuldadeDaTentativa();
        Batalha batalha = revanche ? Batalha.revanche(sessao.getEquipe(), oponente, modo)
                : Batalha.comTitular(sessao.getEquipe(), oponente, modo);
        gerenciador.trocarPara(new TelaBatalha(gerenciador, batalha,
                resultado -> processarResultado(batalha, resultado, telaDeFundo, modo), indiceGinasio,
                sessao.inventario(), this::salvarCheckpoint));
    }

    private void avisarTitularInconsciente() {
        avisar.accept("O titular está inconsciente. Troque de titular ou procure a Cuca para se recuperar.");
    }

    private void processarResultado(Batalha batalha, ResultadoBatalha resultado, Tela telaDeFundo,
                                    Dificuldade modo) {
        switch (resultado) {
            case VITORIA -> {
                sessao.prepararSaque(batalha);
                gerenciador.trocarPara(new TelaVitoria(gerenciador, batalha,
                        () -> continuarAposVitoria(telaDeFundo, batalha, modo)));
            }
            case FUGA -> retomarExploracao.run();
            case DERROTA -> {
                if (batalha.isRevanche() && batalha.equipeAtiva().stream().noneMatch(Personagem::estaVivo)) {
                    sessao.getEquipe().revigorarTodos();
                    gerenciador.trocarPara(new TelaDerrota(gerenciador, voltarAposDerrota));
                    return;
                }
                if (batalha.equipeAtiva().stream().noneMatch(Personagem::estaVivo)
                        && batalha.getInimigo() == sessao.getProximoEncontro() && modo == sessao.dificuldadeDaTentativa()) {
                    sessao.registrarDerrota();
                    gerenciador.trocarPara(new TelaDerrota(gerenciador, voltarAposDerrota));
                }
            }
        }
    }

    private void continuarAposVitoria(Tela telaDeFundo, Batalha batalha, Dificuldade modo) {
        if (batalha.isRevanche()) {
            boolean creditou = sessao.creditarVitoria(batalha);
            retomarExploracao.run();
            if (creditou && !salvarCheckpoint()) {
                avisar.accept("Falha ao salvar as recompensas.");
            }
            return;
        }
        if (batalha.vencedor() == null || batalha.getInimigo() != sessao.getProximoEncontro()
                || modo != sessao.dificuldadeDaTentativa()) {
            retomarExploracao.run();
            return;
        }
        boolean concluiu = sessao.registrarVitoriaNoEncontro(batalha);
        sessao.creditarVitoria(batalha);
        boolean salvo = salvarCheckpoint();
        if (concluiu) {
            if (!salvo) {
                avisar.accept("Falha ao salvar o progresso da arena.");
            }
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo,
                    Roteiro.aposGinasio(indiceGinasio, modo), () -> aposDialogoDeGinasio(telaDeFundo, modo)));
        } else {
            retomarExploracao.run();
            if (!salvo) {
                avisar.accept("Falha ao salvar as recompensas.");
            }
        }
    }

    private boolean salvarCheckpoint() {
        return checkpoint == null || checkpoint.salvar();
    }

    private void aposDialogoDeGinasio(Tela telaDeFundo, Dificuldade modo) {
        if (modo == Dificuldade.FACIL && indiceGinasio == 2 && sessao.jogoConcluido()) {
            gerenciador.trocarPara(new TelaDialogo(gerenciador, telaDeFundo, Roteiro.desfecho(),
                    () -> gerenciador.trocarPara(new TelaCreditos(retomarExploracao))));
        } else {
            retomarExploracao.run();
        }
    }
}
