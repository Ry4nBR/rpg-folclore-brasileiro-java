package br.folclore.exploracao;

import static br.folclore.exploracao.RenderizacaoDaExploracaoVerificacao.conferir;
import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;

public final class AvatarVerificacao {
    public static void main(String[] args) {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        var catalogo = new CatalogoDeMapas();
        var estado = new EstadoExploracao(catalogo.obter("clareira_inicial"), "saci");
        conferir(!estado.escolherAvatar("lobisomem", sessao.elenco()), "Inicial indisponível");
        PortaisVerificacao.concluirCampanha(sessao);
        sessao.incluirNaEquipe("mula_sem_cabeca");
        sessao.getEquipe().trocarTitular(3);
        conferir(estado.escolherAvatar("lobisomem", sessao.elenco()), "Inicial desbloqueado");
        conferir(!estado.escolherAvatar("mula_sem_cabeca", sessao.elenco()), "Adversário não pode andar");
        conferir(estado.avatarId().equals("lobisomem") && estado.x() == 456 && estado.y() == 504
                && CatalogoDePersonagens.idDe(sessao.getEquipe().getTitular()).equals("mula_sem_cabeca"),
                "Titular e avatar são independentes");
    }
}
