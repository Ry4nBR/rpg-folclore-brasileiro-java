package br.folclore.ui.componentes;

import java.awt.Graphics2D;

/** Conversa da Cuca com retrato amplo à esquerda e texto na parte inferior. */
public final class FalaDaCuca {
    private final CaixaDeTexto caixa = new CaixaDeTexto(32, 346, 896, 178, 144);

    public FalaDaCuca(String texto) {
        caixa.definirRetrato(RepositorioDeRetratos.obter("cuca"));
        dizer(texto);
    }

    public void dizer(String texto) {
        caixa.definirTexto("Cuca\n" + texto);
        caixa.completar();
    }

    public void desenhar(Graphics2D g) {
        caixa.desenhar(g);
    }
}
