package br.folclore.itens;

public record Pocao(String id, String nome, Tipo tipo, int percentual, int preco) {
    public static final int GOLPES_POR_POCAO_DE_ATAQUE = 3;
    public enum Alvo { ALIADO_CONSCIENTE, ALIADO_ABATIDO, EQUIPE }

    public enum Tipo {
        CURA(Alvo.ALIADO_CONSCIENTE),
        ATAQUE(Alvo.ALIADO_CONSCIENTE),
        DEFESA(Alvo.EQUIPE),
        REANIMACAO(Alvo.ALIADO_ABATIDO);

        private final Alvo alvo;

        Tipo(Alvo alvo) {
            this.alvo = alvo;
        }
    }

    public Pocao {
        if (id == null || !id.matches("[a-z0-9_]+") || nome == null || nome.isBlank() || tipo == null
                || percentual <= 0 || percentual > 100 || preco <= 0) {
            throw new IllegalArgumentException("Dados de poção inválidos: " + id);
        }
    }

    public Alvo alvo() {
        return tipo.alvo;
    }

    public String descricao() {
        return switch (tipo) {
            case CURA -> "Restaura " + percentual + "% dos PV máximos de um aliado consciente.";
            case ATAQUE -> "Aumenta o Ataque em " + percentual + "% por três golpes ofensivos.";
            case DEFESA -> "Reduz o dano inimigo em " + percentual + "% até o fim da batalha.";
            case REANIMACAO -> "Reanima um aliado com " + percentual + "% dos PV máximos.";
        };
    }
}
