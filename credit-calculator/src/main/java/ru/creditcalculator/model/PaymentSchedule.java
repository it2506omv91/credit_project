package ru.creditcalculator.model;
import java.math.BigDecimal;
import java.util.List;
public record PaymentSchedule(List<Payment> payments, BigDecimal totalPrincipal, BigDecimal totalInterest, BigDecimal totalPaid) { public PaymentSchedule { payments=List.copyOf(payments); } }
