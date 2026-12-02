package br.folclore.batalha;

import br.folclore.habilidades.ResultadoAcao;
import br.folclore.ia.DecisaoIA;
import br.folclore.ia.IaPadrao;
import br.folclore.ia.InteligenciaArtificial;
import br.folclore.ia.TipoDeDecisao;
import br.folclore.itens.Inventario;
import br.folclore.itens.Pocao;
import br.folclore.itens.TabelaDeItensDeOponente;
import br.folclore.itens.UsoDePocao;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.Equipe;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.function.BooleanSupplier;

/**
 * Gerencia uma batalha por turnos.
 * A ordem dos turnos é fixa: o jogador age primeiro, depois o inimigo.
 * A velocidade dos combatentes não altera essa ordem.
 */
public class Batalha {
    public static final int MOEDAS_POR_VITORIA = 20;
    private Personagem jogador;
    private Personagem vencedor;
    private final List<Personagem> equipeAtiva;
    private final Dificuldade dificuldade;
    private final boolean revanche;
    private boolean recompensaEntregue;
    private Saque saque;
    private final Personagem inimigo;
    private final InteligenciaArtificial ia;
    private EstadoBatalha estado = EstadoBatalha.INICIO;
    private final boolean fugaPermitida;
    private final List<String> registro = new ArrayList<>();
    private int turno = 1;

    public static Batalha comTitular(Equipe equipe, Personagem inimigo) {
        return comTitular(equipe, inimigo, Dificuldade.FACIL);
    }

    public static Batalha comTitular(Equipe equipe, Personagem inimigo, Dificuldade dificuldade) {
        return comEquipe(equipe, inimigo, dificuldade, false);
    }

    public static Batalha revanche(Equipe equipe, Personagem inimigo, Dificuldade dificuldade) {
        return comEquipe(equipe, inimigo, dificuldade, true);
    }

    private static Batalha comEquipe(Equipe equipe, Personagem inimigo, Dificuldade dificuldade, boolean revanche) {
        Personagem titular = equipe.getTitular();
        if (!titular.estaVivo()) {
            throw new IllegalStateException("O titular precisa estar consciente para lutar.");
        }
        return new Batalha(titular, inimigo, new IaPadrao(), equipe.getMembros(), dificuldade, revanche);
    }

    public Batalha(Personagem jogador, Personagem inimigo) {
        this(jogador, inimigo, new IaPadrao());
    }

    public Batalha(Personagem jogador, Personagem inimigo, InteligenciaArtificial ia) {
        this(jogador, inimigo, ia, Collections.singletonList(jogador), Dificuldade.FACIL, false);
    }

    private Batalha(Personagem jogador, Personagem inimigo, InteligenciaArtificial ia,
                    List<Personagem> equipeAtiva, Dificuldade dificuldade, boolean revanche) {
        if (jogador == null || inimigo == null) {
            throw new IllegalArgumentException("Os combatentes não podem ser nulos.");
        }
        if (ia == null) {
            throw new IllegalArgumentException("A inteligência artificial não pode ser nula.");
        }

        this.jogador = jogador;
        this.equipeAtiva = List.copyOf(equipeAtiva);
        this.dificuldade = java.util.Objects.requireNonNull(dificuldade, "Dificuldade obrigatória.");
        this.revanche = revanche;
        this.inimigo = inimigo;
        this.ia = ia;
        this.fugaPermitida = !inimigo.ehChefe();
    }

    public void iniciar() {
        if (inimigo.ehChefe()) {
            registrar("O chefe " + inimigo.getNome() + " desafia você!");
        } else {
            registrar(inimigo.getNome() + " apareceu!");
        }
        estado = EstadoBatalha.ESCOLHA_DO_JOGADOR;
    }

    private void exigirEstado(EstadoBatalha esperado) {
        if (estado != esperado) {
            throw new IllegalStateException("A ação exige o estado " + esperado
                    + ", mas o estado atual é " + estado + ".");
        }
    }

    public void acaoAtacar() {
        exigirEstado(EstadoBatalha.ESCOLHA_DO_JOGADOR);
        int dano = jogador.atacar(inimigo);
        registrar(jogador.getNome() + " usou " + jogador.getNomeAtaqueBasico()
                + " e causou " + dano + " de dano!");
        aposAcaoDoJogador();
    }

    public void acaoHabilidade(int indice) {
        exigirEstado(EstadoBatalha.ESCOLHA_DO_JOGADOR);
        if (indice < 0 || indice >= jogador.getHabilidades().size()) {
            throw new IllegalArgumentException("Índice de habilidade inválido.");
        }
        ResultadoAcao resultado = jogador.usarHabilidade(indice, inimigo);
        registrar(resultado.getMensagem());
        if (resultado.getEfeito() == ResultadoAcao.Efeito.FALHA) {
            return;
        }
        aposAcaoDoJogador();
    }

    public String acaoVerStatus() {
        exigirEstado(EstadoBatalha.ESCOLHA_DO_JOGADOR);
        return inimigo.resumoDeStatus();
    }

    public boolean acaoFugir() {
        if (!fugaPermitida) {
            registrar("Não é possível fugir de um chefe!");
            return false;
        }
        if (estado != EstadoBatalha.ESCOLHA_DO_JOGADOR) {
            return false;
        }
        registrar("Você fugiu da batalha!");
        estado = EstadoBatalha.FUGA;
        return true;
    }

    public boolean acaoPocao(Inventario inventario, Pocao pocao, Personagem alvo) {
        return acaoPocao(inventario, pocao, alvo, () -> UsoDePocao.aplicarRecuperacao(pocao, alvo));
    }

