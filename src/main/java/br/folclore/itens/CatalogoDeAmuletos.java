package br.folclore.itens;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

public final class CatalogoDeAmuletos {
    private final Map<String, Amuleto> amuletos;
    private final List<Amuleto> emOrdem;

    public CatalogoDeAmuletos() {
        this("/itens/amuletos.properties");
    }

    CatalogoDeAmuletos(String caminho) {
        Properties dados = new Properties();
        try (InputStream fluxo = CatalogoDeAmuletos.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Catálogo de amuletos ausente: " + caminho);
            }
            dados.load(new InputStreamReader(fluxo, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalArgumentException("Erro ao ler o catálogo de amuletos: " + caminho, e);
        }

        Map<String, Amuleto> porId = new HashMap<>();
        for (String id : dados.stringPropertyNames()) {
            try {
                String[] campos = dados.getProperty(id).split("\\|", -1);
                if (campos.length != 5 || !campos[0].equals("EQUIPAVEL")) {
                    throw new IllegalArgumentException("Categoria ou formato inválido.");
                }
                porId.put(id, new Amuleto(id, campos[1], Amuleto.Efeito.valueOf(campos[2]),
                        Integer.parseInt(campos[3]), campos[4]));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Amuleto inválido no catálogo: " + id, e);
            }
        }
        amuletos = Map.copyOf(porId);
        emOrdem = amuletos.values().stream().sorted(Comparator.comparing(Amuleto::efeito)).toList();
        int efeitos = Amuleto.Efeito.values().length;
        if (emOrdem.size() != efeitos || emOrdem.stream().map(Amuleto::efeito).distinct().count() != efeitos) {
            throw new IllegalArgumentException("O catálogo deve ter um amuleto para cada efeito.");
        }
    }

    public List<Amuleto> todos() {
        return emOrdem;
    }

    public Optional<Amuleto> buscar(String id) {
        return Optional.ofNullable(id == null ? null : amuletos.get(id));
    }
}
