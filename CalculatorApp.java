import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class CalculatorApp extends JFrame implements ActionListener {

    private JTextField display;
    private StringBuilder input;

    public CalculatorApp() {
        input = new StringBuilder();

        // Frame setup
        setTitle("Calculator - Java Swing");
        setSize(350, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background panel
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255)); // light blue shade
        add(panel);

        // Display
        display = new JTextField();
        display.setFont(new Font("Segoe UI", Font.BOLD, 26));
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setForeground(new Color(33, 37, 41));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(display, BorderLayout.NORTH);

        // Buttons grid
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buttonPanel.setBackground(new Color(240, 248, 255));

        String[] buttons = {
                "C", "⌫", "%", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", 
        };

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
            btn.setFocusPainted(false);
            btn.setForeground(Color.WHITE);
            btn.setBackground(getButtonColor(text));
            btn.setBorderPainted(false);
            btn.addActionListener(this);
            buttonPanel.add(btn);
        }

        panel.add(buttonPanel, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Made by Nishchay", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        footer.setForeground(new Color(80, 80, 80));
        footer.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        panel.add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private Color getButtonColor(String text) {
        if ("C".equals(text) || "⌫".equals(text)) return new Color(220, 53, 69); // red
        if ("%".equals(text) || "/".equals(text) || "*".equals(text) ||
            "-".equals(text) || "+".equals(text)) return new Color(13, 110, 253); // blue
        if ("=".equals(text)) return new Color(25, 135, 84); // green
        return new Color(52, 58, 64); // gray for numbers
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "C":
                input.setLength(0);
                display.setText("");
                break;

            case "⌫":
                if (input.length() > 0) {
                    input.deleteCharAt(input.length() - 1);
                    display.setText(input.toString());
                }
                break;

            case "=":
                try {
                    double result = evaluate(input.toString());
                    display.setText(String.valueOf(result));
                    input.setLength(0);
                } catch (Exception ex) {
                    display.setText("Error");
                    input.setLength(0);
                }
                break;

            default:
                input.append(command);
                display.setText(input.toString());
                break;
        }
    }

    // Custom evaluator (no external libraries)
    private double evaluate(String expression) {
        Stack<Double> numbers = new Stack<>();
        Stack<Character> operations = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder num = new StringBuilder();
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    num.append(expression.charAt(i++));
                }
                i--;
                numbers.push(Double.parseDouble(num.toString()));
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%') {
                while (!operations.isEmpty() && precedence(operations.peek()) >= precedence(c)) {
                    double b = numbers.pop();
                    double a = numbers.pop();
                    numbers.push(applyOp(operations.pop(), a, b));
                }
                operations.push(c);
            }
        }

        while (!operations.isEmpty()) {
            double b = numbers.pop();
            double a = numbers.pop();
            numbers.push(applyOp(operations.pop(), a, b));
        }

        return numbers.pop();
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/' || op == '%') return 2;
        return 0;
    }

    private double applyOp(char op, double a, double b) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return b == 0 ? 0 : a / b;
            case '%': return a % b;
        }
        return 0;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculatorApp());
    }
}
