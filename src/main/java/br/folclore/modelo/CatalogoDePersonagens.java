package br.folclore.modelo;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class CatalogoDePersonagens {
    private static final Map<String, Modelo> PERSONAGENS = Map.ofEntries(
            Map.entry("saci", new Modelo(Saci.class, Saci::new)),
            Map.entry("lobisomem", new Modelo(Lobisomem.class, Lobisomem::new)),
            Map.entry("negrinho_do_pastoreio", new Modelo(NegrinhoDoPastoreio.class, NegrinhoDoPastoreio::new)),
            Map.entry("mae_de_ouro", new Modelo(MaeDeOuro.class, MaeDeOuro::new)),
            Map.entry("batatao", new Modelo(Batatao.class, Batatao::new)),
            Map.entry("mula_sem_cabeca", new Modelo(MulaSemCabeca.class, MulaSemCabeca::new)),
            Map.entry("curupira", new Modelo(Curupira.class, Curupira::new)),
            Map.entry("caipora", new Modelo(Caipora.class, Caipora::new)),
            Map.entry("capelobo", new Modelo(Capelobo.class, Capelobo::new)),
            Map.entry("iara", new Modelo(Iara.class, Iara::new)),
            Map.entry("boto_cor_de_rosa", new Modelo(BotoCorDeRosa.class, BotoCorDeRosa::new)),
            Map.entry("honorato", new Modelo(Honorato.class, Honorato::new)));

    private CatalogoDePersonagens() {}

    public static Set<String> ids() {
        return PERSONAGENS.keySet();
    }

    public static Personagem criar(String id) {
        Modelo modelo = id == null ? null : PERSONAGENS.get(id);
        if (modelo == null) {
            throw new IllegalArgumentException("Personagem desconhecido: " + id);
        }
        return modelo.fabrica().get();
    }

    public static String idDe(Personagem personagem) {
        return PERSONAGENS.entrySet().stream().filter(entrada -> entrada.getValue().tipo().isInstance(personagem))
                .map(Map.Entry::getKey).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Personagem sem ID no catálogo."));
    }

    private record Modelo(Class<? extends Personagem> tipo, Supplier<? extends Personagem> fabrica) {}
}
