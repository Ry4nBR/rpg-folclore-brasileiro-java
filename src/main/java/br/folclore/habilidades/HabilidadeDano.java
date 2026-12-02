package br.folclore.habilidades;

import br.folclore.modelo.Personagem;
import java.util.function.IntUnaryOperator;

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
        return preverDano(usuario, alvo, bonusAtaque, 0);
    }

    public int preverDano(Personagem usuario, Personagem alvo, int bonusAtaque, int reducaoDano) {
        return Math.min(alvo.getPvAtual(), usuario.calcularDano(alvo, poderBase, bonusAtaque, reducaoDano));
    }

    @Override
    public ResultadoAcao executar(Personagem usuario, Personagem alvo) {
        return executar(usuario, alvo, 0);
    }

    public ResultadoAcao executar(Personagem usuario, Personagem alvo, int bonusAtaque) {
        return executar(usuario, alvo, bonusAtaque, 0);
    }

    public ResultadoAcao executar(Personagem usuario, Personagem alvo, int bonusAtaque, int reducaoDano) {
        return executar(usuario, alvo, bonusAtaque, reducaoDano, alvo::receberDano);
    }

    public ResultadoAcao executar(Personagem usuario, Personagem alvo, int bonusAtaque, int reducaoDano,
                                  IntUnaryOperator aplicarDano) {
        if (!temUsosRestantes()) {
            return new ResultadoAcao(
                    ResultadoAcao.Efeito.FALHA,
                    0,
                    "Sem usos restantes de " + getNome() + "!");
        }

        consumirUso();
        int dano = preverDano(usuario, alvo, bonusAtaque, reducaoDano);
        int danoAplicado = aplicarDano.applyAsInt(dano);

        return new ResultadoAcao(
                ResultadoAcao.Efeito.DANO,
                danoAplicado,
                usuario.getNome() + " usou " + getNome() + "! " + alvo.getNome()
                        + " sofreu " + danoAplicado + " de dano.");
    }
}
