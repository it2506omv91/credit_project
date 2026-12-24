package ru.creditcalculator;
import javafx.application.Application;
import javafx.stage.Stage;
import ru.creditcalculator.controller.MainController;
public final class FxApp extends Application {
 @Override public void start(Stage stage){new MainController().show(stage);}
 public static void main(String[] args){launch(args);}
}
