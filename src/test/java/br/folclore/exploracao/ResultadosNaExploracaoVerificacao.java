package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.batalha.Batalha;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.ConfiguracoesUi;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.componentes.MiniMapa;
import br.folclore.ui.componentes.ProjecaoDoMapa;
import br.folclore.ui.telas.Tela;
import br.folclore.ui.telas.TelaBatalha;
import br.folclore.ui.telas.TelaDerrota;
import br.folclore.ui.telas.TelaDialogo;
import br.folclore.ui.telas.TelaCreditos;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaVitoria;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

public final class ResultadosNaExploracaoVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDeMapas();
        var heroi = new Saci();
        var sessao = new SessaoDeJogo(new Equipe(heroi));
        var estado = new EstadoExploracao(catalogo.obter("arena_fogo"), "saci");
        var gerenciador = new GerenciadorVerificacao();
        var tela = new TelaExploracao(catalogo, sessao, estado, gerenciador,
                new CheckpointDaClareira(sessao, dados -> true));
        sessao.visitarArena(0);
        gerenciador.trocarPara(tela);

        desafio(gerenciador, estado, 840, 435);
        conferir(gerenciador.atual == tela, "NPC futuro mantém a exploração");
        var oponente = sessao.getProximoEncontro();
        desafio(gerenciador, estado, 116, 525);
        toque(gerenciador, KeyEvent.VK_ENTER);
        toque(gerenciador, KeyEvent.VK_ENTER);
        toque(gerenciador, KeyEvent.VK_F);
        drenarCombate(gerenciador);
        conferir(gerenciador.atual == tela && oponente == sessao.getProximoEncontro() && sessao.moedas() == 0,
                "Fuga preserva adversário e economia");

        desafio(gerenciador, estado, 116, 525);
        vencerBatalha(gerenciador);
        var resultado = gerenciador.atual;
        resultado.aoPressionarTecla(KeyEvent.VK_ENTER);
        resultado.aoPressionarTecla(KeyEvent.VK_ENTER);
        conferir(gerenciador.atual == tela && estado.x() == 116 && sessao.getEncontrosVencidos() == 1,
                "Vitória volta à mesma pose e avança uma fase");
        conferir(sessao.moedas() == 20 && sessao.inventario().quantidades().values().stream().mapToInt(i -> i).sum() == 1,
                "Vitória entrega moedas e item uma vez");

        desafio(gerenciador, estado, 840, 435);
        var batalha = obterBatalha(gerenciador);
        heroi.receberDano(heroi.getPvAtual() - 1);
        batalha.acaoAtacar();
        batalha.executarTurnoDoInimigo();
        drenarCombate(gerenciador);
        conferir(gerenciador.atual instanceof TelaDerrota, "Queda total abre derrota");
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(estado.mapaId().equals("clareira_inicial") && estado.x() == 738 && sessao.getEncontrosVencidos() == 0,
                "Derrota recupera na Clareira");
        conferir(sessao.moedas() == 20 && heroi.getPvAtual() == heroi.getPvMaximo(), "Recuperação preserva moedas");

        PortaisVerificacao.concluirCampanha(sessao);
        conferir(sessao.elenco().idsDisponiveis().size() == 12, "Chefes no Fácil liberam elenco");
        sessao.selecionarDificuldade(0, Dificuldade.MEDIO);
        sessao.visitarArena(0);
        sessao.registrarVitoriaNoEncontro();
        var recarregada = SessaoDeJogo.restaurar(sessao.exportarEstado());
        recarregada.visitarArena(0);
        conferir(recarregada.getEncontrosVencidos() == 1 && recarregada.dificuldadeDaTentativa() == Dificuldade.MEDIO,
                "Retomada do Médio");
        verificarRevanche(catalogo, sessao, gerenciador);
        verificarRestauracaoDasArenas(catalogo);
    }

    private static void verificarRestauracaoDasArenas(CatalogoDeMapas catalogo) throws Exception {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var gerenciador = new GerenciadorVerificacao();
        for (String elemento : List.of("fogo", "planta", "agua")) {
            String arena = "arena_" + elemento;
            int indice = catalogo.obter(arena).indiceArena();
            var destruida = catalogo.carregarImagem(arena, true);
            var restaurada = catalogo.carregarImagem(arena);
            for (Dificuldade dificuldade : Dificuldade.values()) {
                conferir(sessao.selecionarDificuldade(indice, dificuldade), "Seleciona " + dificuldade + " em " + arena);
                sessao = SessaoDeJogo.restaurar(sessao.exportarEstado());
                var tela = entrarNaArena(catalogo, sessao, gerenciador, elemento);
                conferir(sessao.dificuldadeDaTentativa() == dificuldade && sessao.getEncontrosVencidos() == 0,
                        "Nova dificuldade começa no primeiro encontro");
                conferirVisual(catalogo, tela, destruida, dificuldade.id() + "-entrada-destruida");
                sessao.registrarVitoriaNoEncontro();
                sessao.registrarVitoriaNoEncontro();
                conferirVisual(catalogo, tela, destruida, dificuldade.id() + "-antes-do-chefe");
                vencerChefe(catalogo, gerenciador, tela);
                conferir(sessao.progressoDeArenas().concluida(indice, dificuldade), "Chefe vencido em " + dificuldade);
                conferirVisual(catalogo, tela, restaurada, dificuldade.id() + "-apos-chefe");
            }
            sessao.selecionarDificuldade(indice, Dificuldade.MEDIO);
            sessao = SessaoDeJogo.restaurar(sessao.exportarEstado());
            var tela = entrarNaArena(catalogo, sessao, gerenciador, elemento);
            conferirVisual(catalogo, tela, restaurada, "retorno-ao-medio-concluido");
        }
    }

    private static void vencerChefe(CatalogoDeMapas catalogo, GerenciadorVerificacao gerenciador, TelaExploracao tela)
            throws Exception {
        var estado = tela.estado();
        var chefe = catalogo.npcs(estado.mapaId()).stream().filter(npc -> npc.indiceEncontro() == 2)
                .findFirst().orElseThrow();
        var ponto = PortaisVerificacao.pontoDeAproximacao(catalogo, estado.mapaId(), chefe.regiao());
        desafio(gerenciador, estado, ponto.x, ponto.y);
        avancarDialogos(gerenciador);
        vencerBatalha(gerenciador);
        toque(gerenciador, KeyEvent.VK_ENTER);
        avancarDialogos(gerenciador);
        if (gerenciador.atual instanceof TelaCreditos) {
            toque(gerenciador, KeyEvent.VK_ENTER);
        }
        conferir(gerenciador.atual == tela && estado.x() == ponto.x && estado.y() == ponto.y,
                "Vitória contra o chefe volta à mesma posição");
    }

    private static TelaExploracao entrarNaArena(CatalogoDeMapas catalogo, SessaoDeJogo sessao,
                                                 GerenciadorVerificacao gerenciador, String elemento) {
        var clareira = catalogo.obter("clareira_inicial");
        var estado = new EstadoExploracao(clareira, "saci");
        var tela = new TelaExploracao(catalogo, sessao, estado, gerenciador,
                new CheckpointDaClareira(sessao, dados -> true));
        gerenciador.trocarPara(tela);
        var regiao = clareira.regioes().stream().filter(item -> item.id().equals("clareira_" + elemento))
                .findFirst().orElseThrow();
        var ponto = PortaisVerificacao.pontoDeAproximacao(catalogo, clareira.id(), regiao);
        desafio(gerenciador, estado, ponto.x, ponto.y);
        toque(gerenciador, KeyEvent.VK_LEFT);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(estado.mapaId().equals("arena_" + elemento), "Portal para " + elemento);
        return tela;
    }

    private static void avancarDialogos(GerenciadorVerificacao gerenciador) {
        for (int i = 0; i < 30 && gerenciador.atual instanceof TelaDialogo; i++) {
            toque(gerenciador, KeyEvent.VK_ENTER);
        }
    }

    private static void conferirVisual(CatalogoDeMapas catalogo, TelaExploracao tela, BufferedImage imagem, String fase)
            throws Exception {
        var estado = tela.estado();
        var cena = RenderizacaoDaExploracaoVerificacao.salvar(tela, estado.mapaId() + "-" + fase);
        var esperado = new BufferedImage(cena.getWidth(), cena.getHeight(), BufferedImage.TYPE_INT_RGB);
        var camera = new ProjecaoDoMapa(estado.mapa(), ConfiguracoesUi.LARGURA, cena.getHeight(), ConfiguracoesUi.ZOOM_MAPA);
        camera.acompanhar(estado.x(), estado.y());
        var graficos = esperado.createGraphics();
        try {
            camera.desenhar(graficos, imagem);
            new MiniMapa(estado.mapa(), imagem, catalogo.npcs(estado.mapaId()))
                    .desenhar(graficos, estado, camera, tela.sessao());
        } finally {
            graficos.dispose();
        }
        conferir(cena.getRGB(20, 20) == esperado.getRGB(20, 20), "Imagem do cenário em " + estado.mapaId() + " " + fase);
        conferir(cena.getRGB(990, 44) == esperado.getRGB(990, 44),
                "Imagem do minimapa em " + estado.mapaId() + " " + fase);
    }

    private static void verificarRevanche(CatalogoDeMapas catalogo, SessaoDeJogo sessao,
                                            GerenciadorVerificacao gerenciador) throws Exception {
        sessao.selecionarDificuldade(0, Dificuldade.FACIL);
        sessao.visitarArena(0);
        sessao.incluirNaEquipe("mula_sem_cabeca");
        sessao.getEquipe().trocarTitular(sessao.getEquipe().getMembros().size() - 1);
        var titular = sessao.getEquipe().getTitular();
        int xp = titular.getXp();
        var estado = new EstadoExploracao(catalogo.obter("arena_fogo"), "saci");
        var tela = new TelaExploracao(catalogo, sessao, estado, gerenciador,
                new CheckpointDaClareira(sessao, dados -> true));
        gerenciador.trocarPara(tela);
        desafio(gerenciador, estado, 116, 525);
        toque(gerenciador, KeyEvent.VK_LEFT);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(obterBatalha(gerenciador).getJogador() == titular, "Revanche aceita chefe recrutado como titular");
        vencerBatalha(gerenciador);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(sessao.moedas() == 40 && titular.getXp() == xp && sessao.getGinasiosVencidos() == 3,
                "Pós-jogo preserva XP e campanha");
    }

    private static void desafio(GerenciadorVerificacao gerenciador, EstadoExploracao estado, int x, int y) {
        estado.atualizarPose(x, y, Direcao.NORTE);
        toque(gerenciador, KeyEvent.VK_E);
    }

    private static void vencerBatalha(GerenciadorVerificacao gerenciador) throws Exception {
        var batalha = obterBatalha(gerenciador);
        batalha.getInimigo().receberDano(batalha.getInimigo().getPvAtual() - 1);
        batalha.acaoAtacar();
        drenarCombate(gerenciador);
        conferir(gerenciador.atual instanceof TelaVitoria, "Vitória encaminhada");
    }

    private static void drenarCombate(GerenciadorVerificacao gerenciador) {
        for (int i = 0; i < 70 && gerenciador.atual instanceof TelaBatalha; i++) {
            toque(gerenciador, KeyEvent.VK_ENTER);
            gerenciador.atualizar();
        }
    }

    private static Batalha obterBatalha(GerenciadorVerificacao gerenciador) throws Exception {
        conferir(gerenciador.atual instanceof TelaBatalha, "NPC abriu a batalha");
        var campo = TelaBatalha.class.getDeclaredField("batalha");
        campo.setAccessible(true);
        return (Batalha) campo.get(gerenciador.atual);
    }

    static void toque(GerenciadorDeTelas gerenciador, int codigo) {
        gerenciador.aoPressionarTecla(codigo);
        gerenciador.aoSoltarTecla(codigo);
    }

    static final class GerenciadorVerificacao extends GerenciadorDeTelas {
        Tela atual;

        @Override
        public void trocarPara(Tela tela) {
            super.trocarPara(tela);
            atual = tela;
        }
    }
}
