package com.bookstore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Characterisation test: Main must print exactly what expected-output.txt recorded before the
 * refactoring started. Only the line with today's date on the order report may differ.
 *
 * <p>Main runs in its own JVM, so static state left behind by other tests cannot leak into it.
 */
class GoldenMasterTest {

  private static final int HEADER_LINES = 5;
  private static final String DATED_LINE = "ORDER REPORT ";

  @Test
  void mainPrintsTheRecordedOutput() throws Exception {
    List<String> expected = withoutDatedLine(expectedOutput());
    List<String> actual = withoutDatedLine(runMain());

    assertEquals(
        String.join("\n", expected),
        String.join("\n", actual),
        "the output of Main changed: the refactoring changed behaviour");
  }

  private static List<String> expectedOutput() throws IOException {
    List<String> lines = Files.readAllLines(Path.of("expected-output.txt"), StandardCharsets.UTF_8);
    return lines.subList(HEADER_LINES, lines.size());
  }

  private static List<String> runMain() throws IOException, InterruptedException {
    String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    Process process =
        new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), "com.bookstore.Main")
            .redirectErrorStream(true)
            .start();
    String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    process.waitFor();
    return output.lines().collect(Collectors.toList());
  }

  private static List<String> withoutDatedLine(List<String> lines) {
    return lines.stream()
        .map(line -> line.startsWith(DATED_LINE) ? DATED_LINE : line)
        .collect(Collectors.toList());
  }
}
