package br.folclore.exploracao;

import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class EntradaDeExploracao {
    private final Map<Integer, Direcao> direcoesPressionadas = new LinkedHashMap<>();
    private boolean interacaoPressionada;
    private boolean shiftPressionado;
    private final Set<Integer> bloqueadasAteSoltar = new HashSet<>();

    public boolean pressionar(int codigo) {
        if (bloqueadasAteSoltar.contains(codigo)) {
            return false;
        }
        if (codigo == KeyEvent.VK_SHIFT) {
            shiftPressionado = true;
            return false;
        }
        if (codigo == KeyEvent.VK_E) {
            boolean novaPressao = !interacaoPressionada;
            interacaoPressionada = true;
            return novaPressao;
        }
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
        return false;
    }

    public void soltar(int codigo) {
        if (codigo == KeyEvent.VK_SHIFT) shiftPressionado = false;
        bloqueadasAteSoltar.remove(codigo);
        if (codigo == KeyEvent.VK_E) {
            interacaoPressionada = false;
        }
        direcoesPressionadas.remove(codigo);
    }

    public void limpar() {
        shiftPressionado = false;
        direcoesPressionadas.clear();
        interacaoPressionada = false;
        bloqueadasAteSoltar.clear();
    }

    public void suspender() {
        if (shiftPressionado) bloquearAteSoltar(KeyEvent.VK_SHIFT);
        shiftPressionado = false;
        bloqueadasAteSoltar.addAll(direcoesPressionadas.keySet());
        direcoesPressionadas.clear();
        if (interacaoPressionada) {
            bloquearAteSoltar(KeyEvent.VK_E);
            interacaoPressionada = false;
        }
    }

    public boolean bloquearAteSoltar(int codigo) {
        return bloqueadasAteSoltar.add(codigo);
    }

    public boolean correndo() {
        return shiftPressionado;
    }

    public Direcao direcaoAtiva() {
        return direcaoAtiva(false);
    }

    public Direcao direcaoAtiva(boolean permiteDiagonais) {
        Direcao ultima = null;
        int horizontal = 0, vertical = 0;
        for (Direcao direcao : direcoesPressionadas.values()) {
            ultima = direcao;
            if (direcao.eixoX() != 0) {
                horizontal = direcao.eixoX();
            }
            if (direcao.eixoY() != 0) {
                vertical = direcao.eixoY();
            }
        }
        return permiteDiagonais ? Direcao.dosEixos(horizontal, vertical) : ultima;
    }
}
