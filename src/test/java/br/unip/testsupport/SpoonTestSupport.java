package br.unip.testsupport;

import spoon.Launcher;
import spoon.reflect.CtModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SpoonTestSupport {

    private SpoonTestSupport() {
    }

    public static CtModel buildModel(Path sourceRoot) {
        Launcher launcher = new Launcher();
        launcher.addInputResource(sourceRoot.toString());
        launcher.getEnvironment().setNoClasspath(true);
        launcher.getEnvironment().setComplianceLevel(8);
        launcher.getEnvironment().setCommentEnabled(false);
        return launcher.buildModel();
    }

    public static Path writeJavaFile(Path root, String relativePath, String content) throws IOException {
        Path arquivo = root.resolve(relativePath);
        Files.createDirectories(arquivo.getParent());
        Files.writeString(arquivo, content, StandardCharsets.UTF_8);
        return arquivo;
    }
}
