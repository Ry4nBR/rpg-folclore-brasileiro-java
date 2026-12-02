package br.folclore.progressao;

import br.folclore.modelo.CatalogoDePersonagens;
import br.folclore.modelo.Personagem;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ElencoDoJogador {
    private final Map<String, Personagem> aliados = new LinkedHashMap<>();

    Personagem registrar(Personagem personagem) {
        String id = CatalogoDePersonagens.idDe(personagem);
        return aliados.computeIfAbsent(id, chave -> personagem);
    }

    Personagem desbloquear(String id) {
        return aliados.computeIfAbsent(id, CatalogoDePersonagens::criar);
    }

    public Optional<Personagem> aliado(String id) {
        return Optional.ofNullable(aliados.get(id));
    }

    public List<String> idsDisponiveis() {
        return List.copyOf(aliados.keySet());
    }
}
