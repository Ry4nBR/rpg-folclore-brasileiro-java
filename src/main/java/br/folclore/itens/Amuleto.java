package br.folclore.itens;

public record Amuleto(String id, String nome, Efeito efeito, int percentual, String descricao) {
    public enum Efeito {
        COMPARTILHAR_XP, EVITAR_FATAL, BONUS_ATAQUE, CURAR_POR_DANO, DUPLICAR_SAQUE
    }

    public Amuleto {
        if (id == null || !id.matches("amuleto_[a-z_]+") || nome == null || nome.isBlank()
                || efeito == null || percentual <= 0 || percentual > 100 || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Amuleto inválido: " + id);
        }
    }
}
