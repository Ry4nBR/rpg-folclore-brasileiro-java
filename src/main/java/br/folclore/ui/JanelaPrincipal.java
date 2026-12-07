package br.folclore.ui;

import br.folclore.ui.telas.TelaInicial;
import javax.swing.JFrame;

public class JanelaPrincipal extends JFrame {

    public JanelaPrincipal() {
        super(ConfiguracoesUi.TITULO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GerenciadorDeTelas gerenciadorDeTelas = new GerenciadorDeTelas();
        gerenciadorDeTelas.trocarPara(new TelaInicial(gerenciadorDeTelas));
        var painel = new PainelDoJogo(gerenciadorDeTelas);
        painel.addPropertyChangeListener("preferredSize", evento -> {
            int centro = getX() + getWidth() / 2;
            pack();
            setLocation(centro - getWidth() / 2, getY());
        });
        add(painel);
        pack();
        setLocationRelativeTo(null);
    }
}
