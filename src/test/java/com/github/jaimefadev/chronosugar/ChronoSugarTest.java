package com.github.jaimefadev.chronosugar;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ChronoSugarTest {
  private final ChronoSugarParser parser = new ChronoSugarParser();

  @Test
  void testParse() {
    String expression = "now().plusDays(10).minusDays(5)";
    LocalDateTime result = parser.parse(expression);
    assertNotNull(result);
  }
}
