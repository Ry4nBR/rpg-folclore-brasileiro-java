package br.folclore.batalha;

import br.folclore.itens.Amuleto;
import br.folclore.modelo.Personagem;
import br.folclore.progressao.Dificuldade;
import java.util.ArrayList;
import java.util.List;

public enum ResultadoBatalha {
    VITORIA,
    DERROTA,
    FUGA;

    public int xpCompetitivo(int xpBase, Dificuldade dificuldade) {
        return this == VITORIA ? Math.multiplyExact(xpBase, dificuldade.parametros().multiplicadorRecompensa()) : 0;
    }

    public List<GanhoXp> distribuirXp(Personagem vencedor, List<Personagem> equipe, int xp) {
        if (this != VITORIA || vencedor == null || xp <= 0) {
            return List.of();
        }
        List<GanhoXp> ganhos = new ArrayList<>();
        ganhos.add(ganho(vencedor, xp));
        for (Personagem aliado : equipe) {
            int percentual = aliado.amuletoEquipado().filter(item -> item.efeito() == Amuleto.Efeito.COMPARTILHAR_XP)
                    .map(Amuleto::percentual).orElse(0);
            int compartilhado = (int) ((long) xp * percentual / 100);
            if (aliado != vencedor && compartilhado > 0) {
                ganhos.add(ganho(aliado, compartilhado));
            }
        }
        return List.copyOf(ganhos);
    }

    private static GanhoXp ganho(Personagem aliado, int quantidade) {
        var nivel = aliado.progressaoDeNivel();
        return new GanhoXp(aliado, quantidade, nivel.nivel(), nivel.comGanho(quantidade).nivel());
    }

    public record GanhoXp(Personagem aliado, int quantidade, int nivelAntes, int nivelDepois) {}
}
