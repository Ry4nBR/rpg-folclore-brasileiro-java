package br.folclore.itens;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Inventario {
    private final Map<String, Integer> quantidades = new LinkedHashMap<>();

    public int quantidade(String id) {
        return quantidades.getOrDefault(id, 0);
    }

    public Map<String, Integer> quantidades() {
        return Map.copyOf(quantidades);
    }

    public void adicionar(String id, int unidades) {
        validar(id, unidades);
        quantidades.put(id, Math.addExact(quantidade(id), unidades));
    }

    public boolean retirar(String id, int unidades) {
        validar(id, unidades);
        int anterior = quantidade(id);
        if (anterior < unidades) {
            return false;
        }
        if (anterior == unidades) {
            quantidades.remove(id);
        } else {
            quantidades.put(id, anterior - unidades);
        }
        return true;
    }

    private static void validar(String id, int unidades) {
        if (id == null || !id.matches("[a-z0-9_]+") || unidades <= 0) {
            throw new IllegalArgumentException("ID ou quantidade de item inválida.");
        }
    }
}
