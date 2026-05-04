package com.resumeforge.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class StorageConfig {

  private final AppProperties appProperties;

  @Bean
  @Qualifier("uploadDirectory")
  public Path uploadDirectory() throws IOException {
    Path p = Path.of(appProperties.getStorage().getUploadDir());
    Files.createDirectories(p);
    log.info("Upload directory: {}", p.toAbsolutePath());
    return p;
  }

  @Bean
  @Qualifier("outputDirectory")
  public Path outputDirectory() throws IOException {
    Path p = Path.of(appProperties.getStorage().getOutputDir());
    Files.createDirectories(p);
    log.info("Output directory: {}", p.toAbsolutePath());
    return p;
  }
}
