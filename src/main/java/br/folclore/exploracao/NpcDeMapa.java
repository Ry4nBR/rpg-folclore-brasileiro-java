package br.folclore.exploracao;

import java.awt.Rectangle;
import java.util.Objects;

public record NpcDeMapa(String id, int x, int y, Direcao direcao, RegiaoDeInteracao regiao,
                        int indiceEncontro, RepositorioDeSpritesDeExploracao.PoseEstatica pose) {
    public NpcDeMapa {
        if (id == null || !id.matches("[a-z0-9_]+") || x < 0 || y < 0
                || indiceEncontro < -1 || indiceEncontro > 2 || regiao == null
                || regiao.tipo() != RegiaoDeInteracao.Tipo.NPC) {
            throw new IllegalArgumentException("NPC inválido: " + id);
        }
        Objects.requireNonNull(direcao);
        Objects.requireNonNull(pose);
    }

    public Rectangle areaDosPes() {
        // Base fisica do personagem, sem bloquear a cabeca e impedir passar por tras.
        return new Rectangle(x - 11, y - 6, 22, 10);
    }
}
