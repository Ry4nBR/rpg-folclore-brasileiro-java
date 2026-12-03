package br.folclore.exploracao;

import br.folclore.progressao.SessaoDeJogo;
import br.folclore.save.GerenciadorDeSave;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;

public final class CheckpointDaClareira {
    private final SessaoDeJogo sessao;
    private final Function<Map<String, String>, Boolean> gravar;

    public CheckpointDaClareira(SessaoDeJogo sessao) {
        this(sessao, GerenciadorDeSave::salvar);
    }

    public CheckpointDaClareira(SessaoDeJogo sessao, Path arquivo) {
        this(sessao, dados -> GerenciadorDeSave.salvar(arquivo, dados));
    }

    public CheckpointDaClareira(SessaoDeJogo sessao, Function<Map<String, String>, Boolean> gravar) {
        this.sessao = sessao;
        this.gravar = gravar;
    }

    public boolean salvar() {
        return gravar.apply(sessao.exportarEstado());
    }
}
