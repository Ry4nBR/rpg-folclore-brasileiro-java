package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaMenuClareira;
import br.folclore.ui.telas.TelaConversaDaCuca;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class PortaisVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDeMapas();
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var clareira = catalogo.obter("clareira_inicial");
        var estado = new EstadoExploracao(clareira, "saci");
        var tela = new TelaExploracao(catalogo, sessao, estado);
        toque(tela, KeyEvent.VK_E);
        sim(tela);
        conferir(estado.x() == 456 && estado.y() == 504, "Sem portal fora da região");
        var planta = clareira.regioes().stream().filter(regiao -> regiao.id().equals("clareira_planta")).findFirst().orElseThrow();
        var perto = pontoDeAproximacao(catalogo, clareira.id(), planta);
        estado.atualizarPose(perto.x, perto.y, Direcao.LESTE);
        toque(tela, KeyEvent.VK_E);
        sim(tela);
        conferir(estado.mapaId().equals(clareira.id()), "Planta trancada no início");
        concluirCampanha(sessao);
        int verificadas = 0;
        for (String id : List.of("clareira_inicial", "arena_fogo", "arena_planta", "arena_agua")) {
            for (RegiaoDeInteracao regiao : catalogo.obter(id).regioes()) {
                if (regiao.tipo() != RegiaoDeInteracao.Tipo.PORTAL) {
                    continue;
                }
                verificarRota(catalogo, sessao, id, regiao);
                verificadas++;
            }
        }
        conferir(verificadas == 6, "Seis direções de teleporte");
        verificarFalhaAoCarregar();
        verificarCuca(catalogo);
    }

    private static void verificarCuca(CatalogoDeMapas catalogo) {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), "saci");
        var cuca = catalogo.npcs(estado.mapaId()).get(0);
        estado.atualizarPose(cuca.regiao().area().getCenterX(), cuca.regiao().area().getCenterY(), Direcao.NORTE);
        var gerenciador = new ResultadosNaExploracaoVerificacao.GerenciadorVerificacao();
        var tela = new TelaExploracao(catalogo, sessao, estado, gerenciador,
                new CheckpointDaClareira(sessao, dados -> true));
        gerenciador.trocarPara(tela);
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_E);
        conferir(gerenciador.atual instanceof TelaConversaDaCuca, "Cuca oferece ajuda antes do menu");
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(gerenciador.atual == tela, "Nao encerra a conversa");
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_E);
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_LEFT);
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(gerenciador.atual instanceof TelaMenuClareira, "Cuca abre menu na casa inferior");
        ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == tela && estado.mapaId().equals("clareira_inicial"),
                "Sair da Cuca retoma o patio");
    }

    private static void verificarRota(CatalogoDeMapas catalogo, SessaoDeJogo sessao, String origem,
                                      RegiaoDeInteracao regiao) {
        var portal = catalogo.portal(origem, regiao.id()).orElseThrow();
        var estado = new EstadoExploracao(catalogo.obter(origem), "saci");
        var tela = new TelaExploracao(catalogo, sessao, estado);
        var ponto = pontoDeAproximacao(catalogo, origem, regiao);
        double x = ponto.x;
        double y = ponto.y;
        estado.atualizarPose(x, y, Direcao.SUL);
        toque(tela, KeyEvent.VK_E);
        toque(tela, KeyEvent.VK_ENTER);
        conferir(estado.mapaId().equals(origem) && estado.x() == x && estado.y() == y, "Não preserva a pose");
        toque(tela, KeyEvent.VK_E);
        toque(tela, KeyEvent.VK_LEFT);
        toque(tela, KeyEvent.VK_ESCAPE);
        conferir(estado.mapaId().equals(origem) && estado.direcao() == Direcao.SUL, "Esc cancela");
        toque(tela, KeyEvent.VK_E);
        sim(tela);
        conferir(estado.mapaId().equals(portal.destino()) && estado.x() == portal.chegadaX()
                && estado.y() == portal.chegadaY() && estado.direcao() == portal.direcao(), "Chegada de " + portal.id());
        toque(tela, KeyEvent.VK_E);
        sim(tela);
        conferir(estado.mapaId().equals(portal.destino()), "Portal sem encadeamento");
    }

    private static void verificarFalhaAoCarregar() throws Exception {
        Path pasta = Path.of(PortaisVerificacao.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path origem = pasta.resolve("verificacao-origem.properties");
        Path destino = pasta.resolve("verificacao-destino.properties");
        String base = "colunas=20\nlinhas=15\ntile=48\ninicio.coluna=9\ninicio.linha=10\ninicio.direcao=NORTE\n";
        try {
            Files.writeString(origem, base + "id=origem\nimagem=/mapas/clareira_inicial.png\n"
                    + "regiao.saida=PORTAL,450,475,30,18\nportal.ida=saida,destino,402,510,LESTE\n");
            Files.writeString(destino, base + "id=destino\nimagem=/mapas/imagem-inexistente.png\n");
            var catalogo = new CatalogoDeMapas(List.of("/verificacao-origem.properties", "/verificacao-destino.properties"));
            var estado = new EstadoExploracao(catalogo.obter("origem"), "saci");
            var sessao = new SessaoDeJogo(new Equipe(new Saci()));
            var tela = new TelaExploracao(catalogo, sessao, estado);
            toque(tela, KeyEvent.VK_E);
            sim(tela);
            conferir(estado.mapaId().equals("origem") && estado.x() == 456 && estado.y() == 504
                    && estado.direcao() == Direcao.NORTE, "Destino inválido preserva a origem");
        } finally {
            Files.deleteIfExists(origem);
            Files.deleteIfExists(destino);
        }
    }

    static void concluirCampanha(SessaoDeJogo sessao) {
        for (int arena = 0; arena < 3; arena++) {
            sessao.visitarArena(arena);
            for (int encontro = 0; encontro < 3; encontro++) {
                sessao.registrarVitoriaNoEncontro();
            }
        }
    }

    static java.awt.Point pontoDeAproximacao(CatalogoDeMapas catalogo, String id, RegiaoDeInteracao regiao) {
        var mapa = catalogo.obter(id);
        var area = InteracaoPorProximidade.areaDeAlcance(regiao);
        for (int y = Math.max(0, area.y); y < Math.min(mapa.altura(), area.getMaxY()); y++) {
            for (int x = Math.max(0, area.x); x < Math.min(mapa.largura(), area.getMaxX()); x++) {
                if (catalogo.colisao(id).permite(MovimentoDoAvatar.areaDosPes(x, y))
                        && InteracaoPorProximidade.encontrar(mapa, catalogo.npcs(id), x, y)
                                .filter(regiao::equals).isPresent()) {
                    return new java.awt.Point(x, y);
                }
            }
        }
        throw new AssertionError("Sem aproximacao para " + regiao.id());
    }

    static void toque(TelaExploracao tela, int tecla) {
        tela.aoPressionarTecla(tecla);
        tela.aoSoltarTecla(tecla);
    }

    private static void sim(TelaExploracao tela) {
        toque(tela, KeyEvent.VK_LEFT);
        toque(tela, KeyEvent.VK_ENTER);
    }
}