    boolean acaoPocao(Inventario inventario, Pocao pocao, Personagem alvo, BooleanSupplier aplicar) {
        if (estado != EstadoBatalha.ESCOLHA_DO_JOGADOR || !jogador.estaVivo()
                || pocao == null || !alvoDaPocaoValido(pocao, alvo)
                || !UsoDePocao.consumir(inventario, pocao, aplicar)) {
            return false;
        }
        String destino = alvo == null ? "" : " em " + alvo.getNome();
        registrar(jogador.getNome() + " usou " + pocao.nome() + destino + ".");
        estado = EstadoBatalha.TURNO_DO_INIMIGO;
        return true;
    }

    private boolean alvoDaPocaoValido(Pocao pocao, Personagem alvo) {
        if (pocao.alvo() == Pocao.Alvo.EQUIPE) {
            return alvo == null;
        }
        if (alvo == null || !equipeAtiva.contains(alvo)) {
            return false;
        }
        return switch (pocao.tipo()) {
            case CURA -> alvo.estaVivo();
            case REANIMACAO -> !alvo.estaVivo();
            case ATAQUE -> alvo == jogador;
            case DEFESA -> false;
        };
    }

    private void aposAcaoDoJogador() {
        if (!inimigo.estaVivo()) {
            vencedor = jogador;
            registrar(inimigo.getNome() + " foi derrotado!");
            estado = EstadoBatalha.VITORIA;
        } else {
            estado = EstadoBatalha.TURNO_DO_INIMIGO;
        }
    }

    public void executarTurnoDoInimigo() {
        exigirEstado(EstadoBatalha.TURNO_DO_INIMIGO);
        DecisaoIA decisao = ia.decidir(inimigo, jogador, turno);
        if (decisao.getTipo() == TipoDeDecisao.ATACAR) {
            executarAtaqueBasicoDoInimigo();
        } else {
            ResultadoAcao resultado = inimigo.usarHabilidade(decisao.getIndiceHabilidade(), jogador);
            registrar(resultado.getMensagem());
            if (resultado.getEfeito() == ResultadoAcao.Efeito.FALHA) {
                executarAtaqueBasicoDoInimigo();
            }
        }

        if (!jogador.estaVivo()) {
            registrar(jogador.getNome() + " foi derrotado!");
            estado = candidatosParaTroca().isEmpty() ? EstadoBatalha.DERROTA : EstadoBatalha.ESCOLHA_DE_SUBSTITUTO;
        } else {
            turno++;
            estado = EstadoBatalha.ESCOLHA_DO_JOGADOR;
        }
    }

    private void executarAtaqueBasicoDoInimigo() {
        int dano = inimigo.atacar(jogador);
        registrar(inimigo.getNome() + " usou " + inimigo.getNomeAtaqueBasico()
                + " e causou " + dano + " de dano!");
    }

    public Personagem getJogador() {
        return jogador;
    }

    public List<Personagem> equipeAtiva() {
        return equipeAtiva;
    }

    public List<Personagem> candidatosParaTroca() {
        return equipeAtiva.stream().filter(aliado -> aliado != jogador && aliado.estaVivo()).toList();
    }

    public boolean acaoTrocar(Personagem substituto) {
        boolean forçada = estado == EstadoBatalha.ESCOLHA_DE_SUBSTITUTO;
        if ((!forçada && estado != EstadoBatalha.ESCOLHA_DO_JOGADOR)
                || !candidatosParaTroca().contains(substituto)) {
            return false;
        }
        jogador = substituto;
        registrar(substituto.getNome() + " entrou em combate!");
        if (forçada) {
            turno++;
            estado = EstadoBatalha.ESCOLHA_DO_JOGADOR;
        } else {
            estado = EstadoBatalha.TURNO_DO_INIMIGO;
        }
        return true;
    }

    public Personagem getInimigo() {
        return inimigo;
    }

    public Personagem vencedor() {
        return vencedor;
    }

    public EstadoBatalha getEstado() {
        return estado;
    }

    public ResultadoBatalha getResultado() {
        return switch (estado) {
            case VITORIA -> ResultadoBatalha.VITORIA;
            case DERROTA -> ResultadoBatalha.DERROTA;
            case FUGA -> ResultadoBatalha.FUGA;
            default -> null;
        };
    }

    public int getXpDaVitoria() {
        return !revanche && getResultado() == ResultadoBatalha.VITORIA
                ? inimigo.getXpRecompensa()
                : 0;
    }

    public boolean isRevanche() {
        return revanche;
    }

    public int moedasDaVitoria() {
        return getResultado() == ResultadoBatalha.VITORIA
                ? Math.multiplyExact(MOEDAS_POR_VITORIA, dificuldade.parametros().multiplicadorRecompensa()) : 0;
    }

    public int moedasPendentes() {
        return recompensaEntregue ? 0 : moedasDaVitoria();
    }

    public Saque prepararSaque(TabelaDeItensDeOponente tabela, RandomGenerator gerador) {
        if (getResultado() != ResultadoBatalha.VITORIA) {
            throw new IllegalStateException("Somente vitórias geram itens.");
        }
        if (saque == null) {
            saque = new Saque(tabela.sortear(CatalogoDePersonagens.idDe(inimigo), gerador), 1);
        }
        return saque;
    }

    public void marcarRecompensaEntregue() {
        recompensaEntregue = true;
    }

    public record Saque(String itemId, int quantidade) {}

    public boolean estaEncerrada() {
        return estado == EstadoBatalha.VITORIA
                || estado == EstadoBatalha.DERROTA
                || estado == EstadoBatalha.FUGA;
    }

    public boolean isFugaPermitida() {
        return fugaPermitida;
    }

    private void registrar(String mensagem) {
        registro.add(mensagem);
    }

    public List<String> getRegistro() {
        return Collections.unmodifiableList(new ArrayList<>(registro));
    }

    public int getTurno() {
        return turno;
    }
}
