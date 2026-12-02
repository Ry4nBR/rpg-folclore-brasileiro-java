package br.folclore.itens;

import java.util.List;

public final class Loja {
    private final CatalogoDePocoes catalogo;

    public Loja(CatalogoDePocoes catalogo) {
        this.catalogo = catalogo;
    }

    public List<Pocao> produtos() {
        return catalogo.todas();
    }

    public Resultado comprar(Inventario inventario, int saldo, String id, int quantidade) {
        Pocao pocao = catalogo.buscar(id).orElse(null);
        if (pocao == null || quantidade <= 0) {
            return new Resultado(false, saldo, "Poção ou quantidade inválida.");
        }
        long custo = (long) pocao.preco() * quantidade;
        if (custo > saldo) {
            return new Resultado(false, saldo, "Moedas insuficientes.");
        }
        try {
            inventario.adicionar(pocao.id(), quantidade);
        } catch (ArithmeticException e) {
            return new Resultado(false, saldo, "A mochila não comporta essa quantidade.");
        }
        return new Resultado(true, saldo - (int) custo, "Compra concluída.");
    }

    public record Resultado(boolean comprou, int saldo, String mensagem) {}
}
