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

    void guardarFase(int indiceArena, Dificuldade dificuldade, int fase) {
        if (fase < 0 || fase > TOTAL_ENCONTROS) {
            throw new IllegalArgumentException("Fase de arena inválida: " + fase);
        }
        arena(indiceArena).fases.put(Objects.requireNonNull(dificuldade), fase);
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
