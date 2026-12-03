package br.folclore.itens;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.progressao.CatalogoDeGinasios;
import br.folclore.progressao.Dificuldade;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.random.RandomGenerator;

public final class TabelaDeItensDeOponente {
    private final Map<String, ListaPonderada> tabelas;

    public TabelaDeItensDeOponente(CatalogoDePocoes pocoes) {
        this(pocoes, "/itens/itens_por_oponente.properties");
    }

    TabelaDeItensDeOponente(CatalogoDePocoes pocoes, String caminho) {
        var amuletos = new CatalogoDeAmuletos();
        Properties dados = new Properties();
        try (InputStream fluxo = TabelaDeItensDeOponente.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Tabela de itens ausente: " + caminho);
            }
            dados.load(fluxo);
        } catch (IOException e) {
            throw new IllegalArgumentException("Erro ao ler tabela de itens: " + caminho, e);
        }
        Map<String, ListaPonderada> resultado = new HashMap<>();
        for (int arena = 0; arena < 3; arena++) {
            for (var oponente : CatalogoDeGinasios.criarArena(arena, Dificuldade.FACIL).getEncontros()) {
                String id = CatalogoDePersonagens.idDe(oponente);
                resultado.put(id, lerTabela(pocoes, amuletos, id, dados.getProperty(id)));
            }
        }
        if (!resultado.keySet().equals(dados.stringPropertyNames())) {
            throw new IllegalArgumentException("A tabela possui oponentes desconhecidos: " + caminho);
        }
        tabelas = Map.copyOf(resultado);
    }

    private static ListaPonderada lerTabela(CatalogoDePocoes pocoes, CatalogoDeAmuletos amuletos,
                                            String oponente, String dados) {
        if (dados == null || dados.isBlank()) {
            throw new IllegalArgumentException("Oponente sem itens: " + oponente);
        }
        List<Entrada> entradas = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        long total = 0;
        try {
            for (String entrada : dados.split(",", -1)) {
                String[] campos = entrada.split(":", -1);
                if (campos.length != 2 || (pocoes.buscar(campos[0]).isEmpty()
                        && amuletos.buscar(campos[0]).isEmpty()) || !ids.add(campos[0])) {
                    throw new IllegalArgumentException("Item desconhecido, duplicado ou sem peso: " + entrada);
                }
                int peso = Integer.parseInt(campos[1]);
                if (peso <= 0) {
                    throw new IllegalArgumentException("Peso inválido: " + entrada);
                }
                total += peso;
                entradas.add(new Entrada(campos[0], total));
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tabela de itens inválida em " + oponente + ": " + e.getMessage(), e);
        }
        return new ListaPonderada(List.copyOf(entradas), total);
    }

    public String sortear(String oponente, RandomGenerator gerador) {
        ListaPonderada tabela = oponente == null ? null : tabelas.get(oponente);
        if (tabela == null) {
            throw new IllegalArgumentException("Não há tabela de itens para " + oponente);
        }
        long sorteio = gerador.nextLong(tabela.total());
        return tabela.entradas().stream().filter(entrada -> sorteio < entrada.limite()).findFirst().orElseThrow().id();
    }

    private record ListaPonderada(List<Entrada> entradas, long total) {}

    private record Entrada(String id, long limite) {}
}
