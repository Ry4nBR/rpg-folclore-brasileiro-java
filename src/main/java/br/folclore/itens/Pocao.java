package br.folclore.itens;

public record Pocao(String id, String nome, Tipo tipo, int percentual, int preco) {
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
}
