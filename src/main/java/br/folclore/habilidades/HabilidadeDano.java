package br.folclore.habilidades;

import br.folclore.modelo.Personagem;

public class HabilidadeDano extends HabilidadeBase {
    private final int poderBase;

    public HabilidadeDano(String nome, int usosMaximos, int poderBase) {
        super(nome, usosMaximos);
        this.poderBase = poderBase;
    }

    @Override
    public int preverDano(Personagem usuario, Personagem alvo) {
        return preverDano(usuario, alvo, 0);
    }

    public int preverDano(Personagem usuario, Personagem alvo, int bonusAtaque) {
        return Math.min(alvo.getPvAtual(), usuario.calcularDano(alvo, poderBase, bonusAtaque));
    }

    @Override
    public ResultadoAcao executar(Personagem usuario, Personagem alvo) {
        return executar(usuario, alvo, 0);
    }

    public ResultadoAcao executar(Personagem usuario, Personagem alvo, int bonusAtaque) {
        if (!temUsosRestantes()) {
            return new ResultadoAcao(
                    ResultadoAcao.Efeito.FALHA,
                    0,
                    "Sem usos restantes de " + getNome() + "!");
        }

        consumirUso();
        int dano = preverDano(usuario, alvo, bonusAtaque);
        int danoAplicado = alvo.receberDano(dano);

        return new ResultadoAcao(
                ResultadoAcao.Efeito.DANO,
                danoAplicado,
                usuario.getNome() + " usou " + getNome() + "! " + alvo.getNome()
                        + " sofreu " + danoAplicado + " de dano.");
    }
}
