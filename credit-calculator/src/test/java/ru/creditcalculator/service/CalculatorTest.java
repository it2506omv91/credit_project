package ru.creditcalculator.service;
import org.junit.jupiter.api.Test;
import ru.creditcalculator.model.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class CalculatorTest {
 private static BigDecimal d(String x){return new BigDecimal(x);}
 private static CreditInput input(String principal,String rate,Integer months,String payment,RepaymentType type,CalculationMode mode){return new CreditInput(d(principal),d(rate),months,payment==null?null:d(payment),type,mode);}
 private void closed(PaymentSchedule s,String principal){assertEquals(0,s.totalPrincipal().compareTo(d(principal)));assertEquals(0,s.payments().get(s.payments().size()-1).balance().signum());assertEquals(s.totalPrincipal().add(s.totalInterest()),s.totalPaid());}
 @Test void differentiatedKnownTerm(){var s=new DifferentiatedCalculator().calculate(input("100000.00","36",6,null,RepaymentType.DIFFERENTIATED,CalculationMode.TERM));assertEquals(6,s.payments().size());assertEquals(d("3000.00"),s.payments().get(0).interest());assertEquals(d("10500.00"),s.totalInterest());assertEquals(d("110500.00"),s.totalPaid());closed(s,"100000.00");}
 @Test void differentiatedKnownPayment(){var s=new DifferentiatedCalculator().calculate(input("100000.00","36",null,"19666.67",RepaymentType.DIFFERENTIATED,CalculationMode.PAYMENT));assertEquals(6,s.payments().size());closed(s,"100000.00");}
 @Test void annuityKnownTerm(){var s=new AnnuityCalculator().calculate(input("1200.00","12",12,null,RepaymentType.ANNUITY,CalculationMode.TERM));assertEquals(12,s.payments().size());assertEquals(d("106.62"),s.payments().get(0).total());closed(s,"1200.00");}
 @Test void annuityKnownPayment(){var s=new AnnuityCalculator().calculate(input("1200.00","12",null,"106.62",RepaymentType.ANNUITY,CalculationMode.PAYMENT));assertTrue(s.payments().size()>=12);closed(s,"1200.00");}
 @Test void zeroRate(){for(CreditCalculator calc:new CreditCalculator[]{new AnnuityCalculator(),new DifferentiatedCalculator()}){var s=calc.calculate(input("100.00","0",3,null,calc instanceof AnnuityCalculator?RepaymentType.ANNUITY:RepaymentType.DIFFERENTIATED,CalculationMode.TERM));assertEquals(d("0.00"),s.totalInterest());closed(s,"100.00");}}
 @Test void minimum(){var s=new DifferentiatedCalculator().calculate(input("0.01","0",1,null,RepaymentType.DIFFERENTIATED,CalculationMode.TERM));closed(s,"0.01");}
 @Test void invalid(){assertThrows(IllegalArgumentException.class,()->new AnnuityCalculator().calculate(input("-1","10",12,null,RepaymentType.ANNUITY,CalculationMode.TERM)));assertThrows(IllegalArgumentException.class,()->new AnnuityCalculator().calculate(input("100","-1",12,null,RepaymentType.ANNUITY,CalculationMode.TERM)));assertThrows(IllegalArgumentException.class,()->new DifferentiatedCalculator().calculate(input("100","10",0,null,RepaymentType.DIFFERENTIATED,CalculationMode.TERM)));}
 @Test void insufficientPayment(){assertThrows(IllegalArgumentException.class,()->new AnnuityCalculator().calculate(input("100000","36",null,"3000",RepaymentType.ANNUITY,CalculationMode.PAYMENT)));}
 @Test void tooLong(){assertThrows(IllegalArgumentException.class,()->new DifferentiatedCalculator().calculate(input("100000","0",null,"0.01",RepaymentType.DIFFERENTIATED,CalculationMode.PAYMENT)));}
 @Test void zeroRatePaymentMode(){var s=new AnnuityCalculator().calculate(input("100","0",null,"30",RepaymentType.ANNUITY,CalculationMode.PAYMENT));assertEquals(4,s.payments().size());closed(s,"100");}
}
