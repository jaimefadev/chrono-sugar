package com.github.jaimefadev.chronosugar;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class SugarDate {

  private final LocalDateTime dateTime;

  private SugarDate(LocalDateTime dateTime) {
    this.dateTime = dateTime;
  }

  public static SugarDate from(String dateTime) {
    final LocalDateTime parsedDateTime = LocalDateTime.parse(dateTime);
    return new SugarDate(parsedDateTime);
  }

  public static SugarDate now() {
    return new SugarDate(LocalDateTime.now());
  }

  public LocalDateTime getDateTime() {
    return dateTime;
  }

  @Override
  public String toString() {
    return dateTime.toString();
  }

  // FLUENT INTERFACE


  public SugarDate plusDays(int days) {
    return new SugarDate(this.dateTime.plusDays(days));
  }

  public SugarDate minusDays(int days) {
    return new SugarDate(this.dateTime.minusDays(days));
  }

  public SugarDate plusWeeks(int weeks) {
    return new SugarDate(this.dateTime.plusWeeks(weeks));
  }

  public SugarDate minusWeeks(int weeks) {
    return new SugarDate(this.dateTime.minusWeeks(weeks));
  }

  public SugarDate plusMonths(int months) {
    return new SugarDate(this.dateTime.plusMonths(months));
  }

  public SugarDate minusMonths(int months) {
    return new SugarDate(this.dateTime.minusMonths(months));
  }

  public SugarDate plusYears(int years) {
    return new SugarDate(this.dateTime.plusYears(years));
  }

  public SugarDate minusYears(int years) {
    return new SugarDate(this.dateTime.minusYears(years));
  }

  public SugarDate atStartOfDay() {
    return new SugarDate(this.dateTime.toLocalDate().atStartOfDay());
  }

  public SugarDate atEndOfDay() {
    return new SugarDate(this.dateTime.toLocalDate().atTime(23, 59, 59, 999999999));
  }

  public SugarDate atStartOfWeek() {
    LocalDateTime startOfWeek = this.dateTime.minusDays(this.dateTime.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
    return new SugarDate(startOfWeek);
  }

  public SugarDate atEndOfWeek() {
    LocalDateTime endOfWeek = this.dateTime.plusDays(7 - this.dateTime.getDayOfWeek().getValue()).toLocalDate().atTime(23, 59, 59, 999999999);
    return new SugarDate(endOfWeek);
  }

  public SugarDate atStartOfMonth() {
    LocalDateTime startOfMonth = this.dateTime.withDayOfMonth(1).toLocalDate().atStartOfDay();
    return new SugarDate(startOfMonth);
  }

  public SugarDate atEndOfMonth() {
    LocalDateTime endOfMonth = this.dateTime.withDayOfMonth(this.dateTime.toLocalDate().lengthOfMonth()).toLocalDate().atTime(23, 59, 59, 999999999);
    return new SugarDate(endOfMonth);
  }

  public SugarDate atStartOfYear() {
    LocalDateTime startOfYear = this.dateTime.withDayOfYear(1).toLocalDate().atStartOfDay();
    return new SugarDate(startOfYear);
  }

  public SugarDate atEndOfYear() {
    LocalDateTime endOfYear = this.dateTime.withDayOfYear(this.dateTime.toLocalDate().lengthOfYear()).toLocalDate().atTime(23, 59, 59, 999999999);
    return new SugarDate(endOfYear);
  }

  public SugarDate next(int dayOfWeek) {
    LocalDateTime nextDate = this.dateTime;
    do {
      nextDate = nextDate.plusDays(1);
    } while (nextDate.getDayOfWeek().getValue() != dayOfWeek);
    return new SugarDate(nextDate);
  }

  public SugarDate previous(int dayOfWeek) {
    LocalDateTime previousDate = this.dateTime;
    do {
      previousDate = previousDate.minusDays(1);
    } while (previousDate.getDayOfWeek().getValue() != dayOfWeek);
    return new SugarDate(previousDate);
  }

  public SugarDate cutoff(int day) {
    var targetDate = (this.dateTime.getDayOfMonth() < day)
        ? this.dateTime.minusMonths(1).withDayOfMonth(1)
        : this.dateTime.withDayOfMonth(1);
    return new SugarDate(targetDate.toLocalDate().atStartOfDay());
  }

  public SugarDate window(int count, String unit, String anchorIso) {
    LocalDateTime anchor = LocalDate.parse(anchorIso).atStartOfDay();

    ChronoUnit chronoUnit = switch (unit.toLowerCase()) {
      case "days", "day" -> ChronoUnit.DAYS;
      case "weeks", "week" -> ChronoUnit.WEEKS;
      case "months", "month" -> ChronoUnit.MONTHS;
      case "years", "year" -> ChronoUnit.YEARS;
      default -> throw new IllegalArgumentException("Unsupported unit: " + unit);
    };

    long unitsSinceAnchor = anchor.until(this.dateTime, chronoUnit);

    long currentBucketIndex = unitsSinceAnchor / count;

    LocalDateTime windowEnd = anchor.plus((currentBucketIndex + 1) * count, chronoUnit)
        .minusNanos(1);

    return new SugarDate(windowEnd);
  }

  public SugarDate window(int count, String unit) {
    final String defaultAnchor = this.dateTime.withDayOfYear(1).toLocalDate().toString();
    return window(count, unit, defaultAnchor);
  }

  public SugarDate atStartOfQuarter(int quarter) {
    int month = (quarter - 1) * 3 + 1;
    LocalDateTime startOfQuarter = this.dateTime.withMonth(month).withDayOfMonth(1).toLocalDate().atStartOfDay();
    return new SugarDate(startOfQuarter);
  }

}
