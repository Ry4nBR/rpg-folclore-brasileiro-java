package br.folclore.exploracao;

import br.folclore.ui.componentes.CarregadorDeImagens;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

public final class CatalogoDeMapas {
    private static final List<String> CONFIGURACOES = List.of(
            "/exploracao/mapas/clareira_inicial.properties",
            "/exploracao/mapas/arena_fogo.properties",
            "/exploracao/mapas/arena_planta.properties",
            "/exploracao/mapas/arena_agua.properties");

    private final Map<String, DefinicaoMapa> mapas;
    private final Map<String, MapaDeColisao> colisoes;
    private final Map<String, List<Portal>> portais;

    public CatalogoDeMapas() {
        this(CONFIGURACOES);
    }

    CatalogoDeMapas(List<String> configuracoes) {
        Map<String, DefinicaoMapa> definicoes = new HashMap<>();
        Map<String, MapaDeColisao> mascaras = new HashMap<>();
        Map<String, List<Portal>> rotas = new HashMap<>();
        for (String configuracao : configuracoes) {
            DefinicaoMapa mapa = carregar(configuracao, mascaras, rotas);
            if (definicoes.putIfAbsent(mapa.id(), mapa) != null) {
                throw new IllegalArgumentException("ID duplicado em " + configuracao + ": " + mapa.id());
            }
        }
        mapas = Map.copyOf(definicoes);
        colisoes = Map.copyOf(mascaras);
        portais = Map.copyOf(rotas);
        validarPortais();
    }

    public DefinicaoMapa obter(String id) {
        DefinicaoMapa mapa = id == null ? null : mapas.get(id);
        if (mapa == null) {
            throw new IllegalArgumentException("Mapa desconhecido: " + id);
        }
        return mapa;
    }

    public BufferedImage carregarImagem(String id) {
        DefinicaoMapa mapa = obter(id);
        BufferedImage imagem = CarregadorDeImagens.carregarDisponivel(mapa.imagem());
        if (imagem == null) {
            throw new IllegalArgumentException("Imagem ausente ou inválida no mapa " + id + ": " + mapa.imagem());
        }
        if ((long) imagem.getWidth() * mapa.altura() != (long) imagem.getHeight() * mapa.largura()) {
            throw new IllegalArgumentException("Proporção inválida no mapa " + id + ": " + mapa.imagem());
        }
        return imagem;
    }

    public MapaDeColisao colisao(String id) {
        return colisoes.get(obter(id).id());
    }

    public Optional<Portal> portal(String mapa, String regiao) {
        return portais.get(obter(mapa).id()).stream().filter(item -> item.regiao().equals(regiao)).findFirst();
    }

