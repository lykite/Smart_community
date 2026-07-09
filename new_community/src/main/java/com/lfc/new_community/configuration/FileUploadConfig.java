package com.lfc.new_community.configuration;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@Getter
public class FileUploadConfig {

    @Value("${upload.face-dir:D:/new_community/upload/face}")
    private String faceDir;

    @Value("${upload.file-dir:D:/new_community/upload/file}")
    private String fileDir;

    @Value("${upload.repair-dir:D:/new_community/upload/repair}")
    private String repairDir;

    @Value("${upload.excel-dir:D:/new_community/upload/excel}")
    private String excelDir;

    @Value("${upload.temp-dir:D:/new_community/upload/temp}")
    private String tempDir;

    @Value("${upload.url-prefix:}")
    private String urlPrefix;

    @PostConstruct
    public void init() throws IOException {
        createDirectoryIfNotExists(faceDir);
        createDirectoryIfNotExists(fileDir);
        createDirectoryIfNotExists(repairDir);
        createDirectoryIfNotExists(excelDir);
        createDirectoryIfNotExists(tempDir);
    }

    private void createDirectoryIfNotExists(String dir) throws IOException {
        Path path = Paths.get(dir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    @Bean("uploadFaceDir")
    public String uploadFaceDir() {
        return faceDir;
    }

    @Bean("uploadFileDir")
    public String uploadFileDir() {
        return fileDir;
    }

    @Bean("uploadRepairDir")
    public String uploadRepairDir() {
        return repairDir;
    }

    @Bean("uploadExcelDir")
    public String uploadExcelDir() {
        return excelDir;
    }

    @Bean("uploadTempDir")
    public String uploadTempDir() {
        return tempDir;
    }
}
