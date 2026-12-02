package collection.servidor.presentation.mobile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ApkDownloadMobileControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void downloadsConfiguredApkAsAnAttachment() throws Exception {
        byte[] apkContent = { 1, 2, 3 };
        Path apk = Files.write(tempDir.resolve("app-debug.apk"), apkContent);
        ApkDownloadMobileController controller = new ApkDownloadMobileController(apk.toString());

        ResponseEntity<Resource> response = controller.download();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(MediaType.parseMediaType("application/vnd.android.package-archive"),
                response.getHeaders().getContentType());
        assertEquals("attachment; filename=\"app-debug.apk\"",
                response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertArrayEquals(apkContent, response.getBody().getInputStream().readAllBytes());
    }

    @Test
    void returnsNotFoundWhenApkDoesNotExist() {
        ApkDownloadMobileController controller = new ApkDownloadMobileController(
                tempDir.resolve("missing.apk").toString());

        assertEquals(404, controller.download().getStatusCode().value());
    }
}
