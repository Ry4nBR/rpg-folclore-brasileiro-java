package br.folclore.modelo;

public final class EvolucaoDeNivelVerificacao {
    public static void main(String[] args) {
        var saci = new Saci();
        int pv = saci.getPvMaximo();
        int ataque = saci.getAtaque();
        conferir(saci.progressaoDeNivel().nivel() == 1, "Nível inicial");
        saci.receberDano(4);
        saci.ganharExperiencia(10);
        conferir(saci.progressaoDeNivel().nivel() == 2 && saci.getPvMaximo() == pv + 5
                && saci.getPvAtual() == pv + 1, "Aumento preserva a diferença de PV");
        saci.ganharExperiencia(50);
        conferir(saci.progressaoDeNivel().nivel() == 4 && saci.getAtaque() == ataque + 3, "Vários níveis em um ganho");
        conferir(saci.gastarExperiencia(30) && saci.getXp() == 30
                && saci.progressaoDeNivel().xpAcumulado() == 60, "Gasto não altera nível");
        saci.receberDano(saci.getPvAtual());
        saci.ganharExperiencia(990);
        conferir(saci.progressaoDeNivel().nivelMaximo() && saci.getPvMaximo() == pv + 70
                && saci.getPvAtual() == 0, "Nível 15 preserva nocaute");
        saci.ganharExperiencia(50);
        var salvo = saci.exportarEstado();
        var restaurado = new Saci();
        restaurado.restaurarEstado(salvo);
        conferir(restaurado.exportarEstado().equals(salvo) && restaurado.getPvMaximo() == pv + 70
                && restaurado.progressaoDeNivel().xpAcumulado() == 1100, "Cap e restauração");
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
