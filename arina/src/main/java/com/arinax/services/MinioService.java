package com.arinax.services;

import java.io.InputStream;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface MinioService {

	String uploadFile(MultipartFile file) throws Exception;

	InputStream getFile(String filename) throws Exception;

	ResponseEntity<byte[]> downloadFile(String filename) throws Exception;
}
