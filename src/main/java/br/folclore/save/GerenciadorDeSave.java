package br.folclore.save;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

public final class GerenciadorDeSave {
    public static final String PASTA = "saves";
    public static final String ARQUIVO = "saves/save1.properties";
    public static final int VERSAO = 2;

    private GerenciadorDeSave() {
    }

    public static boolean salvar(Map<String, String> dados) {
        return salvar(Path.of(ARQUIVO), dados);
    }

    public static boolean salvar(Path caminho, Map<String, String> dados) {
        return salvar(caminho, dados, GerenciadorDeSave::substituir);
    }

    static boolean salvar(Path caminho, Map<String, String> dados, Substituicao substituicao) {
        Objects.requireNonNull(dados, "O estado a salvar não pode ser nulo.");
        Path destino = caminho.toAbsolutePath();
        Path temporario = null;
        try {
            Path pasta = Files.createDirectories(destino.getParent());
            Properties propriedades = new Properties();
            dados.forEach(propriedades::setProperty);
            propriedades.setProperty("versao_save", Integer.toString(VERSAO));
            temporario = Files.createTempFile(pasta, "folclore-save-", ".tmp");
            try (Writer escritor = new OutputStreamWriter(
                    Files.newOutputStream(temporario), StandardCharsets.UTF_8)) {
                propriedades.store(escritor, "RPG do Folclore Brasileiro");
            }
            substituicao.aplicar(temporario, destino);
            return true;
        } catch (IOException e) {
            System.err.println("Falha ao gravar o arquivo de save.");
            return false;
        } finally {
            if (temporario != null) {
                try {
                    Files.deleteIfExists(temporario);
                } catch (IOException e) {
                    System.err.println("Falha ao remover o arquivo temporário do save.");
                }
            }
        }
    }

    private static void substituir(Path temporario, Path destino) throws IOException {
        try {
            Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @FunctionalInterface
    interface Substituicao {
        void aplicar(Path temporario, Path destino) throws IOException;
    }

    public static Optional<Map<String, String>> carregar() {
        return carregar(Path.of(ARQUIVO));
    }

    public static Optional<Map<String, String>> carregar(Path caminho) {
        Objects.requireNonNull(caminho, "O caminho do save é obrigatório.");
        try {
            if (!Files.exists(caminho)) {
                return Optional.empty();
            }

            Properties propriedades = new Properties();
            try (Reader leitor = new InputStreamReader(Files.newInputStream(caminho), StandardCharsets.UTF_8)) {
                propriedades.load(leitor);
            }
            String versao = propriedades.getProperty("versao_save");
            if (!"1".equals(versao) && !Integer.toString(VERSAO).equals(versao)) {
                return Optional.empty();
            }

            Map<String, String> dados = new LinkedHashMap<>();
            Set<String> nomes = propriedades.stringPropertyNames();
            for (String nome : nomes) {
                dados.put(nome, propriedades.getProperty(nome));
            }
            return Optional.of(dados);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Falha ao ler o arquivo de save.");
            return Optional.empty();
        }
    }

    public static boolean existeSave() {
        return Files.exists(Path.of(ARQUIVO));
    }
}
