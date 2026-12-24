package ru.creditcalculator.service;
import ru.creditcalculator.model.*;
import java.nio.file.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class ScheduleExporter {
 public void exportCsv(PaymentSchedule schedule,Path path) throws IOException {
  try(BufferedWriter out=Files.newBufferedWriter(path,StandardCharsets.UTF_8)){
   out.write('\uFEFF');
   out.write("Месяц;Основной долг;Проценты;Платёж;Остаток\n");
   for(Payment p:schedule.payments())out.write(p.month()+";"+p.principal()+";"+p.interest()+";"+p.total()+";"+p.balance()+"\n");
   out.write("ИТОГО;"+schedule.totalPrincipal()+";"+schedule.totalInterest()+";"+schedule.totalPaid()+";0.00\n");
  }
 }
}
