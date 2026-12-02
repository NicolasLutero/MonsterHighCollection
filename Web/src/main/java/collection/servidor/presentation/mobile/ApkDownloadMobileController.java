package collection.servidor.presentation.mobile;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/mobile/v1/app")
public class ApkDownloadMobileController {

    private final Path apkPath;

    public ApkDownloadMobileController(
            @Value("${mobile.apk.path:../Mobile/android/app/build/outputs/apk/debug/app-debug.apk}")
            String apkPath) {
        this.apkPath = Path.of(apkPath);
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> download() {
        if (!Files.isRegularFile(apkPath) || !Files.isReadable(apkPath)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.android.package-archive"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("app-debug.apk").build().toString())
                .body(new FileSystemResource(apkPath));
    }
}
