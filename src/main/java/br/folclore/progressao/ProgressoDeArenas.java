package br.folclore.progressao;

import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public final class ProgressoDeArenas {
    static final int TOTAL_ENCONTROS = 3;
    private final List<Arena> arenas = List.of(new Arena(), new Arena(), new Arena());

    public Dificuldade selecionada(int indiceArena) {
        return arena(indiceArena).selecionada;
    }

    void selecionar(int indiceArena, Dificuldade dificuldade) {
        arena(indiceArena).selecionada = Objects.requireNonNull(dificuldade, "Dificuldade obrigatória");
    }

    public int fase(int indiceArena, Dificuldade dificuldade) {
        return arena(indiceArena).fases.getOrDefault(Objects.requireNonNull(dificuldade), 0);
    }

    public boolean concluida(int indiceArena, Dificuldade dificuldade) {
        return fase(indiceArena, dificuldade) == TOTAL_ENCONTROS;
    }

    public boolean liberada(int indiceArena, Dificuldade dificuldade) {
        arena(indiceArena);
        return switch (dificuldade) {
            case FACIL -> true;
            case MEDIO -> concluida(indiceArena, Dificuldade.FACIL);
            case DIFICIL -> concluida(indiceArena, Dificuldade.FACIL)
                    && concluida(indiceArena, Dificuldade.MEDIO);
        };
    }

    void guardarFase(int indiceArena, Dificuldade dificuldade, int fase) {
        if (fase < 0 || fase > TOTAL_ENCONTROS) {
            throw new IllegalArgumentException("Fase de arena inválida: " + fase);
        }
        arena(indiceArena).fases.put(Objects.requireNonNull(dificuldade), fase);
    }

    void validarRestauro(int ginasiosVencidos, int pontosDeStatus) {
        int conclusoesSuperiores = 0;
        for (int indice = 0; indice < arenas.size(); indice++) {
            if (concluida(indice, Dificuldade.FACIL) != (indice < ginasiosVencidos)) {
                throw new IllegalArgumentException("Conclusão no Fácil incompatível com a campanha na arena " + indice);
            }
            for (Dificuldade dificuldade : Dificuldade.values()) {
                if (fase(indice, dificuldade) > 0 && (indice > ginasiosVencidos || !liberada(indice, dificuldade))) {
                    throw new IllegalArgumentException("Fase registrada em arena ou dificuldade bloqueada: " + indice);
                }
                if (dificuldade != Dificuldade.FACIL && concluida(indice, dificuldade)) {
                    conclusoesSuperiores++;
                }
            }
        }
        if (pontosDeStatus > conclusoesSuperiores) {
            throw new IllegalArgumentException("Saldo de pontos incompatível com as arenas concluídas.");
        }
    }

    private Arena arena(int indiceArena) {
        if (indiceArena < 0 || indiceArena >= arenas.size()) {
            throw new IllegalArgumentException("Índice de arena inválido: " + indiceArena);
        }
        return arenas.get(indiceArena);
    }

    private static final class Arena {
        private Dificuldade selecionada = Dificuldade.FACIL;
        private final EnumMap<Dificuldade, Integer> fases = new EnumMap<>(Dificuldade.class);
    }
}
