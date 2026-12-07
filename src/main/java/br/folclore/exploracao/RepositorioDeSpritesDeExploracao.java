package br.folclore.exploracao;

import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.SpriteAnimado;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class RepositorioDeSpritesDeExploracao {
    private static final int CELULA = 48;
    private static final String CONFIGURACAO = "/exploracao/sprites.properties";
    private final Map<String, Folha> folhas = new HashMap<>();
    private final Properties dados = new Properties();
    private final double escala;

    public RepositorioDeSpritesDeExploracao() {
        this(CONFIGURACAO);
    }

    RepositorioDeSpritesDeExploracao(String caminho) {
        try (InputStream fluxo = getClass().getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Catálogo de sprites ausente: " + caminho);
            }
            dados.load(fluxo);
        } catch (IOException e) {
            throw new IllegalArgumentException("Falha ao ler catálogo de sprites: " + caminho, e);
        }
        try {
            escala = Double.parseDouble(dados.getProperty("escala", "1.0"));
            if (!Double.isFinite(escala) || escala <= 0) {
                throw new IllegalArgumentException("A escala dos personagens precisa ser positiva e finita");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Escala dos personagens invalida em " + caminho, e);
        }
    }

    public double escala() {
        return escala;
    }

    public Folha obter(String id) {
        return folhas.computeIfAbsent(id, this::carregar);
    }

    private Folha carregar(String id) {
        String caminho = dados.getProperty(id + ".imagem", "");
        int colunas = inteiro(id + ".colunas");
        int ancoraX = inteiro(id + ".ancoraX");
        int ancoraY = inteiro(id + ".ancoraY");
        if (colunas < 2 || ancoraX < 0 || ancoraX >= CELULA || ancoraY < 0 || ancoraY >= CELULA) {
            throw new IllegalArgumentException("Colunas ou âncora inválida para o sprite " + id);
        }
        BufferedImage imagem = caminho.startsWith("/") ? CarregadorDeImagens.carregarDisponivel(caminho) : null;
        if (imagem == null || !imagem.getColorModel().hasAlpha()
                || imagem.getWidth() != (long) colunas * CELULA || imagem.getHeight() != 4 * CELULA) {
            throw new IllegalArgumentException("PNG com alfa ou dimensões inválidas para " + id + ": " + caminho);
        }
        Map<Direcao, BufferedImage[]> quadros = new EnumMap<>(Direcao.class);
        boolean[] linhas = new boolean[4];
        for (Direcao direcao : Direcao.values()) {
            int linha = inteiro("linha." + direcao.name());
            if (linha < 0 || linha >= linhas.length || linhas[linha]) {
                throw new IllegalArgumentException("Linha inválida para a direção " + direcao);
            }
            linhas[linha] = true;
            BufferedImage[] poses = new BufferedImage[colunas];
            for (int coluna = 0; coluna < colunas; coluna++) {
                BufferedImage pose = imagem.getSubimage(coluna * CELULA, linha * CELULA, CELULA, CELULA);
                validarPose(pose, id, linha, coluna);
                poses[coluna] = pose;
            }
            quadros.put(direcao, poses);
        }
        String chaveDuracao = id + ".passoMs";
        int duracaoMs = dados.containsKey(chaveDuracao) ? inteiro(chaveDuracao) : 125;
        if (duracaoMs <= 0) {
            throw new IllegalArgumentException("Duração de passo inválida para " + id);
        }
        return new Folha(quadros, colunas - 1, ancoraX, ancoraY, duracaoMs / 1000.0);
    }

    private int inteiro(String chave) {
        try {
            return Integer.parseInt(dados.getProperty(chave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número de sprite inválido ou ausente: " + chave, e);
        }
    }

    private static void validarPose(BufferedImage pose, String id, int linha, int coluna) {
        boolean transparente = false;
        boolean visivel = false;
        for (int y = 0; y < CELULA; y++) {
            for (int x = 0; x < CELULA; x++) {
                boolean temAlfa = (pose.getRGB(x, y) >>> 24) != 0;
                visivel |= temAlfa;
                transparente |= !temAlfa;
            }
        }
        if (!visivel || !transparente) {
            throw new IllegalArgumentException("Pose vazia ou sem transparência em " + id
                    + ", linha " + linha + ", coluna " + coluna);
        }
    }

    static PoseDeNpc poseDeNpc(String id, String configuracao) {
        if (configuracao == null) {
            throw new IllegalArgumentException("Pose ausente para o NPC " + id);
        }
        try {
            String[] campos = configuracao.split(",", -1);
            if (campos.length != 7 || !campos[0].startsWith("/spritesheet/")) {
                throw new IllegalArgumentException("Formato de pose inválido");
            }
            BufferedImage imagem = CarregadorDeImagens.carregarDisponivel(campos[0]);
            if (imagem == null || !imagem.getColorModel().hasAlpha()) {
                throw new IllegalArgumentException("Folha inexistente ou sem alfa: " + campos[0]);
            }
            int colunas = Integer.parseInt(campos[1]);
            int linhas = Integer.parseInt(campos[2]);
            int quadroMs = Integer.parseInt(campos[3]);
            int ancoraX = Integer.parseInt(campos[4]);
            int ancoraY = Integer.parseInt(campos[5]);
            double multiplicador = Double.parseDouble(campos[6]);
            SpriteAnimado animacao = SpriteAnimado.deFolha(imagem, colunas, linhas, quadroMs);
            BufferedImage inicial = animacao.quadroEm(0);
            if (ancoraX < 0 || ancoraX >= inicial.getWidth() || ancoraY < 0 || ancoraY >= inicial.getHeight()
                    || !Double.isFinite(multiplicador) || multiplicador <= 0) {
                throw new IllegalArgumentException("Âncora ou escala inválida: " + campos[0]);
            }
            double escala = (double) CELULA / Math.max(inicial.getWidth(), inicial.getHeight()) * multiplicador;
            return new PoseDeNpc(ancoraX, ancoraY, escala, animacao);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Pose inválida para o NPC " + id + ": " + e.getMessage(), e);
        }
    }

    public record PoseDeNpc(int ancoraX, int ancoraY, double escala, SpriteAnimado animacao) {
        public BufferedImage imagem() {
            return animacao.quadroEm(0);
        }

        public BufferedImage quadroAtual() {
            return animacao.atual();
        }
    }

    public static final class Folha {
        private final Map<Direcao, BufferedImage[]> quadros;
        private final int passos;
        private final int ancoraX;
        private final int ancoraY;
        private final double duracaoPasso;

        private Folha(Map<Direcao, BufferedImage[]> quadros, int passos, int ancoraX, int ancoraY, double duracaoPasso) {
            this.quadros = quadros;
            this.passos = passos;
            this.ancoraX = ancoraX;
            this.ancoraY = ancoraY;
            this.duracaoPasso = duracaoPasso;
        }

        public BufferedImage repouso(Direcao direcao) {
            return quadros.get(direcao)[0];
        }

        public BufferedImage passo(Direcao direcao, int indice) {
            return quadros.get(direcao)[java.util.Objects.checkIndex(indice, passos) + 1];
        }

        public int passos() {
            return passos;
        }

        public double duracaoPasso() {
            return duracaoPasso;
        }

        public int ancoraX() {
            return ancoraX;
        }

        public int ancoraY() {
            return ancoraY;
        }
    }
}
