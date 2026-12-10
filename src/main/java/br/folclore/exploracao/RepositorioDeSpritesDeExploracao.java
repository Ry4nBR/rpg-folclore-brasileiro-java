package br.folclore.exploracao;

import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.SpriteAnimado;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class RepositorioDeSpritesDeExploracao {
    private static final int CELULA = 48;
    private static final int CELULA_VISUAL_NOVA = 64;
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
        int totalLinhas = Integer.parseInt(dados.getProperty(id + ".linhas", "4"));
        List<Direcao> direcoes = switch (totalLinhas) {
            case 4 -> Direcao.cardinais();
            case 8 -> List.of(Direcao.values());
            default -> throw new IllegalArgumentException("Quantidade de direções inválida para " + id);
        };
        int quadroPx = Integer.parseInt(dados.getProperty(id + ".quadroPx", "48"));
        int ancoraX = Integer.parseInt(dados.getProperty(id + ".ancoraX", String.valueOf(quadroPx / 2)));
        int ancoraY = Integer.parseInt(dados.getProperty(id + ".ancoraY", String.valueOf(quadroPx * 11 / 12)));
        if (colunas < 2 || quadroPx < CELULA || ancoraX < 2 || ancoraX > quadroPx - 2
                || ancoraY < 2 || ancoraY >= quadroPx) {
            throw new IllegalArgumentException("Colunas ou âncora inválida para o sprite " + id);
        }
        BufferedImage imagem = caminho.startsWith("/sprites_movimentacao/")
                ? CarregadorDeImagens.carregarDisponivel(caminho) : null;
        if (imagem == null || !imagem.getColorModel().hasAlpha()) {
            throw new IllegalArgumentException("PNG de movimentação ausente ou sem alfa para " + id + ": " + caminho);
        }
        int[] limitesX = limites(id + ".limitesX", colunas, imagem.getWidth());
        int[] cortesY = limites(id + ".limitesY", totalLinhas, imagem.getHeight());
        int[][] limitesY = new int[colunas][];
        boolean temCortesPorColuna = false;
        for (int coluna = 0; coluna < colunas; coluna++) {
            String chave = id + ".limitesY." + coluna;
            if (dados.containsKey(chave)) {
                limitesY[coluna] = limites(chave, totalLinhas, imagem.getHeight());
                temCortesPorColuna = true;
            } else {
                limitesY[coluna] = cortesY;
            }
        }
        int[] origensX = origensDosQuadros(id, colunas, imagem.getWidth());
        boolean temCortes = dados.containsKey(id + ".limitesX") || dados.containsKey(id + ".limitesY")
                || temCortesPorColuna;
        boolean folhaPadronizada = (origensX != null || imagem.getWidth() == (long) colunas * quadroPx)
                && imagem.getHeight() == (long) totalLinhas * quadroPx && !temCortes;
        boolean alinharResolucaoNativa = quadroPx > CELULA && temCortes && origensX == null;
        if (quadroPx > CELULA && !folhaPadronizada && !alinharResolucaoNativa) {
            throw new IllegalArgumentException("Grade de quadros invalida para o sprite " + id);
        }
        Map<Direcao, BufferedImage[]> quadros = new EnumMap<>(Direcao.class);
        boolean[] linhas = new boolean[totalLinhas];
        int maiorLargura = 0;
        int maiorAltura = 0;
        for (Direcao direcao : direcoes) {
            String chave = "linha." + direcao.name();
            int linha = Integer.parseInt(dados.getProperty(id + "." + chave, dados.getProperty(chave)));
            if (linha < 0 || linha >= linhas.length || linhas[linha]) {
                throw new IllegalArgumentException("Linha inválida para a direção " + direcao);
            }
            linhas[linha] = true;
            BufferedImage[] poses = new BufferedImage[colunas];
            for (int coluna = 0; coluna < colunas; coluna++) {
                int[] y = limitesY[coluna];
                BufferedImage pose = origensX == null
                        ? imagem.getSubimage(limitesX[coluna], y[linha],
                                limitesX[coluna + 1] - limitesX[coluna], y[linha + 1] - y[linha])
                        : recortarQuadro(imagem, origensX[coluna], y[linha], quadroPx);
                Rectangle figura = limitesDaFigura(pose, id, linha, coluna);
                if (alinharResolucaoNativa) {
                    pose = encaixarQuadroNativo(pose, quadroPx, ancoraX, ancoraY, id);
                } else if (!folhaPadronizada) {
                    pose = pose.getSubimage(figura.x, figura.y, figura.width, figura.height);
                }
                maiorLargura = Math.max(maiorLargura, pose.getWidth());
                maiorAltura = Math.max(maiorAltura, pose.getHeight());
                poses[coluna] = pose;
            }
            quadros.put(direcao, poses);
        }
        if (!folhaPadronizada && !alinharResolucaoNativa) {
            double escalaQuadro = Math.min((2.0 * Math.min(ancoraX, CELULA - ancoraX) - 2) / maiorLargura,
                    (double) (ancoraY - 1) / maiorAltura);
            quadros.values().forEach(poses -> Arrays.setAll(poses,
                    coluna -> normalizarPose(poses[coluna], escalaQuadro, ancoraX, ancoraY)));
        }
        String chaveDuracao = id + ".passoMs";
        int duracaoMs = dados.containsKey(chaveDuracao) ? inteiro(chaveDuracao) : 125;
        if (duracaoMs <= 0) {
            throw new IllegalArgumentException("Duração de passo inválida para " + id);
        }
        return new Folha(quadros, colunas - 1, ancoraX, ancoraY, duracaoMs / 1000.0, quadroPx);
    }

    private static BufferedImage encaixarQuadroNativo(BufferedImage pose, int tamanho, int ancoraX, int ancoraY,
                                                     String id) {
        int largura = pose.getWidth(), altura = pose.getHeight();
        int x = ancoraX - largura / 2, y = ancoraY - altura + 1;
        if (x < 0 || y < 0 || x + largura > tamanho) {
            throw new IllegalArgumentException("Recorte de movimentação não cabe na célula de " + id);
        }
        var quadro = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = pose.getRGB(0, 0, largura, altura, null, 0, largura);
        quadro.setRGB(x, y, largura, altura, pixels, 0, largura);
        return quadro;
    }

    private int[] origensDosQuadros(String id, int colunas, int largura) {
        String valor = dados.getProperty(id + ".origensX");
        if (valor == null) {
            return null;
        }
        int[] origens = Arrays.stream(valor.split(",", -1)).map(String::trim).mapToInt(Integer::parseInt).toArray();
        if (origens.length != colunas || origens[0] < 0 || origens[colunas - 1] >= largura) {
            throw new IllegalArgumentException("Origens horizontais invalidas para o sprite " + id);
        }
        for (int coluna = 1; coluna < colunas; coluna++) {
            if (origens[coluna] <= origens[coluna - 1]) {
                throw new IllegalArgumentException("Origens horizontais fora de ordem para o sprite " + id);
            }
        }
        return origens;
    }

    private static BufferedImage recortarQuadro(BufferedImage imagem, int x, int y, int tamanho) {
        int largura = Math.min(tamanho, imagem.getWidth() - x);
        BufferedImage recorte = imagem.getSubimage(x, y, largura, tamanho);
        if (largura == tamanho) {
            return recorte;
        }
        var quadro = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = recorte.getRGB(0, 0, largura, tamanho, null, 0, largura);
        quadro.setRGB(0, 0, largura, tamanho, pixels, 0, largura);
        return quadro;
    }

    private int[] limites(String chave, int quantidade, int tamanho) {
        String valor = dados.getProperty(chave);
        int[] cortes;
        if (valor == null) {
            cortes = new int[quantidade + 1];
            Arrays.setAll(cortes, i -> i * tamanho / quantidade);
        } else {
            cortes = Arrays.stream(valor.split(",", -1)).map(String::trim).mapToInt(Integer::parseInt).toArray();
        }
        if (cortes.length != quantidade + 1 || cortes[0] < 0 || cortes[quantidade] > tamanho) {
            throw new IllegalArgumentException("Limites da grade inválidos: " + chave);
        }
        for (int i = 1; i < cortes.length; i++) {
            if (cortes[i] <= cortes[i - 1]) {
                throw new IllegalArgumentException("Limites da grade fora de ordem: " + chave);
            }
        }
        return cortes;
    }

    private int inteiro(String chave) {
        try {
            return Integer.parseInt(dados.getProperty(chave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número de sprite inválido ou ausente: " + chave, e);
        }
    }

    private static Rectangle limitesDaFigura(BufferedImage pose, String id, int linha, int coluna) {
        int largura = pose.getWidth(), altura = pose.getHeight();
        int esquerda = largura, topo = altura, direita = -1, base = -1;
        int[] pixels = pose.getRGB(0, 0, largura, altura, null, 0, largura);
        boolean transparente = false;
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                int alfa = pixels[y * largura + x] >>> 24;
                transparente |= alfa == 0;
                if (alfa >= 128) {
                    esquerda = Math.min(esquerda, x);
                    direita = Math.max(direita, x);
                    topo = Math.min(topo, y);
                    base = y;
                }
            }
        }
        if (direita < 0 || !transparente) {
            throw new IllegalArgumentException("Pose vazia ou sem transparência em " + id
                    + ", linha " + linha + ", coluna " + coluna);
        }
        int x = Math.max(0, esquerda - 2), y = Math.max(0, topo - 2);
        return new Rectangle(x, y, Math.min(largura, direita + 3) - x, Math.min(altura, base + 3) - y);
    }

    private static BufferedImage normalizarPose(BufferedImage pose, double escala, int ancoraX, int ancoraY) {
        int largura = Math.max(1, (int) Math.round(pose.getWidth() * escala));
        int altura = Math.max(1, (int) Math.round(pose.getHeight() * escala));
        var quadro = new BufferedImage(CELULA, CELULA, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quadro.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(pose, ancoraX - largura / 2, ancoraY - altura + 1, largura, altura, null);
        } finally {
            g.dispose();
        }
        return quadro;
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
        private final int quadroPx;

        private Folha(Map<Direcao, BufferedImage[]> quadros, int passos, int ancoraX, int ancoraY,
                      double duracaoPasso, int quadroPx) {
            this.quadros = quadros;
            this.passos = passos;
            this.ancoraX = ancoraX;
            this.ancoraY = ancoraY;
            this.duracaoPasso = duracaoPasso;
            this.quadroPx = quadroPx;
        }

        public boolean preservaResolucao() {
            return quadroPx > CELULA;
        }

        public double escalaVisual() {
            return preservaResolucao() ? (double) CELULA_VISUAL_NOVA / quadroPx : 1;
        }

        public BufferedImage repouso(Direcao direcao) {
            return poses(direcao)[0];
        }

        public BufferedImage passo(Direcao direcao, int indice) {
            return poses(direcao)[java.util.Objects.checkIndex(indice, passos) + 1];
        }

        private BufferedImage[] poses(Direcao direcao) {
            return quadros.getOrDefault(direcao, quadros.get(direcao.cardinal()));
        }

        public boolean aceitaDiagonais() {
            return quadros.containsKey(Direcao.NORDESTE);
        }

        public List<Direcao> direcoes() {
            return List.copyOf(quadros.keySet());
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
