package br.folclore;

import br.folclore.modelo.GolpesVerificacao;
import br.folclore.ui.componentes.SpriteAnimadoVerificacao;
import br.folclore.ui.efeitos.AnimacaoGifVerificacao;
import br.folclore.ui.telas.AnimacoesSaciVerificacao;
import br.folclore.ui.telas.SaidaDoMenuInicialVerificacao;
import br.folclore.ui.telas.TelaBatalhaVerificacao;
import br.folclore.ui.temas.ConfiguracaoDeMoldurasVerificacao;
import br.folclore.ui.temas.MoldurasVerificacao;

/** Executado por mvn test; qualquer falha de verificacao interrompe o build. */
public final class VerificacoesDoCombate {
    public static void main(String[] args) throws Exception {
        GolpesVerificacao.main(args);
        SpriteAnimadoVerificacao.main(args);
        AnimacaoGifVerificacao.main(args);
        TelaBatalhaVerificacao.main(args);
        AnimacoesSaciVerificacao.main(args);
        MoldurasVerificacao.main(args);
        ConfiguracaoDeMoldurasVerificacao.main(args);
        SaidaDoMenuInicialVerificacao.main(args);
    }
}
