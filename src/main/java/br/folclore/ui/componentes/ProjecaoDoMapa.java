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
    private final int larguraTela;
    private final int alturaTela;
    private final double zoom;
    private double esquerda;
    private double topo;

    public ProjecaoDoMapa(DefinicaoMapa mapa, int larguraTela, int alturaTela) {
        this(mapa, larguraTela, alturaTela, 1);
    }

    public ProjecaoDoMapa(DefinicaoMapa mapa, int larguraTela, int alturaTela, double zoom) {
        if (larguraTela <= 0 || alturaTela <= 0) {
            throw new IllegalArgumentException("As dimensões da tela precisam ser positivas.");
        }
        this.mapa = mapa;
        if (!Double.isFinite(zoom) || zoom < 1) {
            throw new IllegalArgumentException("Zoom do mapa precisa ser finito e pelo menos 1");
        }
        this.larguraTela = larguraTela;
        this.alturaTela = alturaTela;
        this.zoom = zoom;
        escala = Math.min((double) larguraTela / mapa.largura(), (double) alturaTela / mapa.altura()) * zoom;
        esquerda = (larguraTela - mapa.largura() * escala) / 2;
        topo = (alturaTela - mapa.altura() * escala) / 2;
    }

    public Rectangle2D area() {
        return new Rectangle2D.Double(Math.max(0, esquerda), Math.max(0, topo),
                Math.min(larguraTela, mapa.largura() * escala),
                Math.min(alturaTela, mapa.altura() * escala));
    }

    public double zoom() {
        return zoom;
    }

    public void acompanhar(double x, double y) {
        esquerda = deslocamento(x, larguraTela, mapa.largura());
        topo = deslocamento(y, alturaTela, mapa.altura());
    }

    private double deslocamento(double foco, int tela, int mundo) {
        double tamanho = mundo * escala;
        return tamanho <= tela ? (tela - tamanho) / 2
                : Math.max(tela - tamanho, Math.min(0, tela / 2.0 - foco * escala));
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
        desenhar(g, imagem, x, y, escalaDaPose, false);
    }

    public void desenhar(Graphics2D g, BufferedImage imagem, double x, double y, double escalaDaPose,
                         boolean suavizar) {
        desenhar(g, imagem, x, y, imagem.getWidth() * escalaDaPose, imagem.getHeight() * escalaDaPose, suavizar);
    }

    private void desenhar(Graphics2D g, BufferedImage imagem, double x, double y, double largura, double altura) {
        desenhar(g, imagem, x, y, largura, altura, false);
    }

    private void desenhar(Graphics2D g, BufferedImage imagem, double x, double y, double largura, double altura,
                          boolean suavizar) {
        Graphics2D quadro = (Graphics2D) g.create();
        try {
            quadro.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    suavizar ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                            : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            Point2D ponto = paraTela(x, y);
            AffineTransform ajuste = AffineTransform.getTranslateInstance(ponto.getX(), ponto.getY());
            ajuste.scale(largura * escala / imagem.getWidth(), altura * escala / imagem.getHeight());
            quadro.drawImage(imagem, ajuste, null);
        } finally {
            quadro.dispose();
        }
    }
}
