package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import static br.folclore.exploracao.ResultadosNaExploracaoVerificacao.toque;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;
import br.folclore.ui.telas.TelaEquipe;
import br.folclore.ui.telas.TelaConfiguracoes;
import br.folclore.ui.telas.TelaExploracao;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;

public final class BarraDaExploracaoVerificacao {
    public static void main(String[] args) throws Exception {
        var catalogo = new CatalogoDeMapas();
        var saci = new Saci();
        var sessao = new SessaoDeJogo(new Equipe(saci));
        var estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), "saci");
        var gerenciador = new ResultadosNaExploracaoVerificacao.GerenciadorVerificacao();
        int[] gravacoes = {0};
        var checkpoint = new CheckpointDaClareira(sessao, dados -> {
            gravacoes[0]++;
            return true;
        });
        var tela = new TelaExploracao(catalogo, sessao, estado, gerenciador, checkpoint);
        gerenciador.trocarPara(tela);
        conferir(gerenciador.larguraDaTela() == 1200, "A exploração abre com a barra lateral");

        gerenciador.aoClicar(1023, 272);
        conferir(gerenciador.atual instanceof TelaConfiguracoes && gerenciador.larguraDaTela() == 1200,
                "Opções da barra abre a personalização sem mudar a largura");
        RenderizacaoDaExploracaoVerificacao.salvar(gerenciador.atual, "barra-opcoes");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == tela && gerenciador.larguraDaTela() == 1200, "Esc volta ao mapa");

        boolean[] cancelada = {false};
        tela.mostrarConfirmacao("Fogo", resposta -> cancelada[0] = !resposta);
        gerenciador.aoClicar(1137, 251);
        conferir(gerenciador.atual == tela, "Uma confirmação bloqueia o clique na barra");
        gerenciador.aoClicar(540, 500);
        conferir(cancelada[0], "Mouse cancela pelo botão Não");

        saci.receberDano(30);
        int ferido = saci.getPvAtual();
        gerenciador.aoClicar(1137, 251);
        conferir(gerenciador.atual instanceof TelaEquipe && gerenciador.larguraDaTela() == 1200,
                "Equipe abre pelo botão à direita");
        gerenciador.aoClicar(800, 495);
        gerenciador.aoClicar(475, 45);
        conferir(saci.getPvAtual() == ferido && gravacoes[0] == 0, "Serviços da Cuca exigem o menu da Clareira");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        conferir(gerenciador.atual == tela && gerenciador.larguraDaTela() == 1200,
                "Voltar da equipe retorna à exploração");

        sessao.inventario().adicionar("tonico_pitanga", 2);
        gerenciador.aoClicar(1137, 251);
        toque(gerenciador, KeyEvent.VK_M);
        conferir(gerenciador.atual instanceof TelaEquipe && gerenciador.larguraDaTela() == 1200,
                "A mochila aberta pela equipe mantém a largura da exploração");
        var mochilaDaEquipe = RenderizacaoDaExploracaoVerificacao.salvar(gerenciador.atual, "barra-mochila-equipe");
        conferir(mochilaDaEquipe.getRGB(985, 270) != Color.BLACK.getRGB(), "A barra é desenhada junto da mochila");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        gerenciador.aoPressionarTecla(KeyEvent.VK_W);
        gerenciador.aoClicar(1019, 251);
        gerenciador.aoClicar(1137, 251);
        gerenciador.atualizar();
        conferir(gerenciador.atual == tela && gerenciador.larguraDaTela() == 1200 && estado.y() == 504,
                "A mochila mantém a largura e suspende a caminhada e os botões da barra");
        RenderizacaoDaExploracaoVerificacao.salvar(tela, "barra-mochila");
        gerenciador.aoSoltarTecla(KeyEvent.VK_W);
        gerenciador.aoClicar(660, 408);
        verificarSlotNaMochila(sessao, tela);
        gerenciador.aoClicar(660, 408);
        conferir(saci.getPvAtual() > ferido && sessao.inventario().quantidade("tonico_pitanga") == 1
                        && gravacoes[0] == 1 && gerenciador.atual == tela,
                "Usar uma poção atualiza o inventário, os PV e o checkpoint");
        gerenciador.aoClicar(1019, 251);
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        gerenciador.aoClicar(1137, 251);
        conferir(gerenciador.atual instanceof TelaEquipe, "Esc fecha a mochila e reativa a barra");
        toque(gerenciador, KeyEvent.VK_ESCAPE);
        verificarRetratos(sessao, tela);
        int salvosAntes = gravacoes[0];
        gerenciador.aoClicar(1137, 272);
        conferir(gravacoes[0] == salvosAntes + 1 && gerenciador.atual == tela,
                "Salvar na segunda linha grava sem fechar o mapa");
    }

    private static void verificarSlotNaMochila(SessaoDeJogo sessao, TelaExploracao tela) throws Exception {
        var vazio = RenderizacaoDaExploracaoVerificacao.salvar(tela, "mochila-slot-vazio");
        int[] retrato = vazio.getRGB(501, 214, 20, 20, null, 0, 20);
        conferir(Arrays.stream(retrato).distinct().count() > 4, "Retrato visível ao lado do alvo da poção");
        sessao.inventario().adicionar("amuleto_tatu", 1);
        conferir(sessao.equiparAmuleto("saci", "amuleto_tatu"), "Equipe o amuleto antes de renderizar");
        var equipado = RenderizacaoDaExploracaoVerificacao.salvar(tela, "mochila-slot-equipado");
        int[] antes = vazio.getRGB(527, 214, 92, 20, null, 0, 92);
        int[] depois = equipado.getRGB(527, 214, 92, 20, null, 0, 92);
        conferir(!Arrays.equals(antes, depois), "O ícone ocupa o slot após equipar");
        conferir(Arrays.equals(vazio.getRGB(972, 308, 102, 66, null, 0, 102),
                        equipado.getRGB(972, 308, 102, 66, null, 0, 102)),
                "Equipar não altera o retrato na barra lateral");
        conferir(sessao.retirarAmuleto("saci"), "Retire o amuleto para verificar o slot vazio");
        var retirado = RenderizacaoDaExploracaoVerificacao.salvar(tela, "mochila-slot-retirado");
        conferir(Arrays.equals(antes, retirado.getRGB(527, 214, 92, 20, null, 0, 92)),
                "O slot volta ao estado vazio após retirar o amuleto");
    }

    private static void verificarRetratos(SessaoDeJogo sessao, TelaExploracao tela) throws Exception {
        PortaisVerificacao.concluirCampanha(sessao);
        for (String id : List.of("mae_de_ouro", "batatao", "mula_sem_cabeca")) {
            conferir(sessao.incluirNaEquipe(id), "Preenche seis vagas para verificar os retratos");
        }
        conferir(sessao.getEquipe().getMembros().size() == 6, "Seis membros ativos");
        var imagem = RenderizacaoDaExploracaoVerificacao.salvar(tela, "barra-equipe-ativa");
        int fundo = new Color(38, 50, 47).getRGB();
        int dourado = new Color(234, 193, 96).getRGB();
        for (int i = 0; i < 6; i++) {
            int x = 1000 + (i % 2) * 114;
            int y = 312 + (i / 2) * 73;
            int[] pixels = imagem.getRGB(x, y, 46, 46, null, 0, 46);
            conferir(Arrays.stream(pixels).anyMatch(cor -> cor != fundo), "Retrato visível na posição " + (i + 1));
        }
        conferir(imagem.getRGB(1023, 308) == dourado, "O titular tem destaque");
        var novoTitular = sessao.getEquipe().getMembros().get(5);
        conferir(sessao.getEquipe().trocarTitular(5) && sessao.getEquipe().getMembros().get(0) == novoTitular,
                "Troca move o titular à primeira posição");
        imagem = RenderizacaoDaExploracaoVerificacao.salvar(tela, "barra-titular-trocado");
        conferir(imagem.getRGB(1023, 308) == dourado && imagem.getRGB(1137, 454) != dourado,
                "O novo titular mantém a borda da primeira posição");
    }
}
