package br.folclore.ui.telas;

import br.folclore.ui.GerenciadorDeTelas;
import java.awt.event.KeyEvent;
import java.nio.file.Path;

public final class SaidaDoMenuInicialVerificacao {
    public static void main(String[] args) {
        var gerenciador = new GerenciadorDeTelas();
        int[] saidas = {0};
        var menu = new TelaInicial(gerenciador, Path.of("target", "save-de-verificacao.properties"), () -> saidas[0]++);
        gerenciador.trocarPara(menu);
        gerenciador.aoClicar(480, 405);
        gerenciador.aoPressionarTecla(KeyEvent.VK_ESCAPE);
        gerenciador.aoPressionarTecla(KeyEvent.VK_ESCAPE);
        if (saidas[0] != 0) {
            throw new AssertionError("Segurar Esc ao voltar das configurações não deve encerrar o aplicativo.");
        }
        gerenciador.aoSoltarTecla(KeyEvent.VK_ESCAPE);
        gerenciador.aoPressionarTecla(KeyEvent.VK_ESCAPE);
        if (saidas[0] != 1) {
            throw new AssertionError("Nova pressão de Esc no menu inicial deve encerrar o aplicativo.");
        }
        gerenciador.aoClicar(480, 470);
        if (saidas[0] != 2) {
            throw new AssertionError("O botão Sair deve executar a mesma ação.");
        }
    }
}
