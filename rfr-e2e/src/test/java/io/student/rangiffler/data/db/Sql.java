package io.student.rangiffler.data.db;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class Sql {

  private static final String BASE_PATH = "sql/";

  private Sql() {
  }

  public static String of(String path) {
    final ClassPathResource resource = new ClassPathResource(BASE_PATH + path);
    if (!resource.exists()) {
      throw new IllegalArgumentException("SQL resource not found: " + resource.getPath());
    }
    try {
      return resource.getContentAsString(StandardCharsets.UTF_8).strip();
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read SQL resource: " + resource.getPath(), e);
    }
  }
}
