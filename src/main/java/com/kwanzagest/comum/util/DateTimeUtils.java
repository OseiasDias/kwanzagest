package com.kwanzagest.comum.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public final class DateTimeUtils {

    private DateTimeUtils() {
    }

    /**
     * Início do dia (00:00:00) em UTC para a data indicada.
     */
    public static Instant startOfDay(LocalDate date) {
        return date.atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    /**
     * Fim do dia (23:59:59.999999999) em UTC para a data indicada.
     */
    public static Instant endOfDay(LocalDate date) {
        return date.atTime(23, 59, 59, 999_999_999).toInstant(ZoneOffset.UTC);
    }

    /**
     * Início do mês para a data indicada.
     */
    public static LocalDate startOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    /**
     * Fim do mês para a data indicada.
     */
    public static LocalDate endOfMonth(LocalDate date) {
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * Período "hoje" em UTC.
     */
    public static LocalDate[] today() {
        LocalDate d = LocalDate.now(ZoneOffset.UTC);
        return new LocalDate[]{d, d};
    }

    /**
     * Últimos N dias (inclusive hoje) em UTC.
     */
    public static LocalDate[] lastNDays(int n) {
        LocalDate end = LocalDate.now(ZoneOffset.UTC);
        LocalDate start = end.minusDays(Math.max(1, n) - 1L);
        return new LocalDate[]{start, end};
    }

    /**
     * Mês atual (início e fim) em UTC.
     */
    public static LocalDate[] currentMonth() {
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        return new LocalDate[]{startOfMonth(now), endOfMonth(now)};
    }

    /**
     * Mês anterior (início e fim) em UTC.
     */
    public static LocalDate[] previousMonth() {
        LocalDate now = LocalDate.now(ZoneOffset.UTC).minusMonths(1);
        return new LocalDate[]{startOfMonth(now), endOfMonth(now)};
    }

    /**
     * Ano atual (início e fim) em UTC.
     */
    public static LocalDate[] currentYear() {
        int year = LocalDate.now(ZoneOffset.UTC).getYear();
        return new LocalDate[]{LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31)};
    }
}