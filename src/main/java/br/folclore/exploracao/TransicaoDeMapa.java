package br.folclore.exploracao;

import br.folclore.progressao.SessaoDeJogo;
import java.awt.image.BufferedImage;
import java.util.function.BiConsumer;

public final class TransicaoDeMapa {
    private final CatalogoDeMapas catalogo;

    public TransicaoDeMapa(CatalogoDeMapas catalogo) {
        this.catalogo = catalogo;
    }

    public String motivoBloqueio(SessaoDeJogo sessao, Portal portal) {
        int indice = catalogo.obter(portal.destino()).indiceArena();
        return indice < 0 ? null : sessao.motivoPortaTrancada(indice);
    }

    public void efetivar(SessaoDeJogo sessao, EstadoExploracao estado, Portal portal,
                         BiConsumer<DefinicaoMapa, BufferedImage> montarCenario) {
        String bloqueio = motivoBloqueio(sessao, portal);
        if (bloqueio != null) {
            throw new IllegalStateException(bloqueio);
        }
        if (!estado.mapaId().equals(portal.origem())
                || !catalogo.portal(portal.origem(), portal.regiao()).filter(portal::equals).isPresent()
                || !InteracaoPorProximidade.encontrar(catalogo.obter(portal.origem()),
                        catalogo.npcs(portal.origem()), estado.x(), estado.y())
                        .map(RegiaoDeInteracao::id).filter(portal.regiao()::equals).isPresent()) {
            throw new IllegalArgumentException("Portal fora de alcance.");
        }
        DefinicaoMapa destino = catalogo.obter(portal.destino());
        boolean destruido = destino.usaImagemDestruida(sessao.progressoDeArenas());
        if (!catalogo.colisao(destino.id(), destruido)
                .permite(MovimentoDoAvatar.areaDosPes(portal.chegadaX(), portal.chegadaY()))
                || destino.regiaoEm(portal.chegadaX(), portal.chegadaY()).isPresent()) {
            throw new IllegalArgumentException("Chegada indisponível.");
        }
        montarCenario.accept(destino, catalogo.carregarImagem(destino.id(), destruido));
        if (destino.indiceArena() >= 0) {
            sessao.visitarArena(destino.indiceArena());
        }
        estado.mudarMapa(destino, portal.chegadaX(), portal.chegadaY(), portal.direcao());
    }

    public void retornarAClareira(EstadoExploracao estado, BiConsumer<DefinicaoMapa, BufferedImage> montarCenario) {
        DefinicaoMapa clareira = catalogo.obter("clareira_inicial");
        DefinicaoMapa.Pose destino = clareira.recuperacao();
        if (destino == null) {
            throw new IllegalStateException("Ponto de recuperação ausente na Clareira.");
        }
        montarCenario.accept(clareira, catalogo.carregarImagem(clareira.id()));
        estado.mudarMapa(clareira, destino.x(), destino.y(), destino.direcao());
    }
}
