package br.folclore.exploracao;

public record Portal(String id, String origem, String regiao, String destino, int chegadaX, int chegadaY,
                     Direcao direcao) {
    public Portal {
        if (id == null || !id.matches("[a-z0-9_]+") || origem == null || regiao == null
                || destino == null || origem.equals(destino) || direcao == null) {
            throw new IllegalArgumentException("Portal inválido: " + id);
        }
    }
}
