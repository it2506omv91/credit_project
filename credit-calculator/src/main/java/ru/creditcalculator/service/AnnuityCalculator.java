package ru.creditcalculator.service;
import ru.creditcalculator.model.*;
import java.math.*;
import java.util.*;
public final class AnnuityCalculator implements CreditCalculator {
 public PaymentSchedule calculate(CreditInput x){
  CalculationSupport.validate(x);
  BigDecimal rate=CalculationSupport.rate(x),balance=x.principal(),payment;
  if(x.mode()==CalculationMode.PAYMENT) payment=x.payment();
  else if(rate.signum()==0) payment=CalculationSupport.money(balance.divide(BigDecimal.valueOf(x.months()),20,RoundingMode.HALF_UP));
  else {
   BigDecimal factor=BigDecimal.ONE.add(rate).pow(x.months(),new MathContext(35,RoundingMode.HALF_UP));
   payment=CalculationSupport.money(balance.multiply(rate).multiply(factor).divide(factor.subtract(BigDecimal.ONE),20,RoundingMode.HALF_UP));
  }
  if(payment.signum()<=0) throw new IllegalArgumentException("Рассчитанный платёж меньше одной копейки.");
  List<Payment> rows=new ArrayList<>();
  int limit=x.mode()==CalculationMode.TERM?x.months():1200;
  for(int i=0;i<limit && balance.signum()>0;i++){
   BigDecimal interest=CalculationSupport.interest(balance,rate);
   BigDecimal principal=payment.subtract(interest);
   if(principal.signum()<=0) throw new IllegalArgumentException("Платёж не покрывает начисленные проценты.");
   // В последнем месяце погашаем остаток точно, даже если платёж отличается от регулярного.
   if(i==limit-1 && x.mode()==CalculationMode.TERM) principal=balance;
   else principal=principal.min(balance);
   balance=balance.subtract(principal);
   CalculationSupport.add(rows,principal,interest,balance);
  }
  if(balance.signum()>0) throw new IllegalArgumentException("Кредит не погашается в пределах 1200 месяцев. Увеличьте платёж.");
  return CalculationSupport.schedule(rows,x.principal());
 }
}
