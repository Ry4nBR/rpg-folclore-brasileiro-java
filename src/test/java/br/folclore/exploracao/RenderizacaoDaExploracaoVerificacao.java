package br.folclore.exploracao;

import br.folclore.batalha.Batalha;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.MaeDeOuro;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.telas.Tela;
import br.folclore.ui.telas.TelaBatalha;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaMenuClareira;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

public final class RenderizacaoDaExploracaoVerificacao {
    private static final Path PREVIAS = Path.of("target", "verificacoes-exploracao");

    public static void main(String[] args) throws IOException {
        RecursosDeMapaVerificacao.main(args);
        RecursosDeSpriteVerificacao.main(args);
        var mapas = new CatalogoDeMapas();
        var folhas = new RepositorioDeSpritesDeExploracao();
        var gerenciador = new GerenciadorDeTelas();
        var clareira = mapas.obter("clareira_inicial");
        for (String id : List.of("saci", "lobisomem", "negrinho_do_pastoreio")) {
            var folha = folhas.obter(id);
            conferir(folha.passos() == (id.equals("saci") ? 2 : 4), "Quadros de " + id);
            var sessao = new SessaoDeJogo(new Equipe(CatalogoDePersonagens.criar(id)));
            var estado = new EstadoExploracao(clareira, id);
            salvar(new TelaExploracao(mapas, sessao, estado), "avatar-" + id);
        }

        var saci = CatalogoDePersonagens.criar("saci");
        var sessao = new SessaoDeJogo(new Equipe(saci));
        BufferedImage anterior = null;
        int totalNpcs = 0;
        for (String id : List.of("clareira_inicial", "arena_fogo", "arena_planta", "arena_agua")) {
            var mapa = mapas.obter(id);
            for (var npc : mapas.npcs(id)) {
                totalNpcs++;
                var animacao = npc.pose().animacao();
                long duracao = animacao.getDuracaoMs();
                int quantidade = switch (npc.id()) {
                    case "capelobo" -> 32;
                    case "caipora" -> 20;
                    default -> 16;
                };
                var quadros = new java.util.HashSet<BufferedImage>();
                for (int indice = 0; indice < quantidade; indice++) {
                    var quadro = animacao.quadroEm(duracao * indice / quantidade);
                    int[] pixels = quadro.getRGB(0, 0, quadro.getWidth(), quadro.getHeight(), null, 0, quadro.getWidth());
                    conferir(java.util.Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) > 127)
                                    && java.util.Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) == 0),
                            "Quadro visível e transparente de " + npc.id());
                    quadros.add(quadro);
                }
                conferir(quadros.size() == quantidade && animacao.quadroEm(duracao) == animacao.quadroEm(0),
                        "Ciclo de " + quantidade + " quadros de " + npc.id());
                if (npc.id().equals("capelobo")) {
                    conferir(duracao == 4000 && npc.pose().imagem().getWidth() == 156
                            && npc.pose().imagem().getHeight() == 313, "Grade 8 × 4 do Capelobo");
                    var estadoCapelobo = new EstadoExploracao(mapa, "saci");
                    estadoCapelobo.atualizarPose(npc.x(), npc.y() + 28, Direcao.NORTE);
                    salvar(new TelaExploracao(mapas, sessao, estadoCapelobo), "arena_planta-capelobo-animado");
                }
            }
            salvar(new TelaExploracao(mapas, sessao, new EstadoExploracao(mapa, "saci")), id);
            if (mapa.indiceArena() >= 0) {
                var quadro = salvar(new TelaBatalha(gerenciador, new Batalha(saci, new MaeDeOuro()),
                        resultado -> {}, mapa.indiceArena()), "combate-" + id);
                conferir(anterior == null || anterior.getRGB(475, 200) != quadro.getRGB(475, 200),
                        "Fundo temático de " + id);
                anterior = quadro;
            }
        }
        conferir(totalNpcs == 10, "Dez NPCs renderizados");
        var npcBatatao = mapas.npcs("arena_fogo").stream().filter(npc -> npc.id().equals("batatao"))
                .findFirst().orElseThrow();
        var poseBatatao = npcBatatao.pose();
        var batatao = poseBatatao.imagem();
        var folhaBatatao = CarregadorDeImagens.carregarDisponivel("/spritesheet/spritesheet_batatao.png");
        conferir(batatao.getWidth() == 313 && batatao.getHeight() == 313
                && batatao.getRGB(150, 150) == folhaBatatao.getRGB(150, 150),
                "NPC do Batatão começa com o primeiro quadro da folha de batalha");
        var animacao = poseBatatao.animacao();
        conferir(animacao != null && animacao.getDuracaoMs() == 1600
                && animacao.quadroEm(500) != animacao.quadroEm(0) && animacao.quadroEm(1600) == animacao.quadroEm(0),
                "O Batatão anima e repete a folha no mapa");
        conferir(Math.abs(poseBatatao.escala() * batatao.getWidth() - 96) < 0.001,
                "O Batatão tem o dobro do tamanho padrão na exploração");
        var estadoFogo = new EstadoExploracao(mapas.obter("arena_fogo"), "saci");
        estadoFogo.atualizarPose(npcBatatao.x() - 24, npcBatatao.y() + 24, Direcao.NORTE);
        salvar(new TelaExploracao(mapas, sessao, estadoFogo), "arena_fogo-batatao-animado");
        var maeDeOuro = mapas.npcs("arena_fogo").stream().filter(npc -> npc.id().equals("mae_de_ouro"))
                .findFirst().orElseThrow();
        var animacaoMae = maeDeOuro.pose().animacao();
        conferir(animacaoMae != null && animacaoMae.getDuracaoMs() == 3200
                && animacaoMae.quadroEm(3000) != animacaoMae.quadroEm(0)
                && animacaoMae.quadroEm(3200) == animacaoMae.quadroEm(0)
                && (animacaoMae.quadroEm(0).getRGB(0, 0) >>> 24) == 0,
                "A Mãe de Ouro usa a folha animada com transparência no mapa");
        estadoFogo.atualizarPose(maeDeOuro.x() + 24, maeDeOuro.y() + 24, Direcao.NORTE);
        salvar(new TelaExploracao(mapas, sessao, estadoFogo), "arena_fogo-mae_de_ouro-animada");
        var mula = mapas.npcs("arena_fogo").stream().filter(npc -> npc.id().equals("mula_sem_cabeca"))
                .findFirst().orElseThrow();
        var poseMula = mula.pose();
        var animacaoMula = poseMula.animacao();
        conferir(animacaoMula != null && animacaoMula.getDuracaoMs() == 1600
                && animacaoMula.quadroEm(1500) != animacaoMula.quadroEm(0)
                && animacaoMula.quadroEm(1600) == animacaoMula.quadroEm(0)
                && Math.abs(poseMula.escala() * poseMula.imagem().getHeight() - 96) < 0.001,
                "A Mula sem Cabeça usa a folha animada com escala dupla no mapa");
        estadoFogo.atualizarPose(mula.x() - 24, mula.y() + 24, Direcao.NORTE);
        salvar(new TelaExploracao(mapas, sessao, estadoFogo), "arena_fogo-mula_sem_cabeca-animada");
        salvar(new TelaMenuClareira(gerenciador, sessao, new EstadoExploracao(clareira, "saci"), () -> {},
                new CheckpointDaClareira(sessao, dados -> true)), "menu-cuca");
    }

    static BufferedImage salvar(Tela tela, String nome) throws IOException {
        Files.createDirectories(PREVIAS);
        var imagem = new BufferedImage(tela.largura(), ConfiguracoesUi.ALTURA, BufferedImage.TYPE_INT_RGB);
        var graficos = imagem.createGraphics();
        try {
            tela.desenhar(graficos);
        } finally {
            graficos.dispose();
        }
        ImageIO.write(imagem, "png", PREVIAS.resolve(nome + ".png").toFile());
        return imagem;
    }

    static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
