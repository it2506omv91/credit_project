package ru.creditcalculator.service;
import ru.creditcalculator.model.*;
import java.math.*;
import java.util.*;
public final class DifferentiatedCalculator implements CreditCalculator {
 public PaymentSchedule calculate(CreditInput x){
  CalculationSupport.validate(x);
  BigDecimal balance=x.principal(),rate=CalculationSupport.rate(x),part;
  if(x.mode()==CalculationMode.TERM) part=CalculationSupport.money(balance.divide(BigDecimal.valueOf(x.months()),20,RoundingMode.HALF_UP));
  else {
   BigDecimal firstInterest=CalculationSupport.interest(balance,rate);
   part=x.payment().subtract(firstInterest);
   if(part.signum()<=0) throw new IllegalArgumentException("Платёж не покрывает начисленные проценты.");
  }
  if(part.signum()<=0) throw new IllegalArgumentException("Платёж слишком мал для погашения кредита.");
  List<Payment> rows=new ArrayList<>();
  int limit=x.mode()==CalculationMode.TERM?x.months():1200;
  for(int i=0;i<limit && balance.signum()>0;i++){
   BigDecimal interest = CalculationSupport.interest(balance, rate);

   BigDecimal paid;

   if (x.mode() == CalculationMode.TERM
           && i == x.months() - 1) {
    paid = balance;
   } else {
    paid = part.min(balance);
   }

   balance = balance.subtract(paid);
   CalculationSupport.add(rows,paid,interest,balance);
  }
  if(balance.signum()>0) throw new IllegalArgumentException("Кредит не погашается в пределах 1200 месяцев. Увеличьте платёж.");
  return CalculationSupport.schedule(rows,x.principal());
 }
}
