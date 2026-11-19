package collection.servidor.infrastructure;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationArguments;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EstimadorProcessManagerTest {

    @TempDir
    Path tempDirectory;

    @Test
    void startsEstimatorAndStopsItWhenApplicationCloses() throws Exception {
        Path executable = createExecutable();
        Process process = runningProcess();
        EstimadorProcessManager.ProcessStarter starter =
                (path, host, port, log) -> process;
        var manager = new EstimadorProcessManager(
                executable, "127.0.0.1", 5001, tempDirectory.resolve("logs/auditoria.jsonl"),
                Duration.ofSeconds(1), starter, (host, port) -> true);

        manager.run(mock(ApplicationArguments.class));
        manager.startService();
        assertTrue(Files.isDirectory(tempDirectory.resolve("logs")));
        verify(process, timeout(1_000)).getInputStream();

        manager.stopService();
        manager.stopService();

        verify(process).destroy();
        verify(process).waitFor(5, TimeUnit.SECONDS);
    }

    @Test
    void reportsWhenExecutableIsMissing() throws Exception {
        Path missing = tempDirectory.resolve("missing.exe");
        var manager = manager(missing, runningProcess(), Duration.ofSeconds(1),
                (host, port) -> true);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                manager::startService);

        assertTrue(error.getMessage().contains(missing.toString()));
    }

    @Test
    void reportsWhenEstimatorExitsDuringStartup() throws Exception {
        Path executable = createExecutable();
        Process process = mock(Process.class);
        when(process.isAlive()).thenReturn(false);
        when(process.exitValue()).thenReturn(7);
        var manager = new EstimadorProcessManager(
                executable, "127.0.0.1", 5001, tempDirectory.resolve("audit.jsonl"),
                Duration.ofSeconds(1), (path, host, port, log) -> process,
                (host, port) -> false);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                manager::startService);

        assertTrue(error.getMessage().contains("código 7"));
    }

    @Test
    void stopsEstimatorWhenStartupTimesOut() throws Exception {
        Path executable = createExecutable();
        Process process = runningProcess();
        var manager = new EstimadorProcessManager(
                executable, "127.0.0.1", 5001, tempDirectory.resolve("audit.jsonl"),
                Duration.ZERO, (path, host, port, log) -> process,
                (host, port) -> false);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                manager::startService);

        assertTrue(error.getMessage().contains("Tempo esgotado"));
        verify(process).destroy();
    }

    @Test
    void forciblyStopsEstimatorWhenGracefulShutdownTimesOut() throws Exception {
        Path executable = createExecutable();
        Process process = runningProcess();
        when(process.waitFor(5, TimeUnit.SECONDS)).thenReturn(false);
        var manager = manager(executable, process, Duration.ofSeconds(1),
                (host, port) -> true);
        manager.startService();

        manager.stopService();

        verify(process).destroyForcibly();
    }

    @Test
    void restoresInterruptAndStopsEstimatorWhenStartupIsInterrupted() throws Exception {
        Path executable = createExecutable();
        Process process = runningProcess();
        var manager = manager(executable, process, Duration.ofSeconds(10),
                (host, port) -> false);
        try {
            Thread.currentThread().interrupt();

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    manager::startService);

            assertTrue(error.getMessage().contains("interrompida"));
            assertTrue(Thread.currentThread().isInterrupted());
            verify(process).destroy();
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void wrapsProcessLaunchFailure() throws Exception {
        Path executable = createExecutable();
        var manager = new EstimadorProcessManager(
                executable, "127.0.0.1", 5001, tempDirectory.resolve("audit.jsonl"),
                Duration.ofSeconds(1),
                (path, host, port, log) -> { throw new java.io.IOException("launch failed"); },
                (host, port) -> false);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                manager::startService);

        assertTrue(error.getMessage().contains("Não foi possível iniciar"));
        assertTrue(error.getCause() instanceof java.io.IOException);
    }

    @Test
    void readinessProbeRecognizesEstimatorEndpoint() throws Exception {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/analisar_temporario", exchange -> {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
        });
        server.start();
        try {
            assertTrue(EstimadorProcessManager.probeService(
                    "127.0.0.1", server.getAddress().getPort()));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void readinessProbeReturnsFalseWhenEstimatorIsUnavailable() throws Exception {
        try (var socket = new java.net.ServerSocket(0)) {
            int port = socket.getLocalPort();
            socket.close();

            assertFalse(EstimadorProcessManager.probeService("127.0.0.1", port));
        }
    }

    private Path createExecutable() throws Exception {
        return Files.createFile(tempDirectory.resolve("estimador-preco.exe"));
    }

    private static Process runningProcess() throws InterruptedException {
        Process process = mock(Process.class);
        when(process.isAlive()).thenReturn(true);
        when(process.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        when(process.waitFor(5, TimeUnit.SECONDS)).thenReturn(true);
        return process;
    }

    private EstimadorProcessManager manager(
            Path executable,
            Process process,
            Duration timeout,
            EstimadorProcessManager.ReadinessProbe readinessProbe) {
        return new EstimadorProcessManager(
                executable, "127.0.0.1", 5001, tempDirectory.resolve("audit.jsonl"),
                timeout, (path, host, port, log) -> process, readinessProbe);
    }
}
