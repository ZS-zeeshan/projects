import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class CalculatorUI extends JFrame implements ActionListener {
    private JTextField display;
    private StringBuilder input = new StringBuilder();

    public CalculatorUI() {
        setTitle("Calculator");
        setSize(300, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));

        display = new JTextField();
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        add(display, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 4, 10, 10));
        String[] buttons = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", "C", "=", "+"
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 22));
            button.addActionListener(this);
            panel.add(button);
        }

        add(panel, BorderLayout.CENTER);
        setLocationRelativeTo(null); // center window
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if (command.equals("C")) {
            input.setLength(0);
            display.setText("");
        } else if (command.equals("=")) {
            try {
                String expr = input.toString().trim();
                if (expr.isEmpty()) return;
                double result = evaluateExpression(expr);
                // remove trailing .0 for integers
                if (result == (long) result) {
                    display.setText(String.valueOf((long) result));
                } else {
                    display.setText(String.valueOf(result));
                }
                input.setLength(0);
            } catch (Exception ex) {
                ex.printStackTrace(); // show error in console for debugging
                display.setText("Error");
                input.setLength(0);
            }
        } else {
            // append typed key
            input.append(command);
            display.setText(input.toString());
        }
    }

    /**
     * A simple expression evaluator supporting:
     * - decimal numbers
     * - + - * / operators
     * - parentheses: ( )
     *
     * Uses the shunting-yard / stack method.
     */
    private static double evaluateExpression(String expr) throws Exception {
        // Remove spaces
        expr = expr.replaceAll("\\s+", "");
        if (expr.isEmpty()) throw new Exception("Empty expression");

        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < expr.length(); ) {
            char ch = expr.charAt(i);

            if (ch == '(') {
                ops.push(ch);
                i++;
            } else if (ch == ')') {
                while (!ops.isEmpty() && ops.peek() != '(') {
                    applyTopOp(values, ops);
                }
                if (ops.isEmpty() || ops.pop() != '(') {
                    throw new Exception("Mismatched parentheses");
                }
                i++;
            } else if (isOperator(ch)) {
                // Handle unary minus: if it's at start or previous is operator or '('
                if (ch == '-' && (i == 0 || isOperator(expr.charAt(i - 1)) || expr.charAt(i - 1) == '(')) {
                    // parse negative number
                    int j = i + 1;
                    StringBuilder sb = new StringBuilder("-");
                    // digits and optional dot
                    while (j < expr.length() && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) {
                        sb.append(expr.charAt(j++));
                    }
                    values.push(Double.parseDouble(sb.toString()));
                    i = j;
                } else {
                    while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(ch)) {
                        applyTopOp(values, ops);
                    }
                    ops.push(ch);
                    i++;
                }
            } else if (Character.isDigit(ch) || ch == '.') {
                // parse number (integer or decimal)
                int j = i;
                StringBuilder sb = new StringBuilder();
                while (j < expr.length() && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) {
                    sb.append(expr.charAt(j++));
                }
                values.push(Double.parseDouble(sb.toString()));
                i = j;
            } else {
                throw new Exception("Invalid character: " + ch);
            }
        }

        while (!ops.isEmpty()) {
            if (ops.peek() == '(' || ops.peek() == ')') {
                throw new Exception("Mismatched parentheses");
            }
            applyTopOp(values, ops);
        }

        if (values.isEmpty()) throw new Exception("No values");
        double result = values.pop();
        if (!values.isEmpty()) throw new Exception("Invalid expression");
        return result;
    }

    private static void applyTopOp(Stack<Double> values, Stack<Character> ops) throws Exception {
        if (values.size() < 2) throw new Exception("Insufficient values");
        double b = values.pop();
        double a = values.pop();
        char op = ops.pop();
        double res = 0;
        switch (op) {
            case '+': res = a + b; break;
            case '-': res = a - b; break;
            case '*': res = a * b; break;
            case '/':
                if (b == 0) throw new Exception("Division by zero");
                res = a / b;
                break;
            default: throw new Exception("Unknown operator: " + op);
        }
        values.push(res);
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private static int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    public static void main(String[] args) {
        // Ensure Swing runs on EDT
        SwingUtilities.invokeLater(() -> new CalculatorUI());
    }
}
