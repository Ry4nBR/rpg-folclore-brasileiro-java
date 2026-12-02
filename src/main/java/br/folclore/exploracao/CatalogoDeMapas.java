package br.folclore.exploracao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class CatalogoDeMapas {
    private static final List<String> CONFIGURACOES = List.of(
            "/exploracao/mapas/clareira_inicial.properties");

    private final Map<String, DefinicaoMapa> mapas;

    public CatalogoDeMapas() {
        this(CONFIGURACOES);
    }

    CatalogoDeMapas(List<String> configuracoes) {
        Map<String, DefinicaoMapa> definicoes = new HashMap<>();
        for (String configuracao : configuracoes) {
            DefinicaoMapa mapa = carregar(configuracao);
            if (definicoes.putIfAbsent(mapa.id(), mapa) != null) {
                throw new IllegalArgumentException("ID duplicado em " + configuracao + ": " + mapa.id());
            }
        }
        mapas = Map.copyOf(definicoes);
    }

    public DefinicaoMapa obter(String id) {
        DefinicaoMapa mapa = id == null ? null : mapas.get(id);
        if (mapa == null) {
            throw new IllegalArgumentException("Mapa desconhecido: " + id);
        }
        return mapa;
    }

    private static DefinicaoMapa carregar(String caminho) {
        try (InputStream fluxo = CatalogoDeMapas.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Configuração de mapa ausente: " + caminho);
            }
            Properties dados = new Properties();
            dados.load(new InputStreamReader(fluxo, StandardCharsets.UTF_8));
            return new DefinicaoMapa(dados.getProperty("id"), dados.getProperty("imagem"),
                    lerInteiro(dados, "colunas"), lerInteiro(dados, "linhas"), lerInteiro(dados, "tile"));
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Configuração inválida em " + caminho + ": " + e.getMessage(), e);
        }
    }

    private static int lerInteiro(Properties dados, String chave) {
        try {
            return Integer.parseInt(dados.getProperty(chave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inteiro obrigatório para " + chave, e);
        }
    }
}
