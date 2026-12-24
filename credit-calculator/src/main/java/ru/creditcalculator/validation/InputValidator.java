package ru.creditcalculator.validation;
import ru.creditcalculator.model.*;
import java.math.BigDecimal;
public final class InputValidator {
 private InputValidator() {}
 public static void validate(CreditInput x) {
  if(x==null || x.type()==null || x.mode()==null) throw new IllegalArgumentException("Выберите тип и режим расчёта.");
  if(x.principal()==null || x.principal().compareTo(new BigDecimal("0.01"))<0 || x.principal().scale()>2) throw new IllegalArgumentException("Сумма кредита должна быть не менее 0,01 руб. и содержать не более 2 знаков после запятой.");
  if(x.annualRate()==null || x.annualRate().signum()<0) throw new IllegalArgumentException("Процентная ставка не может быть отрицательной.");
  if(x.mode()==CalculationMode.TERM && (x.months()==null || x.months()<1 || x.months()>1200)) throw new IllegalArgumentException("Срок должен составлять от 1 до 1200 месяцев.");
  if(x.mode()==CalculationMode.PAYMENT && (x.payment()==null || x.payment().signum()<=0 || x.payment().scale()>2)) throw new IllegalArgumentException("Платёж должен быть больше нуля и указан с точностью до копеек.");
 }
}
