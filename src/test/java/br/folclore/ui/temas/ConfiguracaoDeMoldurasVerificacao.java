package br.folclore.ui.temas;

import static br.folclore.ui.temas.MoldurasVerificacao.conferir;
import br.folclore.ui.GerenciadorDeTelas;
import br.folclore.ui.telas.Tela;
import br.folclore.ui.telas.TelaConfiguracoes;
import br.folclore.ui.telas.TelaInicial;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.Arrays;

public final class ConfiguracaoDeMoldurasVerificacao {
    public static void main(String[] args) throws Exception {
        var pasta = Files.createTempDirectory("folclore-temas-");
        var arquivo = pasta.resolve("interface.properties");
        try {
            var temas = new TemasDaInterface(arquivo);
            conferir(temas.dialogos().equals(new TemasDaInterface.Dialogos(false, false)),
                    "As preferências ausentes preservam o texto e o avanço padrão");
            boolean[] voltou = {false};
            var tela = new TelaConfiguracoes(temas, () -> voltou[0] = true);
            int[] original = previa(tela);
            tela.aoPressionarTecla(KeyEvent.VK_RIGHT);
            conferir(!Arrays.equals(original, previa(tela)), "Mudar a seleção atualiza a prévia");
            conferir(temas.atual().equals(CatalogoDeMolduras.ORIGINAL) && !Files.exists(arquivo),
                    "A prévia não altera a preferência");
            tela.aoPressionarTecla(KeyEvent.VK_ENTER);
            conferir(temas.atual().id().equals("folhagem") && new TemasDaInterface(arquivo).atual().equals(temas.atual()),
                    "Tema ativo e preservado após recarregar");
            tela.aoClicar(400, 397);
            tela.aoClicar(770, 480);
            conferir(temas.atual().id().equals("folhas_douradas"), "Mouse seleciona e salva o último tema");
            var preferencias = new TemasDaInterface.Dialogos(true, true);
            tela.aoPressionarTecla(KeyEvent.VK_T);
            tela.aoClicar(755, 424);
            conferir(!temas.dialogos().equals(preferencias), "O rascunho não se aplica antes de salvar");
            tela.aoPressionarTecla(KeyEvent.VK_ENTER);
            conferir(temas.dialogos().equals(preferencias), "Salva a personalização dos diálogos");
            conferir(new TemasDaInterface(arquivo).dialogos().equals(preferencias), "Recarrega a personalização");
            conferir(temas.salvar(CatalogoDeMolduras.ORIGINAL)
                            && new TemasDaInterface(arquivo).dialogos().equals(preferencias),
                    "Trocar o tema conserva as preferências de diálogo");
            tela.aoPressionarTecla(KeyEvent.VK_ESCAPE);
            conferir(voltou[0], "Volta pelo teclado");
            Files.writeString(arquivo, "tema_molduras=tema_removido");
            conferir(new TemasDaInterface(arquivo).atual().equals(CatalogoDeMolduras.ORIGINAL), "Tema inexistente");
            var invalido = new TemasDaInterface(arquivo.resolve("interface.properties"));
            conferir(!invalido.salvar(temas.atual()) && invalido.atual().equals(CatalogoDeMolduras.ORIGINAL),
                    "Falha ao salvar conserva o tema ativo");

            Tela[] aberta = {null};
            var gerenciador = new GerenciadorDeTelas() {
                @Override
                public void trocarPara(Tela tela) {
                    aberta[0] = tela;
                    super.trocarPara(tela);
                }
            };
            var inicio = new TelaInicial(gerenciador, pasta.resolve("save.properties"));
            inicio.aoClicar(480, 405);
            conferir(aberta[0] instanceof TelaConfiguracoes, "O menu inicial abre Configurações");
            inicio.aoPressionarTecla(KeyEvent.VK_DOWN);
            inicio.aoPressionarTecla(KeyEvent.VK_DOWN);
            inicio.aoPressionarTecla(KeyEvent.VK_ENTER);
            conferir(aberta[0] instanceof TelaConfiguracoes, "O menu inicial abre Configurações pelo teclado");
        } finally {
            Files.deleteIfExists(arquivo);
            Files.deleteIfExists(pasta);
        }
    }

    private static int[] previa(Tela tela) {
        var imagem = new BufferedImage(960, 540, BufferedImage.TYPE_INT_ARGB);
        var g = imagem.createGraphics();
        try {
            tela.desenhar(g);
        } finally {
            g.dispose();
        }
        return imagem.getRGB(637, 202, 258, 155, null, 0, 258);
    }
}
