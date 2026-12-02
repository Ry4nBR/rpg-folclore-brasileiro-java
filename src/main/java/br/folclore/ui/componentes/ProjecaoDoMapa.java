package br.folclore.ui.componentes;

import br.folclore.exploracao.DefinicaoMapa;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

public final class ProjecaoDoMapa {
    private final DefinicaoMapa mapa;
    private final double escala;
    private final double esquerda;
    private final double topo;

    public ProjecaoDoMapa(DefinicaoMapa mapa, int larguraTela, int alturaTela) {
        if (larguraTela <= 0 || alturaTela <= 0) {
            throw new IllegalArgumentException("As dimensões da tela precisam ser positivas.");
        }
        this.mapa = mapa;
        escala = Math.min((double) larguraTela / mapa.largura(), (double) alturaTela / mapa.altura());
        esquerda = (larguraTela - mapa.largura() * escala) / 2;
        topo = (alturaTela - mapa.altura() * escala) / 2;
    }

    public Rectangle2D area() {
        return new Rectangle2D.Double(esquerda, topo, mapa.largura() * escala, mapa.altura() * escala);
    }

    public Point2D paraTela(double x, double y) {
        return new Point2D.Double(esquerda + x * escala, topo + y * escala);
    }

    public Point2D paraMapa(double x, double y) {
        return new Point2D.Double((x - esquerda) / escala, (y - topo) / escala);
    }

    public Shape paraTela(Shape forma) {
        AffineTransform ajuste = AffineTransform.getTranslateInstance(esquerda, topo);
        ajuste.scale(escala, escala);
        return ajuste.createTransformedShape(forma);
    }

    public void desenhar(Graphics2D g, BufferedImage imagem) {
        desenhar(g, imagem, 0, 0, mapa.largura(), mapa.altura());
    }

    public void desenhar(Graphics2D g, BufferedImage imagem, double x, double y) {
        desenhar(g, imagem, x, y, imagem.getWidth(), imagem.getHeight());
    }

    public void desenhar(Graphics2D g, BufferedImage imagem, double x, double y, double escalaDaPose) {
        desenhar(g, imagem, x, y, imagem.getWidth() * escalaDaPose, imagem.getHeight() * escalaDaPose);
    }

    private void desenhar(Graphics2D g, BufferedImage imagem, double x, double y, double largura, double altura) {
        Graphics2D quadro = (Graphics2D) g.create();
        try {
            quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            Point2D ponto = paraTela(x, y);
            AffineTransform ajuste = AffineTransform.getTranslateInstance(ponto.getX(), ponto.getY());
            ajuste.scale(largura * escala / imagem.getWidth(), altura * escala / imagem.getHeight());
            quadro.drawImage(imagem, ajuste, null);
        } finally {
            quadro.dispose();
        }
    }
}
