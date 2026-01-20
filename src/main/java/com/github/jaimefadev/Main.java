package com.github.jaimefadev;

import com.github.jaimefadev.chronosugar.ChronoSugarParser;

import java.util.Scanner;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class Main {
  public static void main(String[] args) {
    ChronoSugarParser engine = new ChronoSugarParser();
    Scanner scanner = new Scanner(System.in);
    DateTimeFormatter displayFormat = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy HH:mm:ss");

    System.out.println("=== ChronoSugar CLI (Standard Syntax) ===");
    System.out.println("Type 'exit' to quit.");
    System.out.println("------------------------------------------");

    while (true) {
      System.out.print("Formula > ");
      String input = scanner.nextLine();

      if (input.equalsIgnoreCase("exit")) {
        System.out.println("Goodbye!");
        break;
      }

      try {
        LocalDateTime result = engine.parse(input);
        System.out.println("✅ Result: " + result.format(displayFormat));
      } catch (Exception e) {
        System.err.println("❌ Error: " + e.getMessage());
      }
    }
    scanner.close();
  }
}