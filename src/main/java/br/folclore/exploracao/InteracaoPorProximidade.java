package br.folclore.exploracao;

import java.awt.Rectangle;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class InteracaoPorProximidade {
    public static final int ALCANCE = 18;

    private InteracaoPorProximidade() {}

    public static Optional<RegiaoDeInteracao> encontrar(DefinicaoMapa mapa, List<NpcDeMapa> npcs,
                                                       double x, double y) {
        return mapa.regioes().stream()
                .filter(regiao -> distancia(regiao, npcs, x, y) <= ALCANCE)
                .min(Comparator.comparingDouble((RegiaoDeInteracao regiao) -> distancia(regiao, npcs, x, y))
                        .thenComparing(RegiaoDeInteracao::id));
    }

    public static Rectangle areaDeAlcance(RegiaoDeInteracao regiao) {
        Rectangle area = regiao.area();
        area.grow(ALCANCE, ALCANCE);
        return area;
    }

    private static double distancia(RegiaoDeInteracao regiao, List<NpcDeMapa> npcs, double x, double y) {
        Rectangle area = regiao.area();
        npcs.stream().filter(npc -> npc.regiao().equals(regiao)).findFirst()
                .ifPresent(npc -> area.add(npc.areaDosPes()));
        double dx = Math.max(0, Math.max(area.getMinX() - x, x - area.getMaxX()));
        double dy = Math.max(0, Math.max(area.getMinY() - y, y - area.getMaxY()));
        return Math.hypot(dx, dy);
    }
}
