package br.folclore.ui.componentes;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class RepositorioDeIconesDeItens {
    public static final String MOEDA = "moeda";
    private static final int COLUNAS = 4;
    private static final int LINHAS = 4;
    private static final Map<String, BufferedImage> ICONES = carregar();

    private RepositorioDeIconesDeItens() {}

    private static Map<String, BufferedImage> carregar() {
        String[] ids = {
                "tonico_pitanga", "tonico_cupuacu", "tonico_buriti_dourado", "elixir_guarana",
                "elixir_pimenta_biquinho", "elixir_fogo_cumari", "balsamo_carnauba", "balsamo_casca_jatoba",
                "seiva_ipe", "seiva_jequitiba", "amuleto_uirapuru", "amuleto_tatu",
                "amuleto_onca", "amuleto_jurema", "amuleto_figa", MOEDA
        };
        BufferedImage folha = CarregadorDeImagens.carregarDisponivel("/itens/itens_sprite.png");
        if (folha == null || folha.getWidth() < COLUNAS || folha.getHeight() < LINHAS) {
            return Map.of();
        }
        Map<String, BufferedImage> icones = new HashMap<>();
        for (int i = 0; i < ids.length; i++) {
            int coluna = i % COLUNAS;
            int linha = i / COLUNAS;
            int x = coluna * folha.getWidth() / COLUNAS;
            int y = linha * folha.getHeight() / LINHAS;
            int direita = (coluna + 1) * folha.getWidth() / COLUNAS;
            int base = (linha + 1) * folha.getHeight() / LINHAS;
            icones.put(ids[i], folha.getSubimage(x, y, direita - x, base - y));
        }
        return Map.copyOf(icones);
    }

    public static void desenhar(Graphics2D g, String id, int x, int y, int tamanho) {
        BufferedImage icone = ICONES.get(id);
        if (icone == null) {
            return;
        }
        Graphics2D quadro = (Graphics2D) g.create();
        try {
            quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            quadro.drawImage(icone, x, y, tamanho, tamanho, null);
        } finally {
            quadro.dispose();
        }
    }
}
