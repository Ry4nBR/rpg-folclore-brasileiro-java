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

public final class CatalogoDePocoes {
    private final Map<String, Pocao> pocoes;
    private final List<Pocao> emOrdem;

    public CatalogoDePocoes() {
        this("/itens/pocoes.properties");
    }

    CatalogoDePocoes(String caminho) {
        Properties dados = new Properties();
        try (InputStream fluxo = CatalogoDePocoes.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Catálogo de poções ausente: " + caminho);
            }
            dados.load(new InputStreamReader(fluxo, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalArgumentException("Erro ao ler o catálogo de poções: " + caminho, e);
        }

        Map<String, Pocao> porId = new HashMap<>();
        for (String id : dados.stringPropertyNames()) {
            try {
                String[] campos = dados.getProperty(id).split("\\|", -1);
                if (campos.length != 4) {
                    throw new IllegalArgumentException("Quantidade de campos inválida.");
                }
                Pocao pocao = new Pocao(id, campos[1], Pocao.Tipo.valueOf(campos[0]),
                        Integer.parseInt(campos[2]), Integer.parseInt(campos[3]));
                porId.put(id, pocao);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Poção inválida no catálogo: " + id, e);
            }
        }
        pocoes = Map.copyOf(porId);
        emOrdem = pocoes.values().stream().sorted(Comparator.comparing(Pocao::tipo)
                .thenComparingInt(Pocao::percentual)).toList();
        validarVariantes();
    }

    private void validarVariantes() {
        for (Pocao.Tipo tipo : Pocao.Tipo.values()) {
            var variantes = emOrdem.stream().filter(pocao -> pocao.tipo() == tipo).toList();
            int esperado = switch (tipo) {
                case CURA, ATAQUE -> 3;
                case DEFESA, REANIMACAO -> 2;
            };
            if (variantes.size() != esperado
                    || variantes.stream().map(Pocao::percentual).distinct().count() != esperado) {
                throw new IllegalArgumentException("Variantes incompletas ou repetidas para " + tipo);
            }
        }
    }

    public List<Pocao> todas() {
        return emOrdem;
    }

    public Optional<Pocao> buscar(String id) {
        return Optional.ofNullable(id == null ? null : pocoes.get(id));
    }
}
