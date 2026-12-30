package cloud.chenh.bacman.common.api;

import cloud.chenh.bacman.data.view.OperationResult;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("api/file")
public class FileApi {

    @Value("${file.upload.dir}")
    private String fileUploadDir;

    @PostMapping
    public OperationResult<?> uploadFile(@RequestParam MultipartFile file) {
        try {
            String relativePath = new SimpleDateFormat("/yyyy/MM/dd/").format(new Date()) +
                    UUID.randomUUID().toString() +
                    "." +
                    FilenameUtils.getExtension(file.getOriginalFilename());
            String dst = fileUploadDir + relativePath;
            FileUtils.copyInputStreamToFile(file.getInputStream(), new File(dst));
            return OperationResult.ok(FilenameUtils.normalize(relativePath, true));
        } catch (IOException e) {
            e.printStackTrace();
            return OperationResult.error("文件上传失败，请稍后重试");
        }
    }

    @GetMapping
    public void downloadFile(HttpServletResponse response, @RequestParam String path) {
        try {
            InputStream inputStream = FileUtils.openInputStream(
                    new File(fileUploadDir + File.separator + FilenameUtils.normalize(path, true))
            );
            response.addHeader("Content-Disposition", "attachment;fileName=" + FilenameUtils.getName(path));
            StreamUtils.copy(inputStream, response.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
