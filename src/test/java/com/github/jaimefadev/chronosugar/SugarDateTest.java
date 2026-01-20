package com.github.jaimefadev.chronosugar;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class SugarDateTest {

  @Test
  void testFromGetDateTimeToString() {
    LocalDateTime dt = LocalDateTime.parse("2020-01-15T10:15:30");
    SugarDate sd = SugarDate.from(dt.toString());
    assertEquals(dt, sd.getDateTime());
    assertEquals(dt.toString(), sd.toString());
  }

  @Test
  void testNowIsNotNull() {
    SugarDate sd = SugarDate.now();
    assertNotNull(sd.getDateTime());
  }

  @Test
  void testPlusMinusDaysWeeksMonthsYears() {
    LocalDateTime base = LocalDateTime.parse("2020-01-01T00:00:00");
    SugarDate sd = SugarDate.from(base.toString());

    assertEquals(base.plusDays(5), sd.plusDays(5).getDateTime());
    assertEquals(base.minusDays(3), sd.minusDays(3).getDateTime());

    assertEquals(base.plusWeeks(2), sd.plusWeeks(2).getDateTime());
    assertEquals(base.minusWeeks(1), sd.minusWeeks(1).getDateTime());

    assertEquals(base.plusMonths(6), sd.plusMonths(6).getDateTime());
    assertEquals(base.minusMonths(2), sd.minusMonths(2).getDateTime());

    assertEquals(base.plusYears(1), sd.plusYears(1).getDateTime());
    assertEquals(base.minusYears(5), sd.minusYears(5).getDateTime());
  }

  @Test
  void testStartEndOfDayWeekMonthYear() {
    LocalDateTime dt = LocalDateTime.parse("2021-03-17T13:45:20"); // Wed
    SugarDate sd = SugarDate.from(dt.toString());

    assertEquals(dt.toLocalDate().atStartOfDay(), sd.atStartOfDay().getDateTime());
    assertEquals(dt.toLocalDate().atTime(23,59,59,999999999), sd.atEndOfDay().getDateTime());

    LocalDateTime expectedStartOfWeek = dt.minusDays(dt.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay();
    assertEquals(expectedStartOfWeek, sd.atStartOfWeek().getDateTime());

    LocalDateTime expectedEndOfWeek = dt.plusDays(7 - dt.getDayOfWeek().getValue()).toLocalDate().atTime(23,59,59,999999999);
    assertEquals(expectedEndOfWeek, sd.atEndOfWeek().getDateTime());

    LocalDateTime expectedStartOfMonth = dt.withDayOfMonth(1).toLocalDate().atStartOfDay();
    assertEquals(expectedStartOfMonth, sd.atStartOfMonth().getDateTime());

    LocalDateTime expectedEndOfMonth = dt.withDayOfMonth(dt.toLocalDate().lengthOfMonth()).toLocalDate().atTime(23,59,59,999999999);
    assertEquals(expectedEndOfMonth, sd.atEndOfMonth().getDateTime());

    LocalDateTime expectedStartOfYear = dt.withDayOfYear(1).toLocalDate().atStartOfDay();
    assertEquals(expectedStartOfYear, sd.atStartOfYear().getDateTime());

    LocalDateTime expectedEndOfYear = dt.withDayOfYear(dt.toLocalDate().lengthOfYear()).toLocalDate().atTime(23,59,59,999999999);
    assertEquals(expectedEndOfYear, sd.atEndOfYear().getDateTime());
  }

  @Test
  void testNextAndPrevious() {
    LocalDateTime dt = LocalDateTime.parse("2022-01-05T10:00:00"); // Wednesday (3)
    SugarDate sd = SugarDate.from(dt.toString());

    // Next Friday (5)
    LocalDateTime expectedNextFriday = dt.plusDays( (5 - dt.getDayOfWeek().getValue() + 7) % 7 );
    if (expectedNextFriday.equals(dt)) expectedNextFriday = expectedNextFriday.plusDays(7);
    assertEquals(expectedNextFriday, sd.next(5).getDateTime());

    // Next Wednesday (same day) should return next week's Wednesday
    assertEquals(dt.plusDays(7), sd.next(3).getDateTime());

    // Previous Monday (1)
    LocalDateTime expectedPrevMonday = dt.minusDays( (dt.getDayOfWeek().getValue() - 1 + 7) % 7 );
    if (expectedPrevMonday.equals(dt)) expectedPrevMonday = expectedPrevMonday.minusDays(7);
    assertEquals(expectedPrevMonday, sd.previous(1).getDateTime());

    // Previous Wednesday (same day) should return last week's Wednesday
    assertEquals(dt.minusDays(7), sd.previous(3).getDateTime());
  }

  @Test
  void testCutoff() {
    LocalDateTime dt1 = LocalDateTime.parse("2020-03-10T12:00:00");
    SugarDate sd1 = SugarDate.from(dt1.toString());
    // day = 15 -> current day (10) < 15 so expect previous month first day
    assertEquals(LocalDate.of(2020,2,1).atStartOfDay(), sd1.cutoff(15).getDateTime());

    LocalDateTime dt2 = LocalDateTime.parse("2020-03-20T12:00:00");
    SugarDate sd2 = SugarDate.from(dt2.toString());
    // day = 15 -> current day (20) >= 15 so expect current month first day
    assertEquals(LocalDate.of(2020,3,1).atStartOfDay(), sd2.cutoff(15).getDateTime());
  }

  @Test
  void testWindowWithAnchorAndDefaultAnchor() {
    LocalDateTime dt = LocalDateTime.parse("2020-03-15T12:00:00");
    SugarDate sd = SugarDate.from(dt.toString());

    String anchor = "2020-01-01";
    int count = 3;
    String unit = "months";

    LocalDateTime anchorDt = LocalDate.parse(anchor).atStartOfDay();
    ChronoUnit chronoUnit = ChronoUnit.MONTHS;
    long unitsSinceAnchor = anchorDt.until(dt, chronoUnit);
    long currentBucketIndex = unitsSinceAnchor / count;
    LocalDateTime expectedWindowEnd = anchorDt.plus((currentBucketIndex + 1) * count, chronoUnit).minusNanos(1);

    assertEquals(expectedWindowEnd, sd.window(count, unit, anchor).getDateTime());

    // default anchor should be start of year
    SugarDate sd2 = SugarDate.from(LocalDateTime.parse("2021-05-10T08:00:00").toString());
    LocalDateTime defaultAnchor = sd2.getDateTime().withDayOfYear(1).toLocalDate().atStartOfDay();
    long unitsSinceAnchor2 = defaultAnchor.until(sd2.getDateTime(), ChronoUnit.WEEKS);
    long idx2 = unitsSinceAnchor2 / 2;
    LocalDateTime expected2 = defaultAnchor.plus((idx2 + 1) * 2, ChronoUnit.WEEKS).minusNanos(1);

    assertEquals(expected2, sd2.window(2, "week").getDateTime());
  }

  @Test
  void testWindowUnsupportedUnitThrows() {
    SugarDate sd = SugarDate.from("2020-01-10T00:00:00");
    assertThrows(IllegalArgumentException.class, () -> sd.window(1, "century", "2020-01-01"));
  }

  @Test
  void testAtStartOfQuarter() {
    LocalDateTime dt = LocalDateTime.parse("2021-08-12T09:30:00"); // August -> quarter 3
    SugarDate sd = SugarDate.from(dt.toString());
    LocalDateTime expected = dt.withMonth(7).withDayOfMonth(1).toLocalDate().atStartOfDay();
    assertEquals(expected, sd.atStartOfQuarter(3).getDateTime());
  }

}
