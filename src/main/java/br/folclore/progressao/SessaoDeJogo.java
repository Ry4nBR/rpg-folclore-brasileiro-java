package br.folclore.progressao;

import br.folclore.batalha.Batalha;
import br.folclore.batalha.ResultadoBatalha;
import br.folclore.exploracao.EstadoExploracao;
import br.folclore.itens.Amuleto;
import br.folclore.itens.CatalogoDeAmuletos;
import br.folclore.itens.CatalogoDePocoes;
import br.folclore.itens.Inventario;
import br.folclore.itens.Loja;
import br.folclore.itens.Pocao;
import br.folclore.itens.TabelaDeItensDeOponente;
import br.folclore.modelo.Atributo;
import br.folclore.modelo.CatalogoDeHerois;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

public class SessaoDeJogo {
    private static final int TOTAL_ARENAS = 3;
    private static final CatalogoDePocoes POCOES = new CatalogoDePocoes();
    private static final CatalogoDeAmuletos AMULETOS = new CatalogoDeAmuletos();
    private static final TabelaDeItensDeOponente ITENS_DOS_OPONENTES = new TabelaDeItensDeOponente(POCOES);
    private static final Loja LOJA_DA_CUCA = new Loja(POCOES);
    private final Equipe equipe;
    private final ElencoDoJogador elenco;
    private final Inventario inventario = new Inventario();
    private final ProgressoDeArenas progressoDeArenas = new ProgressoDeArenas();
    private final Map<Tentativa, Ginasio> tentativas = new HashMap<>();
    private int ginasiosVencidos = 0;
    private int encontrosVencidos = 0;
    private int pontosDeStatus;
    private int moedas;
    private Ginasio ginasioAtual;
    private int indiceArenaAtual = -1;
    private Dificuldade dificuldadeDaTentativa = Dificuldade.FACIL;
    private String avatarSalvo;
    private EstadoExploracao exploracao;

    public SessaoDeJogo(Equipe equipe) {
        this(equipe, new ElencoDoJogador());
    }

