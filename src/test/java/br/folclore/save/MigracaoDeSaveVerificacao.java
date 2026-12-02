package br.folclore.save;

import br.folclore.modelo.Saci;
import br.folclore.progressao.Equipe;
import br.folclore.progressao.Dificuldade;
import br.folclore.progressao.SessaoDeJogo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MigracaoDeSaveVerificacao {
    private MigracaoDeSaveVerificacao() {}

    public static void main(String[] args) throws IOException {
        verificarExperiencia();
        verificarEquipamentos();
        verificarSaveLegado();
        verificarGravacaoV2();
        System.out.println("Save legado, níveis, atributos e amuletos verificados.");
    }

    private static void verificarGravacaoV2() throws IOException {
        Path pasta = Files.createTempDirectory("folclore-save-v2-");
        Path caminho = pasta.resolve("save.properties");
        try {
            var sessao = new SessaoDeJogo(new Equipe(new Saci()));
            conferir(GerenciadorDeSave.salvar(caminho, sessao.exportarEstado()), "Gravação v2");
            var salvo = GerenciadorDeSave.carregar(caminho).orElseThrow();
            conferir("2".equals(salvo.get("versao_save")), "Versão escrita");
            conferir(sessao.exportarEstado().equals(SessaoDeJogo.restaurar(salvo).exportarEstado()), "Carga do v2");
            byte[] anterior = Files.readAllBytes(caminho);
            sessao.getEquipe().getTitular().ganharExperiencia(40);
            conferir(!GerenciadorDeSave.salvar(caminho, sessao.exportarEstado(), (temporario, destino) -> {
                conferir(Files.size(temporario) > 0 && temporario.getParent().equals(pasta), "Temporário pronto");
                throw new IOException("Falha simulada antes de substituir");
            }), "Falha de gravação");
            conferir(java.util.Arrays.equals(anterior, Files.readAllBytes(caminho)), "Save anterior intacto");
            try (var arquivos = Files.list(pasta)) {
                conferir(arquivos.count() == 1, "Limpeza do temporário");
            }
            Files.writeString(caminho, "versao_save=99\n");
            conferir(GerenciadorDeSave.carregar(caminho).isEmpty(), "Versão desconhecida");
        } finally {
            Files.deleteIfExists(caminho);
            Files.deleteIfExists(pasta);
        }
    }

    private static void verificarSaveLegado() throws IOException {
        Path copia = Files.createTempFile("folclore-save-legado-", ".properties");
        try {
            try (var exemplo = MigracaoDeSaveVerificacao.class.getResourceAsStream("/saves/save-v1.properties")) {
                Files.copy(exemplo, copia, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            var legado = GerenciadorDeSave.carregar(copia).orElseThrow();
            conferir("1".equals(legado.get("versao_save")), "Versão da fixture");
            for (int concluidas = 0; concluidas <= 3; concluidas++) {
                legado.put("ginasios_vencidos", Integer.toString(concluidas));
                var sessao = SessaoDeJogo.restaurar(legado);
                var titular = sessao.getEquipe().getTitular();
                conferir(sessao.avatarId().equals("negrinho_do_pastoreio"), "Avatar do v1");
                conferir(titular.getXp() == 20 && titular.getAtaque() == 10 && titular.getDefesa() == 4
                        && titular.getVelocidade() == 9 && titular.getPvMaximo() == 45,
                        "Atributos e XP do v1");
                conferir(titular.progressaoDeNivel().nivel() == 1 && titular.amuletoEquipado().isEmpty(),
                        "Nível e slot iniciais");
                conferir(sessao.moedas() == 0 && sessao.pontosDeStatus() == 0
                        && sessao.inventario().quantidades().isEmpty(), "Economia inicial");
                conferir(sessao.elenco().idsDisponiveis().size() == Math.min(3, 1 + concluidas) + 3 * concluidas,
                        "Elenco inferido pelas conclusões");
                for (int arena = 0; arena < 3; arena++) {
                    conferir(sessao.progressoDeArenas().liberada(arena, Dificuldade.MEDIO) == (arena < concluidas),
                            "Liberação de dificuldade do v1");
                }
            }
        } finally {
            Files.deleteIfExists(copia);
        }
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
