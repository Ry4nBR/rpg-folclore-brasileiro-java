package br.folclore.save;

import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.SessaoDeJogo;

public final class MigracaoDeSaveVerificacao {
    private MigracaoDeSaveVerificacao() {}

    public static void main(String[] args) {
        verificarExperiencia();
        verificarEquipamentos();
        System.out.println("Níveis, saldo de XP e atributos preservados ao carregar.");
    }

    private static void verificarEquipamentos() {
        var sessao = new SessaoDeJogo(new Equipe(new Saci()));
        sessao.visitarArena(0);
        for (int encontro = 0; encontro < 3; encontro++) {
            sessao.registrarVitoriaNoEncontro();
        }
        sessao.inventario().adicionar("amuleto_tatu", 3);
        conferir(sessao.equiparAmuleto("saci", "amuleto_tatu"), "Equipamento do ativo");
        conferir(sessao.equiparAmuleto("batatao", "amuleto_tatu"), "Equipamento da reserva");
        var salvo = sessao.exportarEstado();
        var carregada = SessaoDeJogo.restaurar(salvo);
        conferir(carregada.inventario().quantidade("amuleto_tatu") == 1, "Estoque de amuletos");
        conferir(carregada.getEquipe().getTitular().amuletoEquipado().orElseThrow().id().equals("amuleto_tatu"),
                "Amuleto do titular");
        conferir(carregada.elenco().aliado("batatao").orElseThrow().amuletoEquipado().isPresent(),
                "Amuleto da reserva");
        conferir(salvo.equals(carregada.exportarEstado()), "Round-trip dos amuletos");
        salvo.put("aliado.saci.amuleto", "tonico_pitanga");
        try {
            SessaoDeJogo.restaurar(salvo);
            throw new AssertionError("Poção aceita no slot de amuleto");
        } catch (IllegalArgumentException esperado) {
            conferir(esperado.getMessage().contains("Amuleto inválido"), "Diagnóstico de amuleto");
        }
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
