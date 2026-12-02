package br.folclore.exploracao;

import java.awt.image.BufferedImage;
import java.util.function.BiConsumer;

public final class TransicaoDeMapa {
    private final CatalogoDeMapas catalogo;

    public TransicaoDeMapa(CatalogoDeMapas catalogo) {
        this.catalogo = catalogo;
    }

    public void efetivar(EstadoExploracao estado, Portal portal,
                         BiConsumer<DefinicaoMapa, BufferedImage> montarCenario) {
        if (!estado.mapaId().equals(portal.origem())
                || !catalogo.portal(portal.origem(), portal.regiao()).filter(portal::equals).isPresent()
                || !catalogo.obter(portal.origem()).regiaoEm(estado.x(), estado.y())
                        .map(RegiaoDeInteracao::id).filter(portal.regiao()::equals).isPresent()) {
            throw new IllegalArgumentException("Portal fora de alcance.");
        }
        DefinicaoMapa destino = catalogo.obter(portal.destino());
        if (!catalogo.colisao(destino.id()).permite(MovimentoDoAvatar.areaDosPes(portal.chegadaX(), portal.chegadaY()))
                || destino.regiaoEm(portal.chegadaX(), portal.chegadaY()).isPresent()) {
            throw new IllegalArgumentException("Chegada indisponível.");
        }
        montarCenario.accept(destino, catalogo.carregarImagem(destino.id()));
        estado.mudarMapa(destino, portal.chegadaX(), portal.chegadaY(), portal.direcao());
    }
}
