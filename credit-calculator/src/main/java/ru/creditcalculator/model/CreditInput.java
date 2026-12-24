package ru.creditcalculator.model;
import java.math.BigDecimal;
public record CreditInput(BigDecimal principal, BigDecimal annualRate, Integer months, BigDecimal payment, RepaymentType type, CalculationMode mode) {}
