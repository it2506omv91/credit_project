package ru.creditcalculator.model;
import java.math.BigDecimal;
public record Payment(int month, BigDecimal principal, BigDecimal interest, BigDecimal total, BigDecimal balance) {}
