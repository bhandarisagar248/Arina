package com.arinax.services.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.UUID;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.arinax.services.MinioService;
@Service
public class OAuthImageService {
	@Autowired
    private MinioService minioService;

    public String downloadAndSaveOAuthImage(String imageUrl) throws Exception {
        // Create HTTP client
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            System.out.println("📥 Downloading image from: " + imageUrl);
            
            // Download image from URL
            HttpGet request = new HttpGet(imageUrl);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                if (response.getStatusLine().getStatusCode() != 200) {
                    throw new IOException("Failed to download image. HTTP code: " + response.getStatusLine().getStatusCode());
                }

                HttpEntity entity = response.getEntity();
                if (entity == null) {
                    throw new IOException("No content received from image URL");
                }

                // Get image data
                byte[] imageBytes = EntityUtils.toByteArray(entity);
                String contentType = entity.getContentType() != null ? 
                    entity.getContentType().getValue() : "image/jpeg";
                
                // Generate filename
                String fileExtension = getFileExtensionFromContentType(contentType);
                String randomFileName = UUID.randomUUID().toString() + fileExtension;

                System.out.println("✅ Image downloaded successfully. Size: " + imageBytes.length + " bytes, Type: " + contentType);

                // Upload to MinIO using your existing service
                MultipartFile multipartFile = new ByteArrayMultipartFile(
                    imageBytes, 
                    "file", 
                    randomFileName, 
                    contentType
                );

                String savedFileName = minioService.uploadFile(multipartFile);
                System.out.println("🚀 Image saved to MinIO with filename: " + savedFileName);
                
                return savedFileName;
            }
        } finally {
            httpClient.close();
        }
    }

    private String getFileExtensionFromContentType(String contentType) {
        if (contentType == null) {
            return ".jpg";
        }
        
        switch (contentType.toLowerCase()) {
            case "image/jpeg":
            case "image/jpg":
                return ".jpg";
            case "image/png":
                return ".png";
            case "image/gif":
                return ".gif";
            case "image/webp":
                return ".webp";
            default:
                return ".jpg"; // default extension
        }
    }

 // Helper class to convert byte[] to MultipartFile
    static class ByteArrayMultipartFile implements MultipartFile {
        private final byte[] content;
        private final String name;
        private final String originalFilename;
        private final String contentType;

        public ByteArrayMultipartFile(byte[] content, String name, String originalFilename, String contentType) {
            this.content = content;
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public String getOriginalFilename() {
            return this.originalFilename;
        }

        @Override
        public String getContentType() {
            return this.contentType;
        }

        @Override
        public boolean isEmpty() {
            return this.content == null || this.content.length == 0;
        }

        @Override
        public long getSize() {
            return this.content.length;
        }

        @Override
        public byte[] getBytes() throws IOException {
            return this.content;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(this.content);
        }

        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            Files.write(dest.toPath(), this.content);
        }
    }
}

