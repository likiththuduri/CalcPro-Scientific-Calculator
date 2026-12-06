
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CalcPro extends JFrame {

    private static final Color BG = new Color(18, 20, 28);
    private static final Color PANEL = new Color(28, 31, 42);
    private static final Color BUTTON = new Color(43, 47, 62);
    private static final Color ACCENT = new Color(105, 123, 255);
    private static final Color TEXT = new Color(240, 242, 250);
    private static final Color MUTED = new Color(160, 166, 185);

    private final JTextField display = new JTextField("0");
    private final JLabel status = new JLabel("Ready");
    private final CalculatorEngine engine = new CalculatorEngine();
    private final HistoryRepository historyRepository = new HistoryRepository();

    private boolean degrees = true;
    private boolean justCalculated = false;

    public CalcPro() {
        super("CalcPro | Scientific Calculator");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 740);
        setMinimumSize(new Dimension(420, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(12, 12));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCalculator(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        installKeyboardShortcuts();
        setVisible(true);

        SwingUtilities.invokeLater(() -> display.requestFocusInWindow());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(new EmptyBorder(18, 20, 0, 20));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("CalcPro");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel subtitle = new JLabel(
                "SCIENTIFIC CALCULATOR  •  SMART HISTORY");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));

        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);

        JButton mode = makeButton("DEG", ACCENT, TEXT);
        mode.setToolTipText("Switch between degrees and radians");

        mode.addActionListener(e -> {
            degrees = !degrees;
            mode.setText(degrees ? "DEG" : "RAD");
            status.setText("Angle mode: "
                    + (degrees ? "Degrees" : "Radians"));
        });

        header.add(mode, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCalculator() {
        JPanel main = new JPanel(new BorderLayout(10, 12));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(10, 18, 0, 18));

        JPanel displayPanel = new JPanel(new BorderLayout(6, 8));
        displayPanel.setBackground(PANEL);
        displayPanel.setBorder(new EmptyBorder(16, 14, 16, 14));

        JLabel expressionLabel = new JLabel("EXPRESSION / RESULT");
        expressionLabel.setForeground(MUTED);
        expressionLabel.setFont(new Font("SansSerif", Font.BOLD, 10));

        display.setFont(new Font("Consolas", Font.PLAIN, 27));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setForeground(TEXT);
        display.setCaretColor(TEXT);
        display.setBackground(PANEL);
        display.setBorder(null);
        display.setSelectionColor(ACCENT);
        display.setSelectedTextColor(Color.WHITE);

        displayPanel.add(expressionLabel, BorderLayout.NORTH);
        displayPanel.add(display, BorderLayout.CENTER);
        main.add(displayPanel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 5, 8, 8));
        grid.setBackground(BG);

        String[][] keys = {
            {"sin", "cos", "tan", "log", "ln"},
            {"√", "x²", "^", "(", ")"},
            {"C", "⌫", "%", "÷", "×"},
            {"7", "8", "9", "−", "Hist"},
            {"4", "5", "6", "+", "Stats"},
            {"1", "2", "3", ".", "="}
        };

        for (String[] row : keys) {
            for (String key : row) {
                Color color = BUTTON;

                if ("=".equals(key)) {
                    color = ACCENT;
                } else if ("C".equals(key) || "⌫".equals(key)) {
                    color = new Color(95, 57, 70);
                } else if ("Hist".equals(key) || "Stats".equals(key)) {
                    color = new Color(48, 62, 88);
                } else if (isOperatorKey(key) || isFunctionKey(key)) {
                    color = new Color(55, 60, 80);
                }

                JButton button = makeButton(key, color, TEXT);
                button.addActionListener(e -> handleKey(key));
                grid.add(button);
            }
        }

        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 8, 8));
        bottomRow.setBackground(BG);

        JButton zero = makeButton("0", BUTTON, TEXT);
        JButton help = makeButton("Help", new Color(48, 62, 88), TEXT);

        zero.addActionListener(e -> handleKey("0"));
        help.addActionListener(e -> showHelp());

        bottomRow.add(zero);
        bottomRow.add(help);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setBackground(BG);
        center.add(grid, BorderLayout.CENTER);
        center.add(bottomRow, BorderLayout.SOUTH);

        main.add(center, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);
        footer.setBorder(new EmptyBorder(0, 20, 14, 20));

        status.setForeground(MUTED);
        status.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.add(status, BorderLayout.CENTER);

        JLabel db = new JLabel("JAVA  •  SWING  •  JDBC  •  MYSQL");
        db.setForeground(MUTED);
        db.setFont(new Font("SansSerif", Font.PLAIN, 9));
        footer.add(db, BorderLayout.EAST);

        return footer;
    }

    private JButton makeButton(String text, Color background,
                               Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private boolean isOperatorKey(String key) {
        return "+".equals(key) || "−".equals(key)
                || "÷".equals(key) || "×".equals(key)
                || "^".equals(key) || "%".equals(key);
    }

    private boolean isFunctionKey(String key) {
        return "sin".equals(key) || "cos".equals(key)
                || "tan".equals(key) || "log".equals(key)
                || "ln".equals(key) || "√".equals(key)
                || "x²".equals(key);
    }

    private void handleKey(String key) {
        try {
            switch (key) {
                case "C":
                    display.setText("0");
                    justCalculated = false;
                    status.setText("Cleared");
                    break;

                case "⌫":
                    backspace();
                    break;

                case "=":
                    calculate();
                    break;

                case "Hist":
                    showHistory();
                    break;

                case "Stats":
                    showAnalytics();
                    break;

                case "Help":
                    showHelp();
                    break;

                case "sin":
                case "cos":
                case "tan":
                case "log":
                case "ln":
                    insertFunction(key + "(");
                    break;

                case "√":
                    insertFunction("sqrt(");
                    break;

                case "x²":
                    if (!"0".equals(display.getText().trim())) {
                        display.setText(
                                "(" + display.getText() + ")^2");
                    }
                    justCalculated = false;
                    break;

                case "%":
                    if (!"0".equals(display.getText().trim())) {
                        display.setText(
                                "(" + display.getText() + ")/100");
                    }
                    justCalculated = false;
                    break;

                case "÷":
                    append(" / ");
                    break;

                case "×":
                    append(" * ");
                    break;

                case "−":
                    append(" - ");
                    break;

                default:
                    append(key);
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void insertFunction(String function) {
        String current = display.getText().trim();

        if ("0".equals(current) || justCalculated) {
            display.setText(function);
        } else {
            display.setText(current + function);
        }

        display.setCaretPosition(display.getText().length());
        justCalculated = false;
    }

    private void append(String value) {
        String current = display.getText();

        if (justCalculated && value.matches("[0-9.]")) {
            current = "";
        }

        if ("0".equals(current) && value.matches("[0-9.]")) {
            current = "";
        }

        display.setText(current + value);
        display.setCaretPosition(display.getText().length());
        justCalculated = false;
    }

    private void backspace() {
        String current = display.getText();

        if (current.length() <= 1) {
            display.setText("0");
        } else {
            display.setText(
                    current.substring(0, current.length() - 1));
        }

        justCalculated = false;
    }

    private void calculate() {
        String expression = display.getText().trim();

        if (expression.isEmpty()) {
            return;
        }

        try {
            double result = engine.evaluate(expression, degrees);

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new IllegalArgumentException(
                        "Result is not a finite number.");
            }

            String formatted = formatResult(result);
            display.setText(formatted);
            justCalculated = true;
            status.setText("Calculated successfully");

            try {
                historyRepository.save(expression, result);
                status.setText("Calculated • Saved to MySQL history");
            } catch (SQLException dbError) {
                status.setText(
                        "Calculated • MySQL save failed (check connection)");

                JOptionPane.showMessageDialog(
                        this,
                        "The answer was calculated, but it could not "
                        + "be saved to MySQL.\n\n"
                        + dbError.getMessage()
                        + "\n\nCheck the database settings and ensure "
                        + "MySQL is running.",
                        "Database warning",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            showError(ex.getMessage() == null
                    ? "Invalid expression." : ex.getMessage());
        }
    }

    private String formatResult(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-10
                && Math.abs(value) < 1e15) {
            return String.valueOf((long) Math.rint(value));
        }

        DecimalFormat df = new DecimalFormat("0.##########");
        return df.format(value);
    }

    private void showHistory() {
        try {
            List<HistoryEntry> entries = historyRepository.getAll();

            String[] columns = {
                "ID", "Expression", "Result", "Created At"
            };

            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };

            for (HistoryEntry entry : entries) {
                model.addRow(new Object[]{
                    entry.id,
                    entry.expression,
                    formatResult(entry.result),
                    entry.createdAt
                });
            }

            JTable table = new JTable(model);
            table.setRowHeight(25);
            table.setSelectionMode(
                    ListSelectionModel.SINGLE_SELECTION);
            table.setBackground(PANEL);
            table.setForeground(TEXT);
            table.setGridColor(new Color(60, 64, 80));
            table.getTableHeader().setBackground(BUTTON);
            table.getTableHeader().setForeground(TEXT);
            table.setAutoCreateRowSorter(true);

            JButton reuse = makeButton(
                    "Reuse Expression", ACCENT, Color.WHITE);
            JButton delete = makeButton(
                    "Delete Selected",
                    new Color(130, 55, 65), Color.WHITE);
            JButton refresh = makeButton("Refresh", BUTTON, TEXT);

            JPanel actions = new JPanel(
                    new FlowLayout(FlowLayout.RIGHT));
            actions.setBackground(BG);
            actions.add(reuse);
            actions.add(delete);
            actions.add(refresh);

            JDialog dialog = new JDialog(
                    this, "Calculation History", true);
            dialog.setLayout(new BorderLayout(8, 8));
            dialog.getContentPane().setBackground(BG);
            dialog.add(new JScrollPane(table), BorderLayout.CENTER);
            dialog.add(actions, BorderLayout.SOUTH);
            dialog.setSize(760, 380);
            dialog.setLocationRelativeTo(this);

            reuse.addActionListener(e -> {
                int row = table.getSelectedRow();

                if (row < 0) {
                    JOptionPane.showMessageDialog(
                            dialog, "Select a history row first.");
                    return;
                }

                int modelRow = table.convertRowIndexToModel(row);
                display.setText(
                        String.valueOf(model.getValueAt(modelRow, 1)));
                justCalculated = false;
                dialog.dispose();
                display.requestFocusInWindow();
            });

            delete.addActionListener(e -> {
                int row = table.getSelectedRow();

                if (row < 0) {
                    JOptionPane.showMessageDialog(
                            dialog, "Select a history row first.");
                    return;
                }

                int modelRow = table.convertRowIndexToModel(row);
                int id = Integer.parseInt(
                        String.valueOf(model.getValueAt(modelRow, 0)));

                int confirm = JOptionPane.showConfirmDialog(
                        dialog,
                        "Delete this calculation?",
                        "Confirm deletion",
                        JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        historyRepository.delete(id);
                        model.removeRow(modelRow);
                        status.setText("History record deleted");
                    } catch (SQLException ex) {
                        showError(
                                "Could not delete history: "
                                + ex.getMessage());
                    }
                }
            });

            refresh.addActionListener(e -> {
                dialog.dispose();
                showHistory();
            });

            dialog.setVisible(true);

        } catch (SQLException ex) {
            showError("Could not load history: " + ex.getMessage());
        }
    }

    private void showAnalytics() {
        try {
            Analytics data = historyRepository.getAnalytics();

            String message = "CALCPRO ANALYTICS\n\n"
                    + "Total saved calculations: " + data.total + "\n"
                    + "Average result: " + formatResult(data.average) + "\n"
                    + "Highest result: "
                    + (data.total == 0 ? "N/A" : formatResult(data.max))
                    + "\n"
                    + "Lowest result: "
                    + (data.total == 0 ? "N/A" : formatResult(data.min))
                    + "\n\nMost recent saved calculation:\n"
                    + (data.latest == null
                    ? "No history yet." : data.latest);

            JOptionPane.showMessageDialog(
                    this, message, "CalcPro Analytics",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            showError("Could not load analytics: " + ex.getMessage());
        }
    }

    private void showHelp() {
        String help = "CALCPRO QUICK GUIDE\n\n"
                + "• Use +, -, *, / and parentheses for arithmetic.\n"
                + "• Scientific functions: sin(x), cos(x), tan(x), "
                + "log(x), ln(x), sqrt(x).\n"
                + "• Use ^ for powers, for example 2^3.\n"
                + "• DEG/RAD switches angle mode for trigonometry.\n"
                + "• Press Enter to calculate and Escape to clear.\n"
                + "• Hist opens saved calculations; Stats shows analytics.\n\n"
                + "Examples:\n5 + 3 * 2\nsqrt(25)\nsin(30)\n2^8";

        JOptionPane.showMessageDialog(
                this, help, "Help", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        status.setText("Check expression or database");

        JOptionPane.showMessageDialog(
                this, message, "CalcPro", JOptionPane.ERROR_MESSAGE);
    }

    private void installKeyboardShortcuts() {
        display.addActionListener(e -> calculate());

        display.getInputMap().put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear");

        display.getActionMap().put("clear", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                display.setText("0");
                justCalculated = false;
                status.setText("Cleared");
            }
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(CalcPro::new);
    }

    // ========== SCIENTIFIC CALCULATOR ENGINE ==========

    static class CalculatorEngine {
        private String input;
        private int position;
        private boolean degrees;

        double evaluate(String expression, boolean degreesMode) {
            input = expression.replace('×', '*')
                    .replace('÷', '/')
                    .replace('−', '-');

            position = 0;
            degrees = degreesMode;

            double value = parseExpression();
            skipSpaces();

            if (position < input.length()) {
                throw new IllegalArgumentException(
                        "Unexpected character: " + input.charAt(position));
            }

            return value;
        }

        private double parseExpression() {
            double value = parseTerm();

            while (true) {
                skipSpaces();

                if (match('+')) {
                    value += parseTerm();
                } else if (match('-')) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parseUnary();

            while (true) {
                skipSpaces();

                if (match('*')) {
                    value *= parseUnary();
                } else if (match('/')) {
                    double divisor = parseUnary();

                    if (Math.abs(divisor) < 1e-15) {
                        throw new IllegalArgumentException(
                                "Cannot divide by zero.");
                    }

                    value /= divisor;
                } else {
                    return value;
                }
            }
        }

        private double parseUnary() {
            skipSpaces();

            if (match('+')) {
                return parseUnary();
            }

            if (match('-')) {
                return -parseUnary();
            }

            return parsePower();
        }

        private double parsePower() {
            double base = parsePrimary();
            skipSpaces();

            if (match('^')) {
                double exponent = parseUnary();
                return Math.pow(base, exponent);
            }

            return base;
        }

        private double parsePrimary() {
            skipSpaces();

            if (match('(')) {
                double value = parseExpression();
                skipSpaces();

                if (!match(')')) {
                    throw new IllegalArgumentException(
                            "Missing closing parenthesis.");
                }

                return value;
            }

            if (position >= input.length()) {
                throw new IllegalArgumentException(
                        "Expression is incomplete.");
            }

            char c = input.charAt(position);

            if (Character.isDigit(c) || c == '.') {
                return parseNumber();
            }

            if (Character.isLetter(c)) {
                String name = parseIdentifier().toLowerCase();

                if ("pi".equals(name)) {
                    return Math.PI;
                }

                if ("e".equals(name)) {
                    return Math.E;
                }

                skipSpaces();

                if (!match('(')) {
                    throw new IllegalArgumentException(
                            "Use " + name + "(value).");
                }

                double argument = parseExpression();
                skipSpaces();

                if (!match(')')) {
                    throw new IllegalArgumentException(
                            "Missing ')' after " + name + ".");
                }

                return applyFunction(name, argument);
            }

            throw new IllegalArgumentException(
                    "Unexpected character: " + c);
        }

        private double applyFunction(String name, double x) {
            switch (name) {
                case "sin":
                    return Math.sin(
                            degrees ? Math.toRadians(x) : x);

                case "cos":
                    return Math.cos(
                            degrees ? Math.toRadians(x) : x);

                case "tan":
                    double angle = degrees ? Math.toRadians(x) : x;

                    if (Math.abs(Math.cos(angle)) < 1e-12) {
                        throw new IllegalArgumentException(
                                "tan is undefined at this angle.");
                    }

                    return Math.tan(angle);

                case "sqrt":
                    if (x < 0) {
                        throw new IllegalArgumentException(
                                "Square root of a negative number "
                                + "is not real.");
                    }
                    return Math.sqrt(x);

                case "log":
                    if (x <= 0) {
                        throw new IllegalArgumentException(
                                "log requires a positive number.");
                    }
                    return Math.log10(x);

                case "ln":
                    if (x <= 0) {
                        throw new IllegalArgumentException(
                                "ln requires a positive number.");
                    }
                    return Math.log(x);

                case "abs":
                    return Math.abs(x);

                case "floor":
                    return Math.floor(x);

                case "ceil":
                    return Math.ceil(x);

                default:
                    throw new IllegalArgumentException(
                            "Unknown function: " + name);
            }
        }

        private double parseNumber() {
            int start = position;
            boolean dot = false;

            while (position < input.length()) {
                char c = input.charAt(position);

                if (Character.isDigit(c)) {
                    position++;
                } else if (c == '.' && !dot) {
                    dot = true;
                    position++;
                } else {
                    break;
                }
            }

            try {
                return Double.parseDouble(
                        input.substring(start, position));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid number.");
            }
        }

        private String parseIdentifier() {
            int start = position;

            while (position < input.length()
                    && Character.isLetter(input.charAt(position))) {
                position++;
            }

            return input.substring(start, position);
        }

        private void skipSpaces() {
            while (position < input.length()
                    && Character.isWhitespace(input.charAt(position))) {
                position++;
            }
        }

        private boolean match(char expected) {
            if (position < input.length()
                    && input.charAt(position) == expected) {
                position++;
                return true;
            }

            return false;
        }
    }

    // ========== MYSQL DATABASE AND HISTORY ==========

    static class HistoryRepository {
        private static final String URL =
                "jdbc:mysql://localhost:3306/calcpro";
        private static final String USER = "root";

        // Change this to your actual MySQL password.
        private static final String PASSWORD = "System";

        private Connection connect() throws SQLException {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        }

        void save(String expression, double result)
                throws SQLException {
            String sql =
                    "INSERT INTO history(expression, result) VALUES (?, ?)";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, expression);
                ps.setDouble(2, result);
                ps.executeUpdate();
            }
        }

        List<HistoryEntry> getAll() throws SQLException {
            List<HistoryEntry> list = new ArrayList<>();

            String sql = "SELECT id, expression, result, created_at "
                    + "FROM history ORDER BY id DESC";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(new HistoryEntry(
                            rs.getInt("id"),
                            rs.getString("expression"),
                            rs.getDouble("result"),
                            rs.getTimestamp("created_at").toString()
                    ));
                }
            }

            return list;
        }

        void delete(int id) throws SQLException {
            String sql = "DELETE FROM history WHERE id = ?";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }

        Analytics getAnalytics() throws SQLException {
            String sql = "SELECT COUNT(*) AS total, "
                    + "AVG(result) AS avg_result, "
                    + "MAX(result) AS max_result, "
                    + "MIN(result) AS min_result FROM history";

            Analytics a = new Analytics();

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    a.total = rs.getInt("total");
                    a.average = rs.getDouble("avg_result");
                    a.max = rs.getDouble("max_result");
                    a.min = rs.getDouble("min_result");
                }
            }

            List<HistoryEntry> recent = getAll();

            if (!recent.isEmpty()) {
                HistoryEntry h = recent.get(0);
                a.latest = h.expression + " = " + h.result
                        + " (" + h.createdAt + ")";
            }

            return a;
        }
    }

    static class HistoryEntry {
        final int id;
        final String expression;
        final double result;
        final String createdAt;

        HistoryEntry(int id, String expression,
                     double result, String createdAt) {
            this.id = id;
            this.expression = expression;
            this.result = result;
            this.createdAt = createdAt;
        }
    }

    static class Analytics {
        int total;
        double average;
        double max;
        double min;
        String latest;
    }
}
