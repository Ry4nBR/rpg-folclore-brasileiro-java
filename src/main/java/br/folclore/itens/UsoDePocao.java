package br.folclore.itens;

import br.folclore.modelo.Personagem;
import java.util.function.BooleanSupplier;

public final class UsoDePocao {
    private UsoDePocao() {}

    public static boolean consumir(Inventario inventario, Pocao pocao, BooleanSupplier aplicar) {
        synchronized (inventario) {
            if (inventario.quantidade(pocao.id()) == 0 || !aplicar.getAsBoolean()) {
                return false;
            }
            return inventario.retirar(pocao.id(), 1);
        }
    }

    public static boolean aplicarRecuperacao(Pocao pocao, Personagem alvo) {
        return alvo != null && pocao.tipo() == Pocao.Tipo.CURA && alvo.estaVivo()
                && alvo.curarPercentualDaVidaMaxima(pocao.percentual()) > 0;
    }
}
