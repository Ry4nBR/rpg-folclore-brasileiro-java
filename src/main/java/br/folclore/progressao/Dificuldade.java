package br.folclore.progressao;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

public enum Dificuldade {
    FACIL("facil", "Fácil"),
    MEDIO("medio", "Médio"),
    DIFICIL("dificil", "Difícil");

    private static final Map<Dificuldade, Parametros> CONFIGURACAO =
            carregar("/progressao/dificuldades.properties");
    private final String id;
    private final String nome;

    Dificuldade(String id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public String id() {
        return id;
    }

    public String nome() {
        return nome;
    }

    public Parametros parametros() {
        return CONFIGURACAO.get(this);
    }

    public Optional<Dificuldade> proxima() {
        return switch (this) {
            case FACIL -> Optional.of(MEDIO);
            case MEDIO -> Optional.of(DIFICIL);
            case DIFICIL -> Optional.empty();
        };
    }

    public static Dificuldade porId(String id) {
        for (Dificuldade modo : values()) {
            if (modo.id.equals(id)) {
                return modo;
            }
        }
        throw new IllegalArgumentException("Dificuldade desconhecida: " + id);
    }

    static Map<Dificuldade, Parametros> carregar(String caminho) {
        var dados = new Properties();
        try (InputStream fluxo = Dificuldade.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Catálogo de dificuldades ausente: " + caminho);
            }
            dados.load(fluxo);
        } catch (IOException e) {
            throw new IllegalArgumentException("Erro ao ler dificuldades em " + caminho, e);
        }

        Map<Dificuldade, Parametros> parametros = new EnumMap<>(Dificuldade.class);
        for (Dificuldade modo : values()) {
            try {
                int multiplicador = Integer.parseInt(dados.getProperty(modo.id + ".recompensa"));
                int bonus = Integer.parseInt(dados.getProperty(modo.id + ".bonusInimigo"));
                parametros.put(modo, new Parametros(multiplicador, bonus));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Parâmetros inválidos para " + modo.id + " em " + caminho, e);
            }
        }
        return Map.copyOf(parametros);
    }

    public record Parametros(int multiplicadorRecompensa, int bonusInimigoPercentual) {
        public Parametros {
            if (multiplicadorRecompensa < 1 || bonusInimigoPercentual < 0) {
                throw new IllegalArgumentException("O multiplicador precisa ser positivo e o bônus não negativo.");
            }
        }
    }
}
