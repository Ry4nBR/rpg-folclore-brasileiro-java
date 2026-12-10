package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import static br.folclore.exploracao.ResultadosNaExploracaoVerificacao.toque;
import br.folclore.batalha.Batalha;
import br.folclore.modelo.Batatao;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import br.folclore.ui.telas.TelaDialogo;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaInicial;
import br.folclore.ui.telas.TelaSelecaoPersonagem;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class EntradaESaveNaClareiraVerificacao {
    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("folclore-entrada-");
        Path save = pasta.resolve("save.properties");
        try {
            verificarCancelarIntroducao(save);
            verificarNovoJogo(save);
            verificarContinuarV1(save);
            verificarContinuarV2(save);
            verificarSalvarESair(save);
            verificarFalhas(save);
        } finally {
            Files.deleteIfExists(save);
            Files.deleteIfExists(pasta);
        }
    }

    private static void verificarCancelarIntroducao(Path arquivo) {
        var gerenciador = menu(arquivo);
        var inicio = gerenciador.atual;
        gerenciador.aoClicar(480, 275);
        conferir(gerenciador.atual instanceof TelaDialogo, "Introdução aberta");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == inicio && !Files.exists(arquivo), "Esc cancela a introdução sem iniciar partida");
    }

    private static void verificarSalvarESair(Path arquivo) {
        var gerenciador = menu(arquivo);
        var menuInicial = gerenciador.atual;
        gerenciador.aoClicar(480, 338);
        var tela = clareira(gerenciador, "lobisomem");
        tela.sessao().inventario().adicionar("tonico_pitanga", 1);
        var esperado = tela.sessao().exportarEstado();
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(gerenciador.atual == tela, "Cancelar a saída mantém o mapa");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        toque(gerenciador, KeyEvent.VK_LEFT);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(gerenciador.atual == menuInicial, "Sai para o mesmo menu só após salvar");
        gerenciador.aoClicar(480, 338);
        conferir(clareira(gerenciador, "lobisomem").sessao().exportarEstado().equals(esperado),
                "Continuar carrega o checkpoint salvo na saída");
    }

    private static void verificarNovoJogo(Path arquivo) {
        String[] ids = {"saci", "lobisomem", "negrinho_do_pastoreio"};
        for (int i = 0; i < ids.length; i++) {
            var gerenciador = menu(arquivo);
            gerenciador.aoClicar(480, 275);
            for (int linha = 0; linha < 30 && gerenciador.atual instanceof TelaDialogo; linha++) {
                ResultadosNaExploracaoVerificacao.toque(gerenciador, KeyEvent.VK_ENTER);
            }
            conferir(gerenciador.atual instanceof TelaSelecaoPersonagem, "Introdução abre seleção");
            gerenciador.aoClicar(140 + i * 280, 240);
            gerenciador.aoClicar(480, 475);
            var tela = clareira(gerenciador, ids[i]);
            conferir(tela.sessao().getEquipe().getTitular() == tela.sessao().elenco().aliado(ids[i]).orElseThrow(),
                    "Escolha define titular e avatar");
            conferir("2".equals(GerenciadorDeSave.carregar(arquivo).orElseThrow().get("versao_save")), "Novo Jogo grava v2");
        }
    }

    private static void verificarContinuarV1(Path arquivo) throws Exception {
        try (var exemplo = EntradaESaveNaClareiraVerificacao.class.getResourceAsStream("/saves/save-v1.properties")) {
            Files.copy(exemplo, arquivo, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        var gerenciador = menu(arquivo);
        gerenciador.aoClicar(480, 338);
        var tela = clareira(gerenciador, "negrinho_do_pastoreio");
        conferir(tela.sessao().getEquipe().getTitular().getXp() == 20 && tela.sessao().moedas() == 0, "Migração v1");
        conferir("2".equals(GerenciadorDeSave.carregar(arquivo).orElseThrow().get("versao_save")), "Continuar atualiza v1");
    }

    private static void verificarContinuarV2(Path arquivo) {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        PortaisVerificacao.concluirCampanha(sessao);
        sessao.incluirNaEquipe("honorato");
        sessao.getEquipe().trocarTitular(3);
        sessao.selecionarDificuldade(2, Dificuldade.MEDIO);
        sessao.visitarArena(2);
        for (int etapa = 0; etapa < 3; etapa++) {
            sessao.registrarVitoriaNoEncontro();
        }
        sessao.selecionarDificuldade(0, Dificuldade.MEDIO);
        sessao.visitarArena(0);
        sessao.registrarVitoriaNoEncontro();
        var oponente = new Batatao();
        oponente.receberDano(oponente.getPvAtual() - 1);
        var batalha = Batalha.revanche(sessao.getEquipe(), oponente, Dificuldade.FACIL);
        batalha.iniciar();
        batalha.acaoAtacar();
        sessao.creditarVitoria(batalha);
        sessao.comprarPocao("tonico_pitanga", 1);
        var estado = new EstadoExploracao(new CatalogoDeMapas().obter("clareira_inicial"), "lobisomem");
        sessao.vincularExploracao(estado);
        conferir(GerenciadorDeSave.salvar(arquivo, sessao.exportarEstado()), "Fixture v2 gravada");

        var gerenciador = menu(arquivo);
        gerenciador.aoClicar(480, 338);
        var restaurada = clareira(gerenciador, "lobisomem").sessao();
        conferir(CatalogoDePersonagens.idDe(restaurada.getEquipe().getTitular()).equals("honorato"), "Titular do v2");
        conferir(restaurada.exportarEstado().equals(sessao.exportarEstado()) && restaurada.moedas() == 10
                && restaurada.pontosDeStatus() == 1 && restaurada.progressoDeArenas().fase(0, Dificuldade.MEDIO) == 1,
                "Elenco, itens, moedas, nível, pontos e dificuldades restaurados");
    }

    private static void verificarFalhas(Path arquivo) throws Exception {
        Files.writeString(arquivo, "versao_save=2\nelenco.ids=cuca\n");
        byte[] invalido = Files.readAllBytes(arquivo);
        var gerenciador = menu(arquivo);
        var tela = gerenciador.atual;
        gerenciador.aoClicar(480, 338);
        conferir(gerenciador.atual == tela && Arrays.equals(invalido, Files.readAllBytes(arquivo)),
                "Save inválido permanece intacto");
        Files.delete(arquivo);
        gerenciador = menu(arquivo);
        tela = gerenciador.atual;
        gerenciador.aoClicar(480, 338);
        conferir(gerenciador.atual == tela && !Files.exists(arquivo), "Save ausente conserva menu");
    }

    private static ResultadosNaExploracaoVerificacao.GerenciadorVerificacao menu(Path arquivo) {
        var gerenciador = new ResultadosNaExploracaoVerificacao.GerenciadorVerificacao();
        gerenciador.trocarPara(new TelaInicial(gerenciador, arquivo));
        return gerenciador;
    }

    private static TelaExploracao clareira(ResultadosNaExploracaoVerificacao.GerenciadorVerificacao gerenciador,
                                           String id) {
        conferir(gerenciador.atual instanceof TelaExploracao, "Entrada deve abrir exploração");
        var tela = (TelaExploracao) gerenciador.atual;
        conferir(tela.estado().mapaId().equals("clareira_inicial") && tela.estado().avatarId().equals(id)
                && tela.estado().x() == 456 && tela.estado().y() == 504, "Pose e avatar da Clareira");
        return tela;
    }
}
