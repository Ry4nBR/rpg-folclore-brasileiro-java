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
    private static final int TOLERANCIA_LARGURA_PNG = 4;
    private static final List<String> CONFIGURACOES = List.of(
            "/exploracao/mapas/clareira_inicial.properties",
            "/exploracao/mapas/arena_fogo.properties",
            "/exploracao/mapas/arena_planta.properties",
            "/exploracao/mapas/arena_agua.properties");

    private final Map<String, DefinicaoMapa> mapas;
    private final Map<String, Colisoes> colisoes;
    private final Map<String, List<Portal>> portais;
    private final Map<String, List<NpcDeMapa>> npcs;

    private record Colisoes(MapaDeColisao base, MapaDeColisao restaurada) {}

    public CatalogoDeMapas() {
        this(CONFIGURACOES);
    }

    CatalogoDeMapas(List<String> configuracoes) {
        this(configuracoes, "/exploracao/npcs.properties");
    }

    CatalogoDeMapas(List<String> configuracoes, String caminhoPoses) {
        Map<String, DefinicaoMapa> definicoes = new HashMap<>();
        Map<String, Colisoes> mascaras = new HashMap<>();
        Map<String, List<Portal>> rotas = new HashMap<>();
        Map<String, List<NpcDeMapa>> personagens = new HashMap<>();
        Properties poses = lerPoses(caminhoPoses);
        for (String configuracao : configuracoes) {
            DefinicaoMapa mapa = carregar(configuracao, mascaras, rotas, personagens, poses);
            if (definicoes.putIfAbsent(mapa.id(), mapa) != null) {
                throw new IllegalArgumentException("ID duplicado em " + configuracao + ": " + mapa.id());
            }
        }
        mapas = Map.copyOf(definicoes);
        colisoes = Map.copyOf(mascaras);
        portais = Map.copyOf(rotas);
        npcs = Map.copyOf(personagens);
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
        return carregarImagem(mapa, mapa.imagem());
    }

    public BufferedImage carregarImagem(String id, boolean destruida) {
        DefinicaoMapa mapa = obter(id);
        return carregarImagem(mapa, destruida && mapa.imagemDestruida() != null ? mapa.imagemDestruida() : mapa.imagem());
    }

    private static BufferedImage carregarImagem(DefinicaoMapa mapa, String caminho) {
        BufferedImage imagem = CarregadorDeImagens.carregarDisponivel(caminho);
        if (imagem == null) {
            throw new IllegalArgumentException("Imagem ausente ou inválida no mapa " + mapa.id() + ": " + caminho);
        }
        long larguraEsperada = (long) imagem.getHeight() * mapa.largura();
        long larguraDaImagem = (long) imagem.getWidth() * mapa.altura();
        if (Math.abs(larguraDaImagem - larguraEsperada) > (long) TOLERANCIA_LARGURA_PNG * mapa.altura()) {
            throw new IllegalArgumentException("Proporção inválida no mapa " + mapa.id() + ": " + caminho);
        }
        return imagem;
    }

    public MapaDeColisao colisao(String id) {
        return colisoes.get(obter(id).id()).base();
    }

    public MapaDeColisao colisao(String id, boolean destruida) {
        Colisoes variantes = colisoes.get(obter(id).id());
        return destruida ? variantes.base() : variantes.restaurada();
    }

    public void validarParaExploracao() {
        for (DefinicaoMapa mapa : mapas.values()) {
            carregarImagem(mapa, mapa.imagem());
            if (mapa.imagemDestruida() != null) {
                carregarImagem(mapa, mapa.imagemDestruida());
            }
            double x = (mapa.colunaInicial() + 0.5) * mapa.tamanhoTile();
            double y = (mapa.linhaInicial() + 0.5) * mapa.tamanhoTile();
            var pes = MovimentoDoAvatar.areaDosPes(x, y);
            var variantes = colisoes.get(mapa.id());
            if (!variantes.base().temMascara() || !variantes.base().permite(pes)
                    || !variantes.restaurada().temMascara() || !variantes.restaurada().permite(pes)
                    || mapa.regiaoEm(x, y).isPresent()) {
                throw new IllegalArgumentException("Máscara ou surgimento inválido em " + mapa.id());
            }
        }
    }

    public Optional<Portal> portal(String mapa, String regiao) {
        return portais.get(obter(mapa).id()).stream().filter(item -> item.regiao().equals(regiao)).findFirst();
    }

    public List<NpcDeMapa> npcs(String mapa) {
        return npcs.get(obter(mapa).id());
    }

    private static Properties lerPoses(String caminho) {
        var poses = new Properties();
        try (InputStream fluxo = CatalogoDeMapas.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Catálogo de poses ausente: " + caminho);
            }
            poses.load(fluxo);
        } catch (IOException e) {
            throw new IllegalArgumentException("Erro ao ler poses em " + caminho, e);
        }
        return poses;
    }

    private static DefinicaoMapa carregar(String caminho, Map<String, Colisoes> mascaras,
                                         Map<String, List<Portal>> rotas, Map<String, List<NpcDeMapa>> personagens,
                                         Properties poses) {
        try (InputStream fluxo = CatalogoDeMapas.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                throw new IllegalArgumentException("Configuração de mapa ausente: " + caminho);
            }
            Properties dados = new Properties();
            dados.load(new InputStreamReader(fluxo, StandardCharsets.UTF_8));
            DefinicaoMapa mapa = new DefinicaoMapa(dados.getProperty("id"), dados.getProperty("imagem"),
                    dados.getProperty("imagem.destruida"),
                    lerInteiro(dados, "colunas"), lerInteiro(dados, "linhas"), lerInteiro(dados, "tile"),
                    lerInteiro(dados, "inicio.coluna"), lerInteiro(dados, "inicio.linha"), lerDirecao(dados),
                    dados.containsKey("arena") ? lerInteiro(dados, "arena") : -1, lerRegioes(dados),
                    lerRecuperacao(dados.getProperty("recuperacao")));
            List<NpcDeMapa> npcsDoMapa = lerNpcs(mapa, dados, poses);
            MapaDeColisao base = lerColisao(mapa, dados, "colisao.", npcsDoMapa);
            String prefixoRestaurado = "colisao.restaurada.";
            MapaDeColisao restaurada = dados.stringPropertyNames().stream().anyMatch(chave -> chave.startsWith(prefixoRestaurado))
                    ? lerColisao(mapa, dados, prefixoRestaurado, npcsDoMapa) : base;
            mascaras.put(mapa.id(), new Colisoes(base, restaurada));
            rotas.put(mapa.id(), lerPortais(mapa.id(), dados));
            personagens.put(mapa.id(), npcsDoMapa);
            return mapa;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Configuração inválida em " + caminho + ": " + e.getMessage(), e);
        }
    }

    private static void validarColisao(DefinicaoMapa mapa, MapaDeColisao colisao, List<NpcDeMapa> npcs) {
        colisao.posicionarNpcs(npcs);
        colisao.bloquearPortais();
        validarRegioes(mapa, colisao);
        var recuperacao = mapa.recuperacao();
        if (recuperacao != null && (!colisao.permite(MovimentoDoAvatar.areaDosPes(recuperacao.x(), recuperacao.y()))
                || mapa.regiaoEm(recuperacao.x(), recuperacao.y()).isPresent())) {
            throw new IllegalArgumentException("Ponto de recuperação bloqueado em " + mapa.id());
        }
    }

    private static DefinicaoMapa.Pose lerRecuperacao(String valor) {
        if (valor == null) {
            return null;
        }
        String[] campos = valor.split(",", -1);
        if (campos.length != 3) {
            throw new IllegalArgumentException("Formato inválido no ponto de recuperação");
        }
        return new DefinicaoMapa.Pose(Integer.parseInt(campos[0]), Integer.parseInt(campos[1]),
                Direcao.valueOf(campos[2]));
    }

    private static List<NpcDeMapa> lerNpcs(DefinicaoMapa mapa, Properties dados, Properties poses) {
        String prefixo = "npc.";
        var regioes = new java.util.HashSet<String>();
        var indices = new java.util.HashSet<Integer>();
        return dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixo))
                .sorted().map(chave -> {
                    String[] campos = dados.getProperty(chave).split(",", -1);
                    String id = chave.substring(prefixo.length());
                    if (campos.length != 5) {
                        throw new IllegalArgumentException("Formato inválido em " + chave);
                    }
                    int indice = Integer.parseInt(campos[4]);
                    if (mapa.indiceArena() >= 0 ? indice < 0 || !indices.add(indice) : indice != -1) {
                        throw new IllegalArgumentException("Índice de encontro inválido ou repetido: " + id);
                    }
                    if (!regioes.add(campos[3])) {
                        throw new IllegalArgumentException("Região de NPC repetida: " + campos[3]);
                    }
                    RegiaoDeInteracao regiao = mapa.regioes().stream()
                            .filter(item -> item.id().equals(campos[3]) && item.tipo() == RegiaoDeInteracao.Tipo.NPC)
                            .findFirst().orElseThrow(() -> new IllegalArgumentException("Região ausente para " + id));
                    return new NpcDeMapa(id, Integer.parseInt(campos[0]), Integer.parseInt(campos[1]),
                            Direcao.valueOf(campos[2]), regiao, indice,
                            RepositorioDeSpritesDeExploracao.poseEstatica(id, poses.getProperty("pose." + id)));
                }).toList();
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
                var pes = MovimentoDoAvatar.areaDosPes(portal.chegadaX(), portal.chegadaY());
                if (!colisao(destino.id(), true).permite(pes) || !colisao(destino.id(), false).permite(pes)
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
            if (!temPiso(mapa, regiao, colisao)) {
                throw new IllegalArgumentException("Região sem piso caminhável: " + regiao.id());
            }
            anteriores.add(regiao);
        }
    }

    private static boolean temPiso(DefinicaoMapa mapa, RegiaoDeInteracao regiao, MapaDeColisao colisao) {
        var alcance = InteracaoPorProximidade.areaDeAlcance(regiao);
        for (int y = alcance.y; y <= alcance.getMaxY(); y++) {
            for (int x = alcance.x; x <= alcance.getMaxX(); x++) {
                if (regiao.area().intersects(MovimentoDoAvatar.areaDosPes(x, y))) continue;
                if (colisao.permite(MovimentoDoAvatar.areaDosPes(x, y))
                        && InteracaoPorProximidade.encontrar(mapa, List.of(), x, y)
                                .filter(regiao::equals).isPresent()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static MapaDeColisao lerColisao(DefinicaoMapa mapa, Properties dados, String prefixo,
                                          List<NpcDeMapa> npcs) {
        String prefixoLinha = prefixo + "linha.";
        List<String> linhas = new ArrayList<>();
        long total = dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixoLinha)).count();
        if (total != 0) {
            if (total != mapa.linhas()) {
                throw new IllegalArgumentException("A máscara precisa de " + mapa.linhas() + " linhas");
            }
            for (int y = 0; y < mapa.linhas(); y++) {
                String linha = dados.getProperty(prefixoLinha + y);
                if (linha == null) {
                    throw new IllegalArgumentException("Linha de colisão ausente: " + y);
                }
                linhas.add(linha);
            }
        }
        var colisao = new MapaDeColisao(mapa, linhas, valoresComPrefixo(dados, prefixo + "ajuste."),
                valoresComPrefixo(dados, prefixo + "caminho."), valoresComPrefixo(dados, prefixo + "obstaculo."));
        validarColisao(mapa, colisao, npcs);
        return colisao;
    }

    private static List<String> valoresComPrefixo(Properties dados, String prefixo) {
        return dados.stringPropertyNames().stream().filter(chave -> chave.startsWith(prefixo))
                .sorted().map(dados::getProperty).toList();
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
