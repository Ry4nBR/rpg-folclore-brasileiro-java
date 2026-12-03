package br.folclore.batalha;

import br.folclore.habilidades.ResultadoAcao;
import br.folclore.habilidades.HabilidadeDano;
import br.folclore.ia.DecisaoIA;
import br.folclore.ia.IaPadrao;
import br.folclore.ia.InteligenciaArtificial;
import br.folclore.ia.TipoDeDecisao;
import br.folclore.itens.Amuleto;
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
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private List<ResultadoBatalha.GanhoXp> ganhosXp = List.of();
    private final List<Personagem> equipeAtiva;
    private final Dificuldade dificuldade;
    private final boolean revanche;
    private boolean recompensaEntregue;
    private Saque saque;
    private int chanceDeDuplicarSaque;
    private final Personagem inimigo;
    private final InteligenciaArtificial ia;
    private EstadoBatalha estado = EstadoBatalha.INICIO;
    private final boolean fugaPermitida;
    private final List<String> registro = new ArrayList<>();
    private final Map<Personagem, BonusDeAtaque> bonusDeAtaque = new IdentityHashMap<>();
    private int reducaoDeDano;
    private final Set<Personagem> portadoresProtegidos = Collections.newSetFromMap(new IdentityHashMap<>());
    private boolean tatuAtivadoNesteTurno;
    private int curaDoTatuNoTurno;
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
        int bonus = bonusAtaque(jogador);
        int dano = bonus == 0 ? jogador.atacar(inimigo) : inimigo.receberDano(preverAtaqueBasico());
        registrar(jogador.getNome() + " usou " + jogador.getNomeAtaqueBasico()
                + " e causou " + dano + " de dano!");
        aposGolpeOfensivo(dano);
        aposAcaoDoJogador();
    }

    public void acaoHabilidade(int indice) {
        exigirEstado(EstadoBatalha.ESCOLHA_DO_JOGADOR);
        if (indice < 0 || indice >= jogador.getHabilidades().size()) {
            throw new IllegalArgumentException("Índice de habilidade inválido.");
        }
        ResultadoAcao resultado = jogador.usarHabilidade(indice, inimigo, bonusAtaque(jogador));
        registrar(resultado.getMensagem());
        if (resultado.getEfeito() == ResultadoAcao.Efeito.FALHA) {
            return;
        }
        if (resultado.getEfeito() == ResultadoAcao.Efeito.DANO) {
            aposGolpeOfensivo(resultado.getValor());
        }
        aposAcaoDoJogador();
    }

    private void aposGolpeOfensivo(int dano) {
        consumirGolpeComBonus(dano);
        int percentual = percentualDoAmuleto(jogador, Amuleto.Efeito.CURAR_POR_DANO);
        int recuperou = jogador.curar((int) ((long) dano * percentual / 100));
        if (recuperou > 0) {
            registrar("O Amuleto da Jurema recuperou " + recuperou + " PV de " + jogador.getNome() + ".");
        }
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
        finalizar(EstadoBatalha.FUGA);
        return true;
    }

    public boolean acaoPocao(Inventario inventario, Pocao pocao, Personagem alvo) {
        return acaoPocao(inventario, pocao, alvo, () -> aplicarPocao(pocao, alvo));
    }

    private boolean aplicarPocao(Pocao pocao, Personagem alvo) {
        return switch (pocao.tipo()) {
            case ATAQUE -> {
                bonusDeAtaque.put(alvo, new BonusDeAtaque(pocao.percentual(), Pocao.GOLPES_POR_POCAO_DE_ATAQUE));
                yield true;
            }
            case DEFESA -> {
                reducaoDeDano = pocao.percentual();
                yield true;
            }
            case CURA, REANIMACAO -> UsoDePocao.aplicarRecuperacao(pocao, alvo);
        };
    }

    private int bonusAtaque(Personagem atacante) {
        BonusDeAtaque bonus = bonusDeAtaque.get(atacante);
        int pocao = bonus == null ? 0 : bonus.percentual();
        return pocao + percentualDoAmuleto(atacante, Amuleto.Efeito.BONUS_ATAQUE);
    }

    private void consumirGolpeComBonus(int dano) {
        BonusDeAtaque bonus = bonusDeAtaque.get(jogador);
        if (dano > 0 && bonus != null) {
            if (bonus.golpesRestantes() == 1) {
                bonusDeAtaque.remove(jogador);
            } else {
                bonusDeAtaque.put(jogador, new BonusDeAtaque(bonus.percentual(), bonus.golpesRestantes() - 1));
            }
        }
    }

    public int preverAtaqueBasico() {
        return jogador.preverDanoAtaqueBasico(inimigo, bonusAtaque(jogador));
    }

    public String descreverHabilidade(int indice) {
        var habilidade = jogador.getHabilidades().get(indice);
        if (habilidade instanceof HabilidadeDano ofensiva) {
            return "Dano: " + ofensiva.preverDano(jogador, inimigo, bonusAtaque(jogador));
        }
        return habilidade.descreverEfeito(jogador, inimigo);
    }

    private record BonusDeAtaque(int percentual, int golpesRestantes) {}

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
            chanceDeDuplicarSaque = percentualDoAmuleto(vencedor, Amuleto.Efeito.DUPLICAR_SAQUE);
            registrar(inimigo.getNome() + " foi derrotado!");
            finalizar(EstadoBatalha.VITORIA);
            ganhosXp = ResultadoBatalha.VITORIA.distribuirXp(vencedor, equipeAtiva, getXpDaVitoria());
        } else {
            estado = EstadoBatalha.TURNO_DO_INIMIGO;
        }
    }

    public void executarTurnoDoInimigo() {
        exigirEstado(EstadoBatalha.TURNO_DO_INIMIGO);
        tatuAtivadoNesteTurno = false;
        curaDoTatuNoTurno = 0;
        DecisaoIA decisao = ia.decidir(inimigo, jogador, turno);
        if (decisao.getTipo() == TipoDeDecisao.ATACAR) {
            executarAtaqueBasicoDoInimigo();
        } else {
            int indice = decisao.getIndiceHabilidade();
            var habilidade = inimigo.getHabilidades().get(indice);
            ResultadoAcao resultado = habilidade instanceof HabilidadeDano ofensiva
                    ? ofensiva.executar(inimigo, jogador, 0, reducaoDeDano, this::aplicarDanoNoJogador)
                    : inimigo.usarHabilidade(indice, jogador);
            registrar(resultado.getMensagem());
            if (resultado.getEfeito() == ResultadoAcao.Efeito.FALHA) {
                executarAtaqueBasicoDoInimigo();
            }
        }
        if (tatuAtivadoNesteTurno) {
            registrar("O Amuleto do Tatu protegeu " + jogador.getNome() + " e recuperou " + curaDoTatuNoTurno + " PV.");
        }

        if (!jogador.estaVivo()) {
            registrar(jogador.getNome() + " foi derrotado!");
            if (candidatosParaTroca().isEmpty()) {
                finalizar(EstadoBatalha.DERROTA);
            } else {
                estado = EstadoBatalha.ESCOLHA_DE_SUBSTITUTO;
            }
        } else {
            turno++;
            estado = EstadoBatalha.ESCOLHA_DO_JOGADOR;
        }
    }

    private void finalizar(EstadoBatalha resultado) {
        bonusDeAtaque.clear();
        reducaoDeDano = 0;
        estado = resultado;
    }

    private void executarAtaqueBasicoDoInimigo() {
        int dano = aplicarDanoNoJogador(inimigo.preverDanoAtaqueBasico(jogador, 0, reducaoDeDano));
        registrar(inimigo.getNome() + " usou " + inimigo.getNomeAtaqueBasico()
                + " e causou " + dano + " de dano!");
    }

    private int aplicarDanoNoJogador(int dano) {
        if (dano >= jogador.getPvAtual() && jogador.estaVivo() && !portadoresProtegidos.contains(jogador)) {
            int percentual = percentualDoAmuleto(jogador, Amuleto.Efeito.EVITAR_FATAL);
            if (percentual > 0) {
                portadoresProtegidos.add(jogador);
                tatuAtivadoNesteTurno = true;
                int danoAplicado = jogador.receberDano(jogador.getPvAtual() - 1);
                curaDoTatuNoTurno = jogador.curar((int) ((long) jogador.getPvMaximo() * percentual / 100));
                return danoAplicado;
            }
        }
        return jogador.receberDano(dano);
    }

    private static int percentualDoAmuleto(Personagem aliado, Amuleto.Efeito efeito) {
        return aliado.amuletoEquipado().filter(amuleto -> amuleto.efeito() == efeito)
                .map(Amuleto::percentual).orElse(0);
    }

    public int curaDoTatuNoTurno() {
        return curaDoTatuNoTurno;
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

    public List<ResultadoBatalha.GanhoXp> ganhosXp() {
        return ganhosXp;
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
                ? ResultadoBatalha.VITORIA.xpCompetitivo(inimigo.getXpRecompensa(), dificuldade)
                : 0;
    }

    public boolean liberaPoderNaVitoria() {
        return !revanche && dificuldade == Dificuldade.FACIL;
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
            String item = tabela.sortear(CatalogoDePersonagens.idDe(inimigo), gerador);
            int quantidade = chanceDeDuplicarSaque > 0 && gerador.nextInt(100) < chanceDeDuplicarSaque ? 2 : 1;
            saque = new Saque(item, quantidade);
        }
        return saque;
    }

    public Saque saque() {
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
