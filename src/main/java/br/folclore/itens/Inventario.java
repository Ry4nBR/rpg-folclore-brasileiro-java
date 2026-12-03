package br.folclore.itens;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Inventario {
    private final Map<String, Integer> quantidades = new LinkedHashMap<>();

    public synchronized int quantidade(String id) {
        return quantidades.getOrDefault(id, 0);
    }

    public synchronized Map<String, Integer> quantidades() {
        return Map.copyOf(quantidades);
    }

    public synchronized List<Pocao> pocoesEmEstoque(CatalogoDePocoes catalogo) {
        return catalogo.todas().stream().filter(pocao -> quantidade(pocao.id()) > 0).toList();
    }

    public synchronized List<Amuleto> amuletosEmEstoque(CatalogoDeAmuletos catalogo) {
        return catalogo.todos().stream().filter(amuleto -> quantidade(amuleto.id()) > 0).toList();
    }

    public synchronized void adicionar(String id, int unidades) {
        validar(id, unidades);
        quantidades.put(id, Math.addExact(quantidade(id), unidades));
    }

    public synchronized boolean retirar(String id, int unidades) {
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

    public synchronized boolean trocarUnidade(String retirarId, String devolverId) {
        if (java.util.Objects.equals(retirarId, devolverId)) {
            return false;
        }
        if (retirarId != null) {
            validar(retirarId, 1);
            if (quantidade(retirarId) == 0) {
                return false;
            }
        }
        if (devolverId != null) {
            validar(devolverId, 1);
            if (quantidade(devolverId) == Integer.MAX_VALUE) {
                return false;
            }
        }
        if (retirarId != null) {
            retirar(retirarId, 1);
        }
        if (devolverId != null) {
            adicionar(devolverId, 1);
        }
        return true;
    }

    private static void validar(String id, int unidades) {
        if (id == null || !id.matches("[a-z0-9_]+") || unidades <= 0) {
            throw new IllegalArgumentException("ID ou quantidade de item inválida.");
        }
    }
}