    private SessaoDeJogo(Equipe equipe, ElencoDoJogador elenco) {
        if (equipe == null) {
            throw new IllegalArgumentException("A equipe não pode ser nula.");
        }

        this.equipe = equipe;
        this.elenco = elenco;
        equipe.getMembros().forEach(elenco::registrar);
        equipe.vincularAoElenco(elenco);
        avatarSalvo = elenco.idsDisponiveis().stream().filter(CatalogoDeHerois::inicial).findFirst().orElse(null);
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public ElencoDoJogador elenco() {
        return elenco;
    }

    public void vincularExploracao(EstadoExploracao estado) {
        if (elenco.aliado(estado.avatarId()).isEmpty()) {
            throw new IllegalArgumentException("O avatar precisa estar desbloqueado: " + estado.avatarId());
        }
        exploracao = estado;
    }

    public String avatarId() {
        return exploracao == null ? avatarSalvo : exploracao.avatarId();
    }

    public Inventario inventario() {
        return inventario;
    }

    public List<Amuleto> amuletosDisponiveis() {
        return AMULETOS.todos();
    }

    public synchronized boolean equiparAmuleto(String aliadoId, String amuletoId) {
        var aliado = elenco.aliado(aliadoId).orElse(null);
        var novo = AMULETOS.buscar(amuletoId).orElse(null);
        if (aliado == null || novo == null) {
            return false;
        }
        String anterior = aliado.amuletoEquipado().map(Amuleto::id).orElse(null);
        if (!inventario.trocarUnidade(novo.id(), anterior)) {
            return false;
        }
        aliado.definirAmuleto(novo);
        return true;
    }

    public synchronized boolean retirarAmuleto(String aliadoId) {
        var aliado = elenco.aliado(aliadoId).orElse(null);
        var anterior = aliado == null ? null : aliado.amuletoEquipado().orElse(null);
        if (anterior == null || !inventario.trocarUnidade(null, anterior.id())) {
            return false;
        }
        aliado.definirAmuleto(null);
        return true;
    }

    public int moedas() {
        return moedas;
    }

    public List<Pocao> pocoesDaLoja() {
        return LOJA_DA_CUCA.produtos();
    }

    public synchronized Loja.Resultado comprarPocao(String id, int quantidade) {
        Loja.Resultado resultado = LOJA_DA_CUCA.comprar(inventario, moedas, id, quantidade);
        moedas = resultado.saldo();
        return resultado;
    }

    public boolean creditarVitoria(Batalha batalha) {
        return creditarVitoria(batalha, RandomGenerator.getDefault());
    }

    public Batalha.Saque prepararSaque(Batalha batalha) {
        return batalha.prepararSaque(ITENS_DOS_OPONENTES, RandomGenerator.getDefault());
    }

    public synchronized boolean creditarVitoria(Batalha batalha, RandomGenerator gerador) {
        int premio = batalha.moedasPendentes();
        if (premio == 0 || !equipe.getMembros().contains(batalha.vencedor())) {
            return false;
        }
        int novoSaldo = Math.addExact(moedas, premio);
        Batalha.Saque saque = batalha.prepararSaque(ITENS_DOS_OPONENTES, gerador);
        inventario.adicionar(saque.itemId(), saque.quantidade());
        moedas = novoSaldo;
        batalha.marcarRecompensaEntregue();
        return true;
    }

    public boolean incluirNaEquipe(String id) {
        return elenco.aliado(id).map(equipe::recrutar).orElse(false);
    }

    public boolean removerDaEquipe(String id) {
        return elenco.aliado(id).map(equipe::remover).orElse(false);
    }

    public int getGinasiosVencidos() {
        return ginasiosVencidos;
    }

    public int getEncontrosVencidos() {
        return encontrosVencidos;
    }

    public int pontosDeStatus() {
        return pontosDeStatus;
    }

    public synchronized boolean gastarPontoDeStatus(Personagem alvo, Atributo atributo) {
        if (pontosDeStatus <= 0 || atributo == null || !equipe.getMembros().contains(alvo)) {
            return false;
        }
        alvo.aplicarMelhoriaDeAtributo(atributo);
        pontosDeStatus--;
        return true;
    }

    public Ginasio getGinasioAtual() {
        return ginasioAtual;
    }

    public ProgressoDeArenas progressoDeArenas() {
        return progressoDeArenas;
    }

    public Dificuldade dificuldadeDaTentativa() {
        return dificuldadeDaTentativa;
    }

    public boolean selecionarDificuldade(int indiceArena, Dificuldade dificuldade) {
        if (!progressoDeArenas.liberada(indiceArena, dificuldade)) {
            return false;
        }
        progressoDeArenas.selecionar(indiceArena, dificuldade);
        return true;
    }

    public boolean portaLiberada(int indiceGinasio) {
        return indiceGinasio >= 0
                && indiceGinasio < TOTAL_ARENAS
                && indiceGinasio <= ginasiosVencidos;
    }

    public String motivoPortaTrancada(int indiceGinasio) {
        if (portaLiberada(indiceGinasio)) {
            return null;
        }
        return switch (indiceGinasio) {
            case 1 -> "Vença o Ginásio do Fogo para abrir esta porta.";
            case 2 -> "Vença o Ginásio da Planta para abrir esta porta.";
            default -> "A porta do ginásio está trancada.";
        };
    }

    public void entrarNoGinasio(int indice) {
        visitarArena(indice);
    }

    public void visitarArena(int indice) {
        if (!portaLiberada(indice)) {
            throw new IllegalStateException(motivoPortaTrancada(indice));
        }
        Dificuldade modo = progressoDeArenas.selecionada(indice);
        Tentativa tentativa = new Tentativa(indice, modo);
        ginasioAtual = tentativas.computeIfAbsent(tentativa,
                chave -> CatalogoDeGinasios.criarArena(chave.arena(), chave.dificuldade()));
        indiceArenaAtual = indice;
        dificuldadeDaTentativa = modo;
        encontrosVencidos = progressoDeArenas.fase(indice, modo);
    }

    public Personagem getProximoEncontro() {
        if (ginasioAtual == null || encontrosVencidos >= ginasioAtual.getTotalDeEncontros()) {
            return null;
        }

        return ginasioAtual.getEncontros().get(encontrosVencidos);
    }

    public boolean registrarVitoriaNoEncontro() {
        return registrarVitoriaNoEncontro(equipe.getTitular());
    }

    public boolean registrarVitoriaNoEncontro(Personagem vencedor) {
        Personagem oponente = getProximoEncontro();
        int xp = oponente == null ? 0 : ResultadoBatalha.VITORIA.xpCompetitivo(
                oponente.getXpRecompensa(), dificuldadeDaTentativa);
        return registrarVitoria(vencedor, ResultadoBatalha.VITORIA.distribuirXp(vencedor, equipe.getMembros(), xp));
    }

    public boolean registrarVitoriaNoEncontro(Batalha batalha) {
        if (batalha.getInimigo() != getProximoEncontro() || batalha.getXpDaVitoria() <= 0) {
            throw new IllegalArgumentException("A vitória não corresponde ao encontro atual.");
        }
        return registrarVitoria(batalha.vencedor(), batalha.ganhosXp());
    }

    private boolean registrarVitoria(Personagem vencedor, List<ResultadoBatalha.GanhoXp> ganhos) {
        if (ginasioAtual == null || encontrosVencidos >= ginasioAtual.getTotalDeEncontros()) {
            throw new IllegalStateException("Não há encontro ativo para registrar como vitória.");
        }
        if (!equipe.getMembros().contains(vencedor)
                || ganhos.stream().anyMatch(ganho -> !equipe.getMembros().contains(ganho.aliado()))) {
            throw new IllegalArgumentException("Só a equipe ativa pode receber XP de batalha.");
        }

        Personagem inimigoDerrotado = getProximoEncontro();
        ganhos.forEach(ganho -> ganho.aliado().ganharExperiencia(ganho.quantidade()));
        if (dificuldadeDaTentativa == Dificuldade.FACIL) {
            vencedor.liberarPoder(inimigoDerrotado.getHabilidades().get(0));
        }
        guardarFaseDaTentativa(encontrosVencidos + 1);
        if (encontrosVencidos == ginasioAtual.getTotalDeEncontros()) {
            if (dificuldadeDaTentativa != Dificuldade.FACIL) {
                pontosDeStatus++;
            } else if (indiceArenaAtual == ginasiosVencidos) {
                avancarCampanha();
            }
            return true;
        }

        return false;
    }

    private void avancarCampanha() {
        ginasiosVencidos++;
        desbloquearAdversarios(ginasioAtual);
        if (ginasiosVencidos < TOTAL_ARENAS) {
            for (Personagem inicial : CatalogoDeHerois.criarTodos()) {
                boolean jaRecrutado = equipe.getMembros().stream()
                        .anyMatch(membro -> membro.getNome().equals(inicial.getNome()));
                if (!jaRecrutado) {
                    equipe.recrutar(elenco.registrar(inicial));
                    break;
                }
            }
        }
        equipe.desbloquearSlotParaTodos();
    }

    private void desbloquearAdversarios(Ginasio ginasio) {
        for (Personagem adversario : ginasio.getEncontros()) {
            elenco.desbloquear(CatalogoDePersonagens.idDe(adversario));
        }
    }

    public void registrarDerrota() {
        if (getProximoEncontro() == null) {
            throw new IllegalStateException("Não há ginásio atual para reiniciar.");
        }

        equipe.revigorarTodos();
        guardarFaseDaTentativa(0);
        ginasioAtual = CatalogoDeGinasios.criarArena(indiceArenaAtual, dificuldadeDaTentativa);
        tentativas.put(new Tentativa(indiceArenaAtual, dificuldadeDaTentativa), ginasioAtual);
    }

    private void guardarFaseDaTentativa(int fase) {
        progressoDeArenas.guardarFase(indiceArenaAtual, dificuldadeDaTentativa, fase);
        encontrosVencidos = fase;
    }

    public boolean jogoConcluido() {
        return ginasiosVencidos == 3;
    }

    public boolean podeDisputarRevanche(int arena) {
        return jogoConcluido() && indiceArenaAtual == arena
                && progressoDeArenas.concluida(arena, dificuldadeDaTentativa);
    }

    public Personagem criarOponenteDeRevanche(int arena, int encontro) {
        if (!podeDisputarRevanche(arena) || encontro < 0 || encontro >= ProgressoDeArenas.TOTAL_ENCONTROS) {
            throw new IllegalStateException("Revanche indisponível.");
        }
        return CatalogoDeGinasios.criarArena(arena, dificuldadeDaTentativa).getEncontros().get(encontro);
    }

    public synchronized Map<String, String> exportarEstado() {
        Map<String, String> estado = new LinkedHashMap<>();
        estado.put("ginasios_vencidos", Integer.toString(ginasiosVencidos));
        estado.put("pontos_de_status", Integer.toString(pontosDeStatus));
        estado.put("moedas", Integer.toString(moedas));
        inventario.quantidades().forEach((id, quantidade) -> estado.put("item." + id, Integer.toString(quantidade)));
        exportarElenco(estado);
        for (int arena = 0; arena < TOTAL_ARENAS; arena++) {
            String prefixo = "arena." + arena + ".";
            estado.put(prefixo + "dificuldade", progressoDeArenas.selecionada(arena).id());
            for (Dificuldade modo : Dificuldade.values()) {
                estado.put(prefixo + "fase." + modo.id(), Integer.toString(progressoDeArenas.fase(arena, modo)));
            }
        }
        return estado;
    }

    private void exportarElenco(Map<String, String> estado) {
        List<String> ids = elenco.idsDisponiveis();
        estado.put("elenco.ids", String.join(",", ids));
        estado.put("equipe.ids", String.join(",", equipe.getMembros().stream()
                .map(CatalogoDePersonagens::idDe).toList()));
        estado.put("equipe.titular", CatalogoDePersonagens.idDe(equipe.getTitular()));
        if (avatarId() != null) {
            estado.put("avatar", avatarId());
        }
        for (String id : ids) {
            Personagem aliado = elenco.aliado(id).orElseThrow();
            String prefixo = "aliado." + id + ".";
            aliado.exportarEstado().forEach((chave, valor) -> estado.put(prefixo + chave, valor));
            aliado.amuletoEquipado().ifPresent(amuleto -> estado.put(prefixo + "amuleto", amuleto.id()));
        }
    }

    public static SessaoDeJogo restaurar(Map<String, String> dados) {
        if (dados == null) {
            throw new IllegalArgumentException("O estado da sessão não pode ser nulo.");
        }

        int ginasiosSalvos = lerInteiro(dados, "ginasios_vencidos");
        if (ginasiosSalvos < 0 || ginasiosSalvos > 3) {
            throw new IllegalArgumentException("A quantidade de ginásios vencidos não é válida.");
        }
        boolean elencoSalvo = dados.containsKey("elenco.ids");
        if ("2".equals(dados.get("versao_save")) && (!elencoSalvo || !dados.containsKey("avatar"))) {
            throw new IllegalArgumentException("Elenco ou avatar ausente no save v2.");
        }
        SessaoDeJogo sessao = elencoSalvo ? restaurarElenco(dados) : restaurarEquipeLegada(dados);
        sessao.ginasiosVencidos = ginasiosSalvos;
        if (dados.containsKey("pontos_de_status")) {
            sessao.pontosDeStatus = lerInteiro(dados, "pontos_de_status");
            if (sessao.pontosDeStatus < 0) {
                throw new IllegalArgumentException("O saldo de pontos de status não pode ser negativo.");
            }
        }
        sessao.restaurarFases(dados);
        sessao.progressoDeArenas.validarRestauro(ginasiosSalvos, sessao.pontosDeStatus);
        sessao.restaurarInventario(dados);
        if (!elencoSalvo) {
            sessao.restaurarIniciaisDesbloqueados();
            for (int arena = 0; arena < TOTAL_ARENAS; arena++) {
                if (sessao.progressoDeArenas.concluida(arena, Dificuldade.FACIL)) {
                    sessao.desbloquearAdversarios(CatalogoDeGinasios.criarArena(arena, Dificuldade.FACIL));
                }
            }
        }
        return sessao;
    }

    private void restaurarIniciaisDesbloqueados() {
        int totalEsperado = Math.min(3, 1 + ginasiosVencidos);
        long disponiveis = elenco.idsDisponiveis().stream().filter(CatalogoDeHerois::inicial).count();
        for (Personagem inicial : CatalogoDeHerois.criarTodos()) {
            String id = CatalogoDePersonagens.idDe(inicial);
            if (disponiveis < totalEsperado && elenco.aliado(id).isEmpty()) {
                elenco.registrar(inicial);
                disponiveis++;
            }
        }
    }

    private void restaurarInventario(Map<String, String> dados) {
        moedas = dados.containsKey("moedas") ? lerInteiro(dados, "moedas") : 0;
        if (moedas < 0) {
            throw new IllegalArgumentException("O saldo de moedas não pode ser negativo.");
        }
        String prefixo = "item.";
        for (String chave : dados.keySet()) {
            if (!chave.startsWith(prefixo)) {
                continue;
            }
            String id = chave.substring(prefixo.length());
            if (POCOES.buscar(id).isEmpty() && AMULETOS.buscar(id).isEmpty()) {
                throw new IllegalArgumentException("Item desconhecido no save: " + id);
            }
            int quantidade = lerInteiro(dados, chave);
            if (quantidade <= 0) {
                throw new IllegalArgumentException("Quantidade inválida no save: " + id);
            }
            inventario.adicionar(id, quantidade);
        }
    }

    private static SessaoDeJogo restaurarElenco(Map<String, String> dados) {
        ElencoDoJogador elenco = new ElencoDoJogador();
        for (String id : lerIds(dados, "elenco.ids")) {
            if (elenco.aliado(id).isPresent()) {
                throw new IllegalArgumentException("Aliado duplicado: " + id);
            }
            Personagem aliado = elenco.desbloquear(id);
            Map<String, String> estadoAliado = lerGrupo(dados, "aliado." + id + ".");
            aliado.restaurarEstado(estadoAliado);
            String item = estadoAliado.get("amuleto");
            if (item != null) {
                aliado.definirAmuleto(AMULETOS.buscar(item).orElseThrow(
                        () -> new IllegalArgumentException("Amuleto inválido para " + id + ": " + item)));
            }
        }
        List<String> ativos = lerIds(dados, "equipe.ids");
        if (ativos.isEmpty() || ativos.size() > Equipe.MAX_VAGAS || ativos.stream().distinct().count() != ativos.size()) {
            throw new IllegalArgumentException("IDs da equipe inválidos.");
        }
        List<Personagem> membros = ativos.stream().map(id -> elenco.aliado(id)
                .orElseThrow(() -> new IllegalArgumentException("Membro fora do elenco: " + id))).toList();
        Equipe equipe = new Equipe(membros.get(0));
        membros.subList(1, membros.size()).forEach(equipe::recrutar);
        equipe.restaurarIndiceTitular(ativos.indexOf(dados.get("equipe.titular")));
        SessaoDeJogo sessao = new SessaoDeJogo(equipe, elenco);
        String avatar = dados.get("avatar");
        if (avatar != null && (!CatalogoDeHerois.inicial(avatar) || elenco.aliado(avatar).isEmpty())) {
            throw new IllegalArgumentException("Avatar salvo inválido: " + avatar);
        }
        sessao.avatarSalvo = avatar == null ? sessao.avatarSalvo : avatar;
        return sessao;
    }

    private static List<String> lerIds(Map<String, String> dados, String chave) {
        String valor = dados.get(chave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Lista de IDs ausente: " + chave);
        }
        return List.of(valor.split(",", -1));
    }

    private static SessaoDeJogo restaurarEquipeLegada(Map<String, String> dados) {
        int indiceTitularSalvo = lerInteiro(dados, "indice_titular");
        int totalMembrosSalvo = lerInteiro(dados, "total_membros");
        if (totalMembrosSalvo < 1 || totalMembrosSalvo > Equipe.MAX_VAGAS) {
            throw new IllegalArgumentException("A quantidade de membros salva não é válida.");
        }
        if (indiceTitularSalvo < 0 || indiceTitularSalvo >= totalMembrosSalvo) {
            throw new IllegalArgumentException("O índice do titular salvo não é válido.");
        }

        Equipe equipeRestaurada = null;
        for (int i = 0; i < totalMembrosSalvo; i++) {
            Map<String, String> estadoMembro = lerGrupo(dados, "membro." + i + ".");

            String nome = estadoMembro.get("nome");
            if (nome == null) {
                throw new IllegalArgumentException("O nome do membro " + i + " está ausente.");
            }
            String id = estadoMembro.get("id");
            Personagem membro = id == null ? CatalogoDeHerois.criarPorNome(nome) : CatalogoDePersonagens.criar(id);
            membro.restaurarEstado(estadoMembro);
            if (equipeRestaurada == null) {
                equipeRestaurada = new Equipe(membro);
            } else if (!equipeRestaurada.recrutar(membro)) {
                throw new IllegalArgumentException("A equipe salva contém membros duplicados.");
            }
        }

        equipeRestaurada.restaurarIndiceTitular(indiceTitularSalvo);
        return new SessaoDeJogo(equipeRestaurada);
    }

    private static Map<String, String> lerGrupo(Map<String, String> dados, String prefixo) {
        Map<String, String> grupo = new LinkedHashMap<>();
        dados.forEach((chave, valor) -> {
            if (chave.startsWith(prefixo)) {
                grupo.put(chave.substring(prefixo.length()), valor);
            }
        });
        return grupo;
    }

    private void restaurarFases(Map<String, String> dados) {
        for (int arena = 0; arena < TOTAL_ARENAS; arena++) {
            String prefixo = "arena." + arena + ".";
            String selecao = dados.getOrDefault(prefixo + "dificuldade", Dificuldade.FACIL.id());
            for (Dificuldade modo : Dificuldade.values()) {
                String chave = prefixo + "fase." + modo.id();
                if (dados.containsKey(chave)) {
                    progressoDeArenas.guardarFase(arena, modo, lerInteiro(dados, chave));
                } else if (modo == Dificuldade.FACIL && arena < ginasiosVencidos) {
                    progressoDeArenas.guardarFase(arena, modo, ProgressoDeArenas.TOTAL_ENCONTROS);
                }
            }
            if (!selecionarDificuldade(arena, Dificuldade.porId(selecao))) {
                throw new IllegalArgumentException("Dificuldade bloqueada no save da arena " + arena);
            }
        }
    }

    private record Tentativa(int arena, Dificuldade dificuldade) {}

    private static int lerInteiro(Map<String, String> dados, String chave) {
        String valor = dados.get(chave);
        if (valor == null) {
            throw new IllegalArgumentException("O campo obrigatório '" + chave + "' está ausente.");
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo '" + chave + "' não contém um inteiro válido.", e);
        }
    }
}
