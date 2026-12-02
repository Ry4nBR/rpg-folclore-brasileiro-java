package br.folclore.save;

import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;

public final class MigracaoDeSaveVerificacao {
    private MigracaoDeSaveVerificacao() {}

    public static void main(String[] args) {
        verificarExperiencia();
        System.out.println("Níveis, saldo de XP e atributos preservados ao carregar.");
    }

    private static void verificarExperiencia() {
        for (int xp : new int[] {170, 1150}) {
            Saci original = new Saci();
            original.ganharExperiencia(xp);
            original.gastarExperiencia(30);
            SessaoDeJogo sessao = new SessaoDeJogo(new Equipe(original));
            var salvo = sessao.exportarEstado();
            var carregado = SessaoDeJogo.restaurar(salvo);
            var depois = carregado.getEquipe().getTitular();
            conferir(depois.getXp() == xp - 30 && depois.progressaoDeNivel().xpAcumulado() == xp,
                    "Saldo e XP de nível");
            conferir(depois.exportarEstado().equals(original.exportarEstado()), "Atributos preservados");
            conferir(salvo.equals(carregado.exportarEstado()), "Round-trip da sessão");
            salvo.put("aliado.saci.xp_nivel", "-1");
            try {
                SessaoDeJogo.restaurar(salvo);
                throw new AssertionError("XP de nível negativo aceito");
            } catch (IllegalArgumentException esperado) {
                conferir(esperado.getMessage().contains("XP de nível"), "Diagnóstico de XP");
            }
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
