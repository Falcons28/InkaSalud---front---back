package org.inkasalud.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service 
public class ArchivoModel {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/productos/";
    public String saveFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(UPLOAD_DIR);
        Path filePath = uploadPath.resolve(fileName);

        Files.createDirectories(uploadPath);

        Files.copy(file.getInputStream(), filePath);

        return "/images/productos/" + fileName;
    }

    public boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        
        String actualFileName = filePath.substring(filePath.lastIndexOf('/') + 1);
        Path fileToDeletePath = Paths.get(UPLOAD_DIR, actualFileName);

        try {
            return Files.deleteIfExists(fileToDeletePath);
        } catch (IOException e) {
            System.err.println("Error al eliminar el archivo: " + fileToDeletePath + " - " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