    private static DefinicaoMapa carregar(String caminho, Map<String, MapaDeColisao> mascaras,
                                         Map<String, List<Portal>> rotas) {
        try (InputStream fluxo = CatalogoDeMapas.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Configuração de mapa ausente: " + caminho);
            }
            Properties dados = new Properties();
            dados.load(new InputStreamReader(fluxo, StandardCharsets.UTF_8));
            DefinicaoMapa mapa = new DefinicaoMapa(dados.getProperty("id"), dados.getProperty("imagem"),
                    lerInteiro(dados, "colunas"), lerInteiro(dados, "linhas"), lerInteiro(dados, "tile"),
                    lerInteiro(dados, "inicio.coluna"), lerInteiro(dados, "inicio.linha"), lerDirecao(dados),
                    dados.containsKey("arena") ? lerInteiro(dados, "arena") : -1, lerRegioes(dados));
            MapaDeColisao colisao = lerColisao(mapa, dados);
            validarRegioes(mapa, colisao);
            mascaras.put(mapa.id(), colisao);
            rotas.put(mapa.id(), lerPortais(mapa.id(), dados));
            return mapa;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Configuração inválida em " + caminho + ": " + e.getMessage(), e);
        }
    }

    private static List<Portal> lerPortais(String origem, Properties dados) {
        String prefixo = "portal.";
        return dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixo))
                .sorted().map(chave -> {
                    String[] campos = dados.getProperty(chave).split(",", -1);
                    if (campos.length != 5) {
                        throw new IllegalArgumentException("Formato inválido em " + chave);
                    }
                    return new Portal(chave.substring(prefixo.length()), origem, campos[0], campos[1],
                            Integer.parseInt(campos[2]), Integer.parseInt(campos[3]), Direcao.valueOf(campos[4]));
                }).toList();
    }

    private void validarPortais() {
        var ids = new java.util.HashSet<String>();
        for (var entrada : portais.entrySet()) {
            DefinicaoMapa origem = obter(entrada.getKey());
            var regioes = new java.util.HashSet<String>();
            for (Portal portal : entrada.getValue()) {
                if (!ids.add(portal.id()) || !regioes.add(portal.regiao())) {
                    throw new IllegalArgumentException("Portal ou região duplicada em " + portal.id());
                }
                if (origem.regioes().stream().noneMatch(regiao -> regiao.tipo() == RegiaoDeInteracao.Tipo.PORTAL
                        && regiao.id().equals(portal.regiao()))) {
                    throw new IllegalArgumentException("Região de portal ausente: " + portal.id());
                }
                DefinicaoMapa destino = obter(portal.destino());
                if (!colisao(destino.id()).permite(MovimentoDoAvatar.areaDosPes(portal.chegadaX(), portal.chegadaY()))
                        || destino.regiaoEm(portal.chegadaX(), portal.chegadaY()).isPresent()) {
                    throw new IllegalArgumentException("Chegada de portal inválida: " + portal.id());
                }
            }
        }
    }

    private static List<RegiaoDeInteracao> lerRegioes(Properties dados) {
        String prefixo = "regiao.";
        return dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixo))
                .sorted().map(chave -> {
                    String[] campos = dados.getProperty(chave).split(",", -1);
                    if (campos.length != 5) {
                        throw new IllegalArgumentException("Formato inválido em " + chave);
                    }
                    return new RegiaoDeInteracao(chave.substring(prefixo.length()),
                            RegiaoDeInteracao.Tipo.valueOf(campos[0]), Integer.parseInt(campos[1]),
                            Integer.parseInt(campos[2]), Integer.parseInt(campos[3]), Integer.parseInt(campos[4]));
                }).toList();
    }

    private static void validarRegioes(DefinicaoMapa mapa, MapaDeColisao colisao) {
        List<RegiaoDeInteracao> anteriores = new ArrayList<>();
        for (RegiaoDeInteracao regiao : mapa.regioes()) {
            var area = regiao.area();
            if (area.getMaxX() > mapa.largura() || area.getMaxY() > mapa.altura()) {
                throw new IllegalArgumentException("Região fora do mapa: " + regiao.id());
            }
            if (anteriores.stream().anyMatch(anterior -> area.intersects(anterior.area()))) {
                throw new IllegalArgumentException("Região sobreposta: " + regiao.id());
            }
            if (!temPiso(regiao, colisao)) {
                throw new IllegalArgumentException("Região sem piso caminhável: " + regiao.id());
            }
            anteriores.add(regiao);
        }
    }

    private static boolean temPiso(RegiaoDeInteracao regiao, MapaDeColisao colisao) {
        for (int y = regiao.y(); y < regiao.y() + regiao.altura(); y++) {
            for (int x = regiao.x(); x < regiao.x() + regiao.largura(); x++) {
                if (colisao.permite(MovimentoDoAvatar.areaDosPes(x, y))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static MapaDeColisao lerColisao(DefinicaoMapa mapa, Properties dados) {
        String prefixo = "colisao.linha.";
        List<String> linhas = new ArrayList<>();
        long total = dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixo)).count();
        if (total != 0) {
            if (total != mapa.linhas()) {
                throw new IllegalArgumentException("A máscara precisa de " + mapa.linhas() + " linhas");
            }
            for (int y = 0; y < mapa.linhas(); y++) {
                String linha = dados.getProperty(prefixo + y);
                if (linha == null) {
                    throw new IllegalArgumentException("Linha de colisão ausente: " + y);
                }
                linhas.add(linha);
            }
        }
        // Formato: coluna,linha,x,y,largura,altura,estado
        List<String> refinamentos = dados.stringPropertyNames().stream()
                .filter(chave -> chave.startsWith("colisao.ajuste."))
                .sorted().map(dados::getProperty).toList();
        return new MapaDeColisao(mapa, linhas, refinamentos);
    }

    private static int lerInteiro(Properties dados, String chave) {
        try {
            return Integer.parseInt(dados.getProperty(chave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inteiro obrigatório para " + chave, e);
        }
    }

    private static Direcao lerDirecao(Properties dados) {
        String direcao = dados.getProperty("inicio.direcao", "");
        try {
            return Direcao.valueOf(direcao);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Direção inicial inválida: " + direcao, e);
        }
    }
}
