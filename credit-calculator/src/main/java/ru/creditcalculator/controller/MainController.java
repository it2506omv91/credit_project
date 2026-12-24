package ru.creditcalculator.controller;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import ru.creditcalculator.model.*;
import ru.creditcalculator.service.*;
import java.math.BigDecimal;
public final class MainController {
 private final TextField principal=new TextField("100000"),rate=new TextField("36"),term=new TextField("6"),payment=new TextField("20000");
 private final ComboBox<String> type=new ComboBox<>(),mode=new ComboBox<>();
 private final TableView<Payment> table=new TableView<>();
 private final Label summary=new Label("Введите параметры и нажмите «Рассчитать».");
 private PaymentSchedule current;
 public void show(Stage stage){
  type.getItems().addAll("Аннуитетный","Дифференцированный");type.getSelectionModel().select(1);
  mode.getItems().addAll("Известен срок","Известен платёж");mode.getSelectionModel().select(0);
  term.setPromptText("Месяцы");payment.setPromptText("Рубли");
  mode.setOnAction(e->updateMode());updateMode();
  GridPane fields=new GridPane();fields.setHgap(12);fields.setVgap(10);
  add(fields,0,"Сумма кредита, ₽",principal);add(fields,1,"Годовая ставка, %",rate);add(fields,2,"Тип погашения",type);add(fields,3,"Режим расчёта",mode);add(fields,4,"Срок, месяцев",term);add(fields,5,"Первый / ежемесячный платёж, ₽",payment);
  for(String[] c:new String[][]{{"Месяц","month"},{"Основной долг","principal"},{"Проценты","interest"},{"Платёж","total"},{"Остаток","balance"}}){
   TableColumn<Payment,String> col=new TableColumn<>(c[0]);String key=c[1];
   col.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(switch(key){case "month"->String.valueOf(d.getValue().month());case "principal"->d.getValue().principal().toPlainString();case "interest"->d.getValue().interest().toPlainString();case "total"->d.getValue().total().toPlainString();default->d.getValue().balance().toPlainString();}));col.setPrefWidth(key.equals("month")?90:160);table.getColumns().add(col);
  }
  Button calculate=new Button("Рассчитать"),export=new Button("Экспорт CSV");calculate.setOnAction(e->calculate());export.setOnAction(e->{if(current==null){error("Сначала выполните расчёт.");return;}FileChooser chooser=new FileChooser();chooser.setInitialFileName("schedule.csv");chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV","*.csv"));java.io.File file=chooser.showSaveDialog(stage);if(file!=null)try{new ScheduleExporter().exportCsv(current,file.toPath());}catch(Exception ex){error("Ошибка экспорта: "+ex.getMessage());}});
  HBox actions=new HBox(12,calculate,export);VBox root=new VBox(14,new Label("Кредитный калькулятор"),fields,actions,summary,table);root.setPadding(new Insets(20));VBox.setVgrow(table,Priority.ALWAYS);
  Scene scene=new Scene(root,900,700);var css=getClass().getResource("/css/app.css");if(css!=null)scene.getStylesheets().add(css.toExternalForm());stage.setTitle("Кредитный калькулятор");stage.setScene(scene);stage.show();
 }
 private void add(GridPane grid,int row,String label,Control control){grid.add(new Label(label),0,row);grid.add(control,1,row);control.setMaxWidth(Double.MAX_VALUE);}
 private void updateMode(){boolean byTerm=mode.getSelectionModel().getSelectedIndex()==0;term.setDisable(!byTerm);payment.setDisable(byTerm);}
 private BigDecimal decimal(TextField field,String label){String s=field.getText().trim().replace(',','.');if(s.isEmpty())throw new IllegalArgumentException("Поле «"+label+"» обязательно.");try{return new BigDecimal(s);}catch(NumberFormatException e){throw new IllegalArgumentException("Поле «"+label+"» должно содержать число.");}}
 private void calculate(){try{
  CalculationMode m=mode.getSelectionModel().getSelectedIndex()==0?CalculationMode.TERM:CalculationMode.PAYMENT;
  Integer months=null;BigDecimal amount=null;
  if(m==CalculationMode.TERM){try{months=Integer.valueOf(term.getText().trim());}catch(NumberFormatException e){throw new IllegalArgumentException("Срок должен быть положительным целым числом.");}}
  else amount=decimal(payment,"Платёж");
  RepaymentType t=type.getSelectionModel().getSelectedIndex()==0?RepaymentType.ANNUITY:RepaymentType.DIFFERENTIATED;
  CreditInput input=new CreditInput(decimal(principal,"Сумма кредита"),decimal(rate,"Процентная ставка"),months,amount,t,m);
  current=(t==RepaymentType.ANNUITY?new AnnuityCalculator():new DifferentiatedCalculator()).calculate(input);
  table.getItems().setAll(current.payments());summary.setText("Месяцев: "+current.payments().size()+"   Основной долг: "+current.totalPrincipal()+" ₽   Проценты: "+current.totalInterest()+" ₽   Всего: "+current.totalPaid()+" ₽");
 }catch(IllegalArgumentException|ArithmeticException e){current=null;table.getItems().clear();summary.setText("Исправьте параметры кредита.");error(e.getMessage());}catch(Exception e){current=null;table.getItems().clear();error("Не удалось выполнить расчёт: "+e.getMessage());}}
 private void error(String message){Alert a=new Alert(Alert.AlertType.ERROR,message,ButtonType.OK);a.setHeaderText("Ошибка ввода или расчёта");a.showAndWait();}
}
