package br.folclore.modelo;

public record ProgressaoDeNivel(long xpAcumulado) {
    public static final int NIVEL_MAXIMO = 15;

    public ProgressaoDeNivel {
        if (xpAcumulado < 0) {
            throw new IllegalArgumentException("O XP acumulado não pode ser negativo.");
        }
    }

    public int nivel() {
        int nivel = 1;
        while (nivel < NIVEL_MAXIMO && xpAcumulado >= xpNecessarioParaNivel(nivel + 1)) {
            nivel++;
        }
        return nivel;
    }

    public boolean nivelMaximo() {
        return nivel() == NIVEL_MAXIMO;
    }

    public int xpNoNivel() {
        int nivel = nivel();
        return nivel == NIVEL_MAXIMO ? 0 : (int) (xpAcumulado - xpNecessarioParaNivel(nivel));
    }

    public int custoDoProximoNivel() {
        int nivel = nivel();
        return nivel == NIVEL_MAXIMO ? 0 : 10 * nivel;
    }

    public ProgressaoDeNivel comGanho(int experiencia) {
        if (experiencia < 0) {
            throw new IllegalArgumentException("O ganho de XP não pode ser negativo.");
        }
        return new ProgressaoDeNivel(Math.addExact(xpAcumulado, experiencia));
    }

    public static int xpNecessarioParaNivel(int nivel) {
        if (nivel < 1 || nivel > NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Nível inválido: " + nivel);
        }
        return 5 * nivel * (nivel - 1);
    }
}
