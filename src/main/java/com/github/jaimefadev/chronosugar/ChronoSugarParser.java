package com.github.jaimefadev.chronosugar;

import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;

import java.time.LocalDateTime;
import java.util.Objects;

public class ChronoSugarParser {
  private final ExpressionParser parser = new SpelExpressionParser();

  public LocalDateTime parse(String expression) {
    SugarDate root = SugarDate.from(LocalDateTime.now().toString());
    return Objects.requireNonNull(parser.parseExpression(expression).getValue(root, SugarDate.class)).getDateTime();
  }
}
