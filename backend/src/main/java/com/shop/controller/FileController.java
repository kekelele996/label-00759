package com.shop.controller;

import com.shop.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final String UPLOAD_DIR = "/app/uploads/";

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".") 
            ? originalName.substring(originalName.lastIndexOf(".")) 
            : ".jpg";
        String fileName = UUID.randomUUID().toString() + ext;
        
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        try {
            file.transferTo(new File(UPLOAD_DIR + fileName));
            return Result.success("/api/file/" + fileName);
        } catch (IOException e) {
            return Result.error("上传失败");
        }
    }

    @GetMapping("/{fileName}")
    public void getFile(@PathVariable String fileName, 
                        javax.servlet.http.HttpServletResponse response) throws IOException {
        File file = new File(UPLOAD_DIR + fileName);
        if (file.exists()) {
            response.setContentType("image/jpeg");
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
        }
    }
}
