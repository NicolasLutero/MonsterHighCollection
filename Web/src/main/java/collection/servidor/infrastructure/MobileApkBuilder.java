package collection.servidor.infrastructure;

import java.io.IOException;

public final class MobileApkBuilder {

    private MobileApkBuilder() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        Process process = new ProcessBuilder("py", "-3", "Mobile/gerar_apk.py")
                .inheritIO()
                .start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("A geração do APK falhou com código " + exitCode + ".");
        }
    }
}
