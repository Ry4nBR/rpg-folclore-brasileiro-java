package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import static br.folclore.exploracao.ResultadosNaExploracaoVerificacao.toque;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.componentes.CarregadorDeImagens;
import br.folclore.ui.componentes.RepositorioDeRetratos;
import br.folclore.ui.telas.TelaConversaDaCuca;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaEquipe;
import br.folclore.ui.telas.TelaMenuClareira;
import br.folclore.ui.telas.TelaPoderes;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;

public final class ConversaDaCucaVerificacao {
    public static void main(String[] args) throws Exception {
        for (String id : List.of("cuca", "batatao")) {
            var retrato = CarregadorDeImagens.carregarDisponivel("/retratos/" + id + "_portrait.png");
            conferir(retrato != null && retrato == RepositorioDeRetratos.obter(id), "Retrato atualizado de " + id);
        }
        var catalogo = new CatalogoDeMapas();
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        PortaisVerificacao.concluirCampanha(sessao);
        for (String id : List.of("mae_de_ouro", "iara", "honorato")) {
            conferir(sessao.incluirNaEquipe(id), "Preparar equipe de seis aliados");
        }
        var estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), "saci");
        estado.atualizarPose(724, 596, Direcao.NORTE);
        int[] gravacoes = {0};
        var checkpoint = new CheckpointDaClareira(sessao, dados -> {
            gravacoes[0]++;
            return true;
        });
        var gerenciador = new ResultadosNaExploracaoVerificacao.GerenciadorVerificacao();
        var exploracao = new TelaExploracao(catalogo, sessao, estado, gerenciador, checkpoint);
        gerenciador.trocarPara(exploracao);
        toque(gerenciador, KeyEvent.VK_E);
        conferir(gerenciador.atual instanceof TelaConversaDaCuca, "Abrir acolhimento");
        RenderizacaoDaExploracaoVerificacao.salvar(gerenciador.atual, "conversa-cuca");
        toque(gerenciador, KeyEvent.VK_W);
        gerenciador.atualizar();
        conferir(estado.x() == 724 && estado.y() == 596, "Conversa suspende caminhada");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == exploracao, "Esc fecha conversa sem abrir menu");
        toque(gerenciador, KeyEvent.VK_E);
        gerenciador.aoClicar(410, 490);
        conferir(gerenciador.atual == exploracao, "Nao por mouse volta ao mapa");
        toque(gerenciador, KeyEvent.VK_E);
        gerenciador.aoClicar(260, 490);
        conferir(gerenciador.atual instanceof TelaMenuClareira, "Sim por mouse abre menu");
        var menu = gerenciador.atual;
        var equipe = RenderizacaoDaExploracaoVerificacao.salvar(menu, "cuca-ajuda-equipe");
        gerenciador.aoMoverMouse(480, 164);
        var loja = RenderizacaoDaExploracaoVerificacao.salvar(menu, "cuca-ajuda-comprar");
        conferir(!Arrays.equals(equipe.getRGB(208, 368, 700, 100, null, 0, 700),
                loja.getRGB(208, 368, 700, 100, null, 0, 700)), "Mouse troca a fala de ajuda");
        toque(gerenciador, KeyEvent.VK_DOWN);
        var dificuldade = RenderizacaoDaExploracaoVerificacao.salvar(menu, "cuca-ajuda-dificuldade");
        conferir(!Arrays.equals(loja.getRGB(208, 368, 700, 100, null, 0, 700),
                dificuldade.getRGB(208, 368, 700, 100, null, 0, 700)), "Teclado troca a fala de ajuda");
        for (var membro : sessao.getEquipe().getMembros()) {
            membro.receberDano(membro.getPvAtual());
        }
        int moedas = sessao.moedas();
        toque(gerenciador, KeyEvent.VK_DOWN);
        toque(gerenciador, KeyEvent.VK_ENTER);
        conferir(gerenciador.atual == menu, "Cura permanece no menu da Cuca");
        conferir(sessao.getEquipe().getMembros().stream()
                .allMatch(membro -> membro.getPvAtual() == membro.getPvMaximo()), "Curar os seis, inclusive nocauteados");
        conferir(sessao.moedas() == moedas && gravacoes[0] == 1, "Cura gratuita salva uma vez");
        RenderizacaoDaExploracaoVerificacao.salvar(menu, "cuca-ferimentos-curados");
        var falha = new TelaMenuClareira(gerenciador, sessao, estado, () -> {},
                new CheckpointDaClareira(sessao, dados -> false));
        sessao.getEquipe().getTitular().receberDano(10);
        falha.aoClicar(480, 260);
        conferir(sessao.getEquipe().getTitular().getPvAtual() == sessao.getEquipe().getTitular().getPvMaximo(),
                "Falha de save preserva cura aplicada");
        RenderizacaoDaExploracaoVerificacao.salvar(falha, "cuca-cura-falha-save");
        gerenciador.aoClicar(480, 286);
        conferir(gerenciador.atual instanceof TelaPoderes, "Poderes abre direto no menu da Cuca");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == menu, "Sair de Poderes retorna à Cuca");
        gerenciador.aoClicar(480, 85);
        var menuDeEquipe = gerenciador.atual;
        conferir(menuDeEquipe instanceof TelaEquipe, "A Cuca continua abrindo a equipe");
        gerenciador.aoClicar(845, 45);
        conferir(gerenciador.atual == menuDeEquipe, "Equipe não tem atalho de Poderes");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == exploracao, "Voltar retoma exploracao");
    }
}
