package br.folclore.exploracao;

import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EntradaDeExploracao {
    private final Map<Integer, Direcao> direcoesPressionadas = new LinkedHashMap<>();

    public void pressionar(int codigo) {
        Direcao direcao = switch (codigo) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> Direcao.NORTE;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> Direcao.SUL;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> Direcao.OESTE;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> Direcao.LESTE;
            default -> null;
        };
        if (direcao != null) {
            direcoesPressionadas.putIfAbsent(codigo, direcao);
        }
    }

    public void soltar(int codigo) {
        direcoesPressionadas.remove(codigo);
    }

    public void limpar() {
        direcoesPressionadas.clear();
    }

    public Direcao direcaoAtiva() {
        Direcao ultima = null;
        for (Direcao direcao : direcoesPressionadas.values()) {
            ultima = direcao;
        }
        return ultima;
    }
}
