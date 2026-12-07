package br.folclore.itens;

import br.folclore.modelo.Personagem;
import java.util.function.BooleanSupplier;

public final class UsoDePocao {
    private UsoDePocao() {}

    public static boolean consumirRecuperacao(Inventario inventario, Pocao pocao, Personagem alvo) {
        return consumir(inventario, pocao, () -> aplicarRecuperacao(pocao, alvo));
    }

    public static boolean consumir(Inventario inventario, Pocao pocao, BooleanSupplier aplicar) {
        synchronized (inventario) {
            if (inventario.quantidade(pocao.id()) == 0 || !aplicar.getAsBoolean()) {
                return false;
            }
            return inventario.retirar(pocao.id(), 1);
        }
    }

    public static boolean aplicarRecuperacao(Pocao pocao, Personagem alvo) {
        if (alvo == null) {
            return false;
        }
        boolean podeRecuperar = switch (pocao.tipo()) {
            case CURA -> alvo.estaVivo();
            case REANIMACAO -> !alvo.estaVivo();
            case ATAQUE, DEFESA -> false;
        };
        return podeRecuperar && alvo.curarPercentualDaVidaMaxima(pocao.percentual()) > 0;
    }
}
