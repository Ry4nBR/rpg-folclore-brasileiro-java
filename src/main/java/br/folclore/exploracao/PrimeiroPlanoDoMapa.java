package br.folclore.exploracao;

import java.awt.Polygon;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/** Recortes do cenário desenhados na mesma ordem de profundidade dos personagens. */
public final class PrimeiroPlanoDoMapa {
    private PrimeiroPlanoDoMapa() {}

    public record Elemento(int profundidade, Polygon contorno) {}

    public static List<Elemento> carregar(DefinicaoMapa mapa) {
        String caminho = "/exploracao/primeiro-plano/" + mapa.id() + ".properties";
        try (var fluxo = PrimeiroPlanoDoMapa.class.getResourceAsStream(caminho)) {
            if (fluxo == null) return List.of();
            var dados = new Properties();
            dados.load(fluxo);
            return dados.stringPropertyNames().stream().sorted().map(chave -> {
                String[] campos = dados.getProperty(chave).split(",", -1);
                if (campos.length < 7 || campos.length % 2 != 1) {
                    throw new IllegalArgumentException("Contorno invalido: " + chave);
                }
                int profundidade = Integer.parseInt(campos[0]);
                if (profundidade < 0 || profundidade > mapa.altura()) {
                    throw new IllegalArgumentException("Profundidade fora do mapa: " + chave);
                }
                var contorno = new Polygon();
                for (int i = 1; i < campos.length; i += 2) {
                    int x = Integer.parseInt(campos[i]), y = Integer.parseInt(campos[i + 1]);
                    if (x < 0 || x > mapa.largura() || y < 0 || y > mapa.altura()) {
                        throw new IllegalArgumentException("Contorno fora do mapa: " + chave);
                    }
                    contorno.addPoint(x, y);
                }
                return new Elemento(profundidade, contorno);
            }).toList();
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Erro no primeiro plano de " + mapa.id(), e);
        }
    }
}
