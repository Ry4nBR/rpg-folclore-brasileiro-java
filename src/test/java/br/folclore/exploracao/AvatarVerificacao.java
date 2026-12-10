package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.telas.TelaEquipe;
import br.folclore.ui.telas.TelaExploracao;
import br.folclore.ui.telas.TelaInicial;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.util.Arrays;

public final class AvatarVerificacao {
    public static void main(String[] args) throws Exception {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var catalogo = new CatalogoDeMapas();
        var estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), "saci");
        conferir(!estado.escolherAvatar("lobisomem", sessao.elenco()), "Inicial indisponível");
        conferir(!estado.escolherAvatar("mula_sem_cabeca", sessao.elenco()), "Adversário ainda bloqueado");
        PortaisVerificacao.concluirCampanha(sessao);
        sessao.incluirNaEquipe("mula_sem_cabeca");
        for (String id : CatalogoDePersonagens.ids()) {
            conferir(estado.escolherAvatar(id, sessao.elenco()), "Avatar desbloqueado disponível: " + id);
        }
        sessao.vincularExploracao(estado);
        var arquivo = Files.createTempFile("folclore-avatar-", ".properties");
        try {
            var gerenciador = new GerenciadorDeTelas();
            var tela = new TelaEquipe(gerenciador, sessao, estado, () -> {}, new CheckpointDaClareira(sessao, arquivo));
            tela.aoClicar(90, 272);
            tela.aoClicar(260, 495);
            conferir(CatalogoDePersonagens.idDe(sessao.getEquipe().getMembros().get(0)).equals("mula_sem_cabeca"),
                    "O botão Tornar titular leva o selecionado ao topo");
            var ativos = sessao.getEquipe().getMembros().stream().map(CatalogoDePersonagens::idDe).toList();
            var reserva = sessao.elenco().idsDisponiveis().stream().filter(id -> !ativos.contains(id)).toList();
            verificarSlots(sessao, tela, ativos.get(0), reserva.get(0));
            int indice = reserva.indexOf("iara");
            conferir(indice >= 0 && estado.escolherAvatar("saci", sessao.elenco()), "Iara na reserva");
            tela.aoPressionarTecla(KeyEvent.VK_RIGHT);
            for (int i = 0; i < indice; i++) tela.aoPressionarTecla(KeyEvent.VK_DOWN);
            tela.aoPressionarTecla(KeyEvent.VK_V);
            conferir(estado.avatarId().equals("iara") && estado.x() == 456 && estado.y() == 504
                    && CatalogoDePersonagens.idDe(sessao.getEquipe().getTitular()).equals("mula_sem_cabeca"),
                    "Usar na exploração seleciona o aliado da reserva e preserva a pose e o titular");
            var salvo = GerenciadorDeSave.carregar(arquivo).orElseThrow();
            conferir(salvo.get("avatar").equals("iara"), "Seleção atualiza o save");
            var menu = new ResultadosNaExploracaoVerificacao.GerenciadorVerificacao();
            menu.trocarPara(new TelaInicial(menu, arquivo));
            menu.aoClicar(480, 338);
            conferir(menu.atual instanceof TelaExploracao carregada
                    && carregada.estado().avatarId().equals("iara"), "Continuar desenha o avatar recrutado");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void verificarSlots(SessaoDeJogo sessao, TelaEquipe tela, String ativo, String reserva)
            throws Exception {
        var vazios = RenderizacaoDaExploracaoVerificacao.salvar(tela, "equipe-slots-vazios");
        sessao.inventario().adicionar("amuleto_tatu", 2);
        conferir(sessao.equiparAmuleto(ativo, "amuleto_tatu")
                        && sessao.equiparAmuleto(reserva, "amuleto_tatu"), "Ativo e reserva podem equipar");
        var equipados = RenderizacaoDaExploracaoVerificacao.salvar(tela, "equipe-slots-equipados");
        conferir(!Arrays.equals(vazios.getRGB(473, 123, 22, 22, null, 0, 22),
                        equipados.getRGB(473, 123, 22, 22, null, 0, 22)),
                "O item do ativo aparece na coluna final");
        conferir(!Arrays.equals(vazios.getRGB(893, 103, 22, 22, null, 0, 22),
                        equipados.getRGB(893, 103, 22, 22, null, 0, 22)),
                "O item da reserva aparece na coluna final");
    }
}
