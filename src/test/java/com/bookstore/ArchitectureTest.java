package com.bookstore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Guards the dependency rule: the domain depends on nothing outside the domain, and the application
 * layer does not depend on infrastructure. Only the composition root (Bookstore) and Main may know
 * every layer.
 */
class ArchitectureTest {

  private static final Path SOURCES = Path.of("src/main/java/com/bookstore");

  @Test
  void theDomainDependsOnNoApplicationOrInfrastructureCode() throws IOException {
    assertEquals(
        List.of(), importsFrom("/domain/", ".application.", ".infrastructure.", ".external."));
  }

  @Test
  void theApplicationLayerDependsOnNoInfrastructureCode() throws IOException {
    assertEquals(List.of(), importsFrom("/application/", ".infrastructure.", ".external."));
  }

  @Test
  void onlyInfrastructureWritesToTheConsole() throws IOException {
    List<String> violations = new ArrayList<>();
    for (String layer : List.of("/domain/", "/application/")) {
      for (Path file : javaFilesIn(layer)) {
        if (Files.readString(file).contains("System.out")) {
          violations.add(file.getFileName().toString());
        }
      }
    }
    assertEquals(List.of(), violations);
  }

  @Test
  void theRuleIsCheckedAgainstRealSourceFiles() throws IOException {
    assertTrue(javaFilesIn("/domain/").size() > 20, "the domain sources were not found");
  }

  private static List<String> importsFrom(String layer, String... forbidden) throws IOException {
    List<String> violations = new ArrayList<>();
    for (Path file : javaFilesIn(layer)) {
      for (String line : Files.readAllLines(file)) {
        for (String pattern : forbidden) {
          if (line.startsWith("import ") && line.contains(pattern)) {
            violations.add(file.getFileName() + ": " + line);
          }
        }
      }
    }
    return violations;
  }

  private static List<Path> javaFilesIn(String layer) throws IOException {
    try (Stream<Path> files = Files.walk(SOURCES)) {
      return files
          .filter(Files::isRegularFile)
          .filter(path -> path.toString().replace('\\', '/').contains(layer))
          .toList();
    }
  }
}
