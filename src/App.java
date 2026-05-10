import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class App extends Application {

    String current = "";
    TextField display = new TextField();

    @Override
    public void start(Stage stage) {

        display.setEditable(false);
        display.setStyle("-fx-font-size: 24px; -fx-background-color: #1e1e2f; -fx-text-fill: white;");
        display.setPrefHeight(60);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        String[][] buttons = {
                {"7", "8", "9", "/"},
                {"4", "5", "6", "*"},
                {"1", "2", "3", "-"},
                {"0", "C", "=", "+"}
        };

        for (int r = 0; r < buttons.length; r++) {
            for (int c = 0; c < buttons[r].length; c++) {

                String text = buttons[r][c];
                Button btn = new Button(text);

                btn.setPrefSize(80, 80);
                btn.setStyle("""
                        -fx-font-size: 18px;
                        -fx-background-color: #2d2d44;
                        -fx-text-fill: white;
                        -fx-background-radius: 10;
                        """);

                btn.setOnAction(e -> handle(text));

                grid.add(btn, c, r);
            }
        }

        VBox root = new VBox(15, display, grid);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #12121a;");

        Scene scene = new Scene(root, 350, 450);

        stage.setTitle("🔥 Stylish Calculator");
        stage.setScene(scene);
        stage.show();
    }

    private void handle(String value) {

        if (value.equals("C")) {
            current = "";
            display.setText("");
            return;
        }

        if (value.equals("=")) {
            try {
                double result = eval(current);
                display.setText(String.valueOf(result));
                current = String.valueOf(result);
            } catch (Exception e) {
                display.setText("Error");
                current = "";
            }
            return;
        }

        current += value;
        display.setText(current);
    }

  
    private double eval(String expr) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                while (true) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                while (true) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                if (ch >= '0' && ch <= '9') {
                    while (ch >= '0' && ch <= '9' || ch == '.') nextChar();
                    x = Double.parseDouble(expr.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Invalid");
                }

                return x;
            }
        }.parse();
    }

    public static void main(String[] args) {
        launch(args);
    }
}