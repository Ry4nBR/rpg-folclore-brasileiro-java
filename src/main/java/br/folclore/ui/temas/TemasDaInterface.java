package br.folclore.ui.temas;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Properties;

public final class TemasDaInterface {
    private static final String CHAVE = "tema_molduras";
    private static final TemasDaInterface GLOBAL = new TemasDaInterface(Path.of("configuracoes", "interface.properties"));

    private final Path arquivo;
    private final List<CatalogoDeMolduras.Tema> temas = CatalogoDeMolduras.temas();
    private CatalogoDeMolduras.Tema atual;

    public TemasDaInterface(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath();
        atual = carregar();
    }

    public static TemasDaInterface global() {
        return GLOBAL;
    }

    public static boolean moldura(Graphics2D g, int x, int y, int largura, int altura, int canto) {
        return CatalogoDeMolduras.desenhar(g, GLOBAL.atual(), x, y, largura, altura, canto);
    }

    public static boolean personalizado() {
        return !GLOBAL.atual().equals(CatalogoDeMolduras.ORIGINAL);
    }

    public List<CatalogoDeMolduras.Tema> temas() {
        return temas;
    }

    public CatalogoDeMolduras.Tema atual() {
        return atual;
    }

    public boolean salvar(CatalogoDeMolduras.Tema tema) {
        if (!temas.contains(tema)) {
            return false;
        }
        Path temporario = null;
        try {
            Files.createDirectories(arquivo.getParent());
            temporario = Files.createTempFile(arquivo.getParent(), ".interface-", ".tmp");
            var dados = new Properties();
            dados.setProperty(CHAVE, tema.id());
            try (var saida = Files.newOutputStream(temporario)) {
                dados.store(saida, null);
            }
            try {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
            atual = tema;
            return true;
        } catch (IOException | SecurityException e) {
            return false;
        } finally {
            if (temporario != null) {
                try {
                    Files.deleteIfExists(temporario);
                } catch (IOException | SecurityException e) {
                    // A preferência anterior continua disponível se a gravação falhar.
                }
            }
        }
    }

    private CatalogoDeMolduras.Tema carregar() {
        var dados = new Properties();
        try (var entrada = Files.newInputStream(arquivo)) {
            dados.load(entrada);
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            return CatalogoDeMolduras.ORIGINAL;
        }
        return temas.stream().filter(tema -> tema.id().equals(dados.getProperty(CHAVE))).findFirst()
                .orElse(CatalogoDeMolduras.ORIGINAL);
    }
}
