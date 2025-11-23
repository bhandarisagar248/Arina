package com.arinax.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.arinax.services.MinioService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.InputStream;
import java.net.URLConnection;


@RestController
@RequestMapping("/api/v1/file")
public class FileController {

    private final MinioService minioService;

    public FileController(MinioService minioService) {
        this.minioService = minioService;
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        return minioService.uploadFile(file);
    }
    
    @GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String fileName) {
        try {
            return minioService.downloadFile(fileName); // direct call
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


//    @GetMapping("/download/{fileName}")
//    public ResponseEntity<byte[]> downloadFile(@PathVariable String fileName) {
//        try {
//            // Minio बाट file load गर्ने
//            InputStream stream = minioService.getFile(fileName);
//
//            byte[] content = stream.readAllBytes();
//            stream.close();
//
//            // file ko content-type detect garne (example: image/jpeg)
//            String contentType = URLConnection.guessContentTypeFromName(fileName);
//
//            return ResponseEntity.ok()
//                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
//                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
//                    .body(content);
//
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//    }

}
