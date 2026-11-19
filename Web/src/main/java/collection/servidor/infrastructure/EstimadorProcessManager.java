package collection.servidor.infrastructure;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "estimador.servico.embutido.enabled",
        havingValue = "true", matchIfMissing = true)
public class EstimadorProcessManager implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(EstimadorProcessManager.class);
    private static final Duration STARTUP_TIMEOUT = Duration.ofSeconds(90);
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final Path executable;
    private final String host;
    private final int port;
    private final Path auditLog;
    private final Duration startupTimeout;
    private final ProcessStarter processStarter;
    private final ReadinessProbe readinessProbe;
    private Process process;

    @Autowired
    public EstimadorProcessManager(
            @Value("${estimador.servico.executavel:servico-estimador/estimador-preco.exe}")
            String executable,
            @Value("${estimador.servico.host:127.0.0.1}") String host,
            @Value("${estimador.servico.porta:5001}") int port,
            @Value("${estimador.servico.log:servico-estimador/logs/auditoria.jsonl}")
            String auditLog) {
        this(Path.of(executable), host, port, Path.of(auditLog), STARTUP_TIMEOUT,
                EstimadorProcessManager::startProcess, EstimadorProcessManager::probeService);
    }

    EstimadorProcessManager(
            Path executable,
            String host,
            int port,
            Path auditLog,
            Duration startupTimeout,
            ProcessStarter processStarter,
            ReadinessProbe readinessProbe) {
        this.executable = executable.toAbsolutePath().normalize();
        this.host = host;
        this.port = port;
        this.auditLog = auditLog.toAbsolutePath().normalize();
        this.startupTimeout = startupTimeout;
        this.processStarter = processStarter;
        this.readinessProbe = readinessProbe;
    }

    @Override
    public void run(ApplicationArguments args) {
        startService();
    }

    synchronized void startService() {
        if (process != null && process.isAlive()) {
            return;
        }
        if (!Files.isRegularFile(executable)) {
            throw new IllegalStateException(
                    "Executável do estimador não encontrado: " + executable);
        }

        try {
            Files.createDirectories(auditLog.getParent());
            process = processStarter.start(executable, host, port, auditLog);
            streamProcessOutput(process);
            aguardarDisponibilidade();
            LOGGER.info("Serviço estimador iniciado em http://{}:{}.", host, port);
        } catch (IOException e) {
            stopService();
            throw new IllegalStateException("Não foi possível iniciar o serviço estimador.", e);
        } catch (RuntimeException e) {
            stopService();
            throw e;
        }
    }

    private void aguardarDisponibilidade() {
        long deadline = System.nanoTime() + startupTimeout.toNanos();
        while (true) {
            if (!process.isAlive()) {
                int exitCode = process.exitValue();
                process = null;
                throw new IllegalStateException(
                        "O serviço estimador encerrou durante a inicialização (código "
                                + exitCode + ").");
            }
            try {
                if (readinessProbe.isReady(host, port)) {
                    return;
                }
                if (System.nanoTime() >= deadline) {
                    stopService();
                    throw new IllegalStateException(
                            "Tempo esgotado aguardando o serviço estimador em "
                                    + host + ":" + port + ".");
                }
                Thread.sleep(200);
            } catch (InterruptedException e) {
                stopService();
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        "Inicialização do serviço estimador interrompida.", e);
            }
        }
    }

    private static Process startProcess(
            Path executable, String host, int port, Path auditLog) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(executable.toString())
                .directory(executable.getParent().toFile())
                .redirectErrorStream(true);
        builder.environment().put("HOST", host);
        builder.environment().put("PORT", Integer.toString(port));
        builder.environment().put("AUDIT_LOG_PATH", auditLog.toString());
        return builder.start();
    }

    static boolean probeService(String host, int port) throws InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://" + host + ":" + port + "/analisar_temporario"))
                .timeout(Duration.ofSeconds(1))
                .GET()
                .build();
        try {
            HttpResponse<Void> response = HTTP_CLIENT.send(
                    request, HttpResponse.BodyHandlers.discarding());
            return response.statusCode() == 405;
        } catch (IOException e) {
            return false;
        }
    }

    private static void streamProcessOutput(Process process) {
        Thread outputReader = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    LOGGER.info("[estimador] {}", line);
                }
            } catch (IOException e) {
                LOGGER.warn("Falha ao ler a saída do serviço estimador.", e);
            }
        }, "estimador-output");
        outputReader.setDaemon(true);
        outputReader.start();
    }

    @PreDestroy
    public synchronized void stopService() {
        Process running = process;
        process = null;
        if (running == null || !running.isAlive()) {
            return;
        }

        running.destroy();
        try {
            if (!running.waitFor(5, TimeUnit.SECONDS)) {
                running.destroyForcibly();
            }
        } catch (InterruptedException e) {
            running.destroyForcibly();
            Thread.currentThread().interrupt();
            LOGGER.warn("Interrupção ao encerrar o serviço estimador; encerramento forçado.");
        }
    }

    @FunctionalInterface
    interface ProcessStarter {
        Process start(Path executable, String host, int port, Path auditLog) throws IOException;
    }

    @FunctionalInterface
    interface ReadinessProbe {
        boolean isReady(String host, int port) throws InterruptedException;
    }
}
