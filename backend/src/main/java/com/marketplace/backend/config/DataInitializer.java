package com.marketplace.backend.config;

import com.marketplace.backend.entity.Category;
import com.marketplace.backend.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "Eletrônicos",
            "Informática",
            "Moda e Acessórios",
            "Casa e Decoração",
            "Livros",
            "Esportes e Lazer",
            "Brinquedos e Jogos",
            "Outros"
    );

    private final CategoryRepository categoryRepository;
    private final Path uploadDir;
    private final Path seedImagesDir;

    public DataInitializer(
            CategoryRepository categoryRepository,
            @Value("${app.upload.dir}") String uploadDir,
            @Value("${app.seed-images.dir:/app/seed-images}") String seedImagesDir) {
        this.categoryRepository = categoryRepository;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.seedImagesDir = Paths.get(seedImagesDir).toAbsolutePath().normalize();
    }

    @Override
    public void run(String... args) {
        for (String name : DEFAULT_CATEGORIES) {
            if (categoryRepository.findByName(name).isEmpty()) {
                categoryRepository.save(new Category(name));
            }
        }
        copySeedImagesToUploadsVolume();
    }

    private void copySeedImagesToUploadsVolume() {
        Path sourceDir = Files.isDirectory(seedImagesDir)
                ? seedImagesDir
                : Paths.get("seed-images").toAbsolutePath().normalize();

        if (!Files.isDirectory(sourceDir)) {
            return;
        }

        try {
            Files.createDirectories(uploadDir);
            int copied = 0;
            try (Stream<Path> files = Files.list(sourceDir)) {
                for (Path src : files.filter(Files::isRegularFile).toList()) {
                    Path dest = uploadDir.resolve(src.getFileName().toString());
                    if (!Files.exists(dest)) {
                        Files.copy(src, dest);
                        copied++;
                    }
                }
            }
            if (copied > 0) {
                log.info("Imagens iniciais copiadas para o volume de uploads ({}): {} arquivo(s).", uploadDir, copied);
            }
        } catch (IOException e) {
            log.warn("Não foi possível copiar imagens iniciais de {}: {}", sourceDir, e.getMessage());
        }
    }
}
