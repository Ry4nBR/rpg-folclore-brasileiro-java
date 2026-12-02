package br.folclore.progressao;

import br.folclore.modelo.CatalogoDeHerois;
import br.folclore.modelo.Personagem;
import java.util.LinkedHashMap;
import java.util.Map;

public class SessaoDeJogo {
    private final Equipe equipe;
    private final ProgressoDeArenas progressoDeArenas = new ProgressoDeArenas();
    private int ginasiosVencidos = 0;
    private int encontrosVencidos = 0;
    private Ginasio ginasioAtual;
    private int indiceArenaAtual = -1;
    private Dificuldade dificuldadeDaTentativa = Dificuldade.FACIL;

    public SessaoDeJogo(Equipe equipe) {
        if (equipe == null) {
            throw new IllegalArgumentException("A equipe não pode ser nula.");
        }

        this.equipe = equipe;
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public int getGinasiosVencidos() {
        return ginasiosVencidos;
    }

    public int getEncontrosVencidos() {
        return encontrosVencidos;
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

    public boolean portaLiberada(int indiceGinasio) {
        return indiceGinasio >= 0
                && indiceGinasio < 3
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
        if (!portaLiberada(indice)) {
            throw new IllegalStateException("A porta do ginásio está trancada.");
        }

        ginasioAtual = switch (indice) {
            case 0 -> CatalogoDeGinasios.criarGinasioDeFogo();
            case 1 -> CatalogoDeGinasios.criarGinasioDePlanta();
            case 2 -> CatalogoDeGinasios.criarGinasioDeAgua();
            default -> throw new IllegalArgumentException("Índice de ginásio inválido.");
        };
        indiceArenaAtual = indice;
        dificuldadeDaTentativa = Dificuldade.FACIL;
        guardarFaseDaTentativa(0);
    }

    public Personagem getProximoEncontro() {
        if (ginasioAtual == null || encontrosVencidos >= ginasioAtual.getTotalDeEncontros()) {
            return null;
        }

        return ginasioAtual.getEncontros().get(encontrosVencidos);
    }

    public boolean registrarVitoriaNoEncontro() {
        if (ginasioAtual == null || encontrosVencidos >= ginasioAtual.getTotalDeEncontros()) {
            throw new IllegalStateException("Não há encontro ativo para registrar como vitória.");
        }

        Personagem inimigoDerrotado = getProximoEncontro();
        equipe.getTitular().ganharExperiencia(inimigoDerrotado.getXpRecompensa());
        equipe.getTitular().liberarPoder(inimigoDerrotado.getHabilidades().get(0));
        guardarFaseDaTentativa(encontrosVencidos + 1);
        if (encontrosVencidos == ginasioAtual.getTotalDeEncontros()) {
            ginasiosVencidos++;
            if (ginasiosVencidos == 1 || ginasiosVencidos == 2) {
                for (Personagem inicial : CatalogoDeHerois.criarTodos()) {
                    boolean jaRecrutado = equipe.getMembros().stream()
                            .anyMatch(membro -> membro.getNome().equals(inicial.getNome()));
                    if (!jaRecrutado) {
                        equipe.recrutar(inicial);
                        break;
                    }
                }
            }
            equipe.desbloquearSlotParaTodos();
            return true;
        }

        return false;
    }

    public void registrarDerrota() {
        if (ginasioAtual == null) {
            throw new IllegalStateException("Não há ginásio atual para reiniciar.");
        }

        Ginasio ginasioReiniciado = switch (ginasioAtual.getElemento()) {
            case FOGO -> CatalogoDeGinasios.criarGinasioDeFogo();
            case PLANTA -> CatalogoDeGinasios.criarGinasioDePlanta();
            case AGUA -> CatalogoDeGinasios.criarGinasioDeAgua();
            default -> throw new IllegalStateException("O elemento do ginásio atual não é válido.");
        };

        equipe.revigorarTodos();
        guardarFaseDaTentativa(0);
        ginasioAtual = ginasioReiniciado;
    }

    private void guardarFaseDaTentativa(int fase) {
        progressoDeArenas.guardarFase(indiceArenaAtual, dificuldadeDaTentativa, fase);
        encontrosVencidos = fase;
    }

    public boolean jogoConcluido() {
        return ginasiosVencidos == 3;
    }

    public Map<String, String> exportarEstado() {
        Map<String, String> estado = new LinkedHashMap<>();
        estado.put("ginasios_vencidos", Integer.toString(ginasiosVencidos));
        estado.put("indice_titular", Integer.toString(equipe.getMembros().indexOf(equipe.getTitular())));
        estado.put("total_membros", Integer.toString(equipe.getMembros().size()));
        for (int i = 0; i < equipe.getMembros().size(); i++) {
            Map<String, String> estadoMembro = equipe.getMembros().get(i).exportarEstado();
            for (Map.Entry<String, String> entrada : estadoMembro.entrySet()) {
                estado.put("membro." + i + "." + entrada.getKey(), entrada.getValue());
            }
        }
        return estado;
    }

    public static SessaoDeJogo restaurar(Map<String, String> dados) {
        if (dados == null) {
            throw new IllegalArgumentException("O estado da sessão não pode ser nulo.");
        }

        int ginasiosSalvos = lerInteiro(dados, "ginasios_vencidos");
        int indiceTitularSalvo = lerInteiro(dados, "indice_titular");
        int totalMembrosSalvo = lerInteiro(dados, "total_membros");
        if (ginasiosSalvos < 0 || ginasiosSalvos > 3) {
            throw new IllegalArgumentException("A quantidade de ginásios vencidos não é válida.");
        }
        if (totalMembrosSalvo < 1 || totalMembrosSalvo > Equipe.MAX_VAGAS) {
            throw new IllegalArgumentException("A quantidade de membros salva não é válida.");
        }
        if (indiceTitularSalvo < 0 || indiceTitularSalvo >= totalMembrosSalvo) {
            throw new IllegalArgumentException("O índice do titular salvo não é válido.");
        }

        Equipe equipeRestaurada = null;
        for (int i = 0; i < totalMembrosSalvo; i++) {
            String prefixo = "membro." + i + ".";
            Map<String, String> estadoMembro = new LinkedHashMap<>();
            for (Map.Entry<String, String> entrada : dados.entrySet()) {
                if (entrada.getKey().startsWith(prefixo)) {
                    estadoMembro.put(entrada.getKey().substring(prefixo.length()), entrada.getValue());
                }
            }

            String nome = estadoMembro.get("nome");
            if (nome == null) {
                throw new IllegalArgumentException("O nome do membro " + i + " está ausente.");
            }
            Personagem membro = CatalogoDeHerois.criarPorNome(nome);
            membro.restaurarEstado(estadoMembro);
            if (equipeRestaurada == null) {
                equipeRestaurada = new Equipe(membro);
            } else if (!equipeRestaurada.recrutar(membro)) {
                throw new IllegalArgumentException("A equipe salva contém membros duplicados.");
            }
        }

        equipeRestaurada.restaurarIndiceTitular(indiceTitularSalvo);
        SessaoDeJogo sessao = new SessaoDeJogo(equipeRestaurada);
        sessao.ginasiosVencidos = ginasiosSalvos;
        return sessao;
    }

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
