package br.folclore.progressao;

import br.folclore.modelo.Saci;

public final class DificuldadesVerificacao {
    public static void main(String[] args) {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        conferir(!sessao.selecionarDificuldade(0, Dificuldade.MEDIO), "Médio começa bloqueado");
        var bases = CatalogoDeGinasios.criarArena(0, Dificuldade.FACIL).getEncontros();
        for (Dificuldade modo : Dificuldade.values()) {
            conferir(sessao.selecionarDificuldade(0, modo), "Desbloqueio sequencial de " + modo);
            sessao.visitarArena(0);
            for (int i = 0; i < 3; i++) {
                var oponente = sessao.getProximoEncontro();
                var base = bases.get(i);
                double fator = 1 + modo.parametros().bonusInimigoPercentual() / 100.0;
                conferir(oponente.getAtaque() == Math.round(base.getAtaque() * fator)
                        && oponente.getDefesa() == Math.round(base.getDefesa() * fator)
                        && oponente.getPvMaximo() == Math.round(base.getPvMaximo() * fator), "Escalonamento");
                int xp = sessao.getEquipe().getTitular().getXp();
                conferir(sessao.registrarVitoriaNoEncontro() == (i == 2), "Chefe conclui o modo");
                conferir(sessao.getEquipe().getTitular().getXp()
                        == xp + base.getXpRecompensa() * (modo.ordinal() + 1), "Multiplicador de XP");
            }
            conferir(sessao.pontosDeStatus() == modo.ordinal() && sessao.getGinasiosVencidos() == 1,
                    "Ponto único nos modos superiores");
            sessao.visitarArena(0);
            conferir(sessao.getProximoEncontro() == null && !sessao.selecionarDificuldade(1, Dificuldade.MEDIO),
                    "Revisita não reabre conclusão nem muda outra arena");
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
