package br.edu.colegiado.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Armazena e recupera arquivos (PDF) no diretório configurado (REQFUNC 16).
 */
@Service
public class ArquivoStorageService {

    private final Path rootLocation;

    public ArquivoStorageService(@Value("${app.upload-dir:${user.home}/colegiado-uploads}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar diretório de uploads", e);
        }
    }

    public String store(MultipartFile file, Long processoId) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String ext = ".pdf";
        String filename = "processo-" + processoId + "-" + UUID.randomUUID().toString().substring(0, 8) + ext;
        Path target = rootLocation.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }

    public Path load(String filename) {
        return rootLocation.resolve(filename).normalize();
    }
}
