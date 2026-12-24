package ru.creditcalculator.service;
import ru.creditcalculator.model.*;
import ru.creditcalculator.validation.InputValidator;
import java.math.*;
import java.util.*;
final class CalculationSupport {
 static final RoundingMode ROUND=RoundingMode.HALF_UP;
 static final BigDecimal ZERO=new BigDecimal("0.00");
 static BigDecimal money(BigDecimal n){return n.setScale(2,ROUND);}
 static BigDecimal rate(CreditInput x){return x.annualRate().divide(new BigDecimal("1200"),20,ROUND);}
 static BigDecimal interest(BigDecimal balance,BigDecimal rate){return money(balance.multiply(rate));}
 static void validate(CreditInput x){InputValidator.validate(x);}
 static PaymentSchedule schedule(List<Payment> list, BigDecimal original){
  BigDecimal principal=ZERO,interest=ZERO;
  for(Payment p:list){principal=principal.add(p.principal());interest=interest.add(p.interest());}
  if(principal.compareTo(original)!=0 || list.isEmpty() || list.get(list.size()-1).balance().signum()!=0) throw new IllegalStateException("Ошибка закрытия кредита.");
  return new PaymentSchedule(list,principal,interest,principal.add(interest));
 }
 static void add(List<Payment> list,BigDecimal principal,BigDecimal interest,BigDecimal remaining){list.add(new Payment(list.size()+1,principal,interest,principal.add(interest),remaining));}
 private CalculationSupport(){}
}
