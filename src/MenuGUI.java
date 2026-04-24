import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

public class MenuGUI extends JFrame {
    private static final Color APP_BACKGROUND = new Color(241, 245, 249);
    private static final Color SURFACE_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(15, 118, 110);
    private static final Color PRIMARY_DARK = new Color(17, 94, 89);
    private static final Color TEXT_COLOR = new Color(15, 23, 42);
    private static final Color MUTED_TEXT = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final Color TABLE_HEADER = new Color(226, 232, 240);
    private static final Color INCOME_COLOR = new Color(22, 163, 74);
    private static final Color EXPENSE_COLOR = new Color(220, 38, 38);

    private final FinanceService financeService;
    private final JTextArea welcomeArea;
    private final JTextField amountField;
    private final JTextField categoryField;
    private final JComboBox<String> transactionTypeDropdown;
    private final DefaultTableModel transactionTableModel;
    private final JTable transactionTable;
    private final JLabel totalIncomeValueLabel;
    private final JLabel totalExpenseValueLabel;
    private final JLabel balanceValueLabel;
    private final JLabel recordCountValueLabel;

    public MenuGUI() {
        this.financeService = new FinanceService();
        this.welcomeArea = new JTextArea();
        this.amountField = new JTextField();
        this.categoryField = new JTextField();
        this.transactionTypeDropdown = new JComboBox<>(new String[]{"Income", "Expense"});
        this.totalIncomeValueLabel = new JLabel("0.00");
        this.totalExpenseValueLabel = new JLabel("0.00");
        this.balanceValueLabel = new JLabel("0.00");
        this.recordCountValueLabel = new JLabel("0");
        this.transactionTableModel = new DefaultTableModel(
                new Object[]{"ID", "Type", "Category", "Amount", "Note", "Date"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.transactionTable = new JTable(transactionTableModel);

        setTitle("Personal Finance Tracker");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(APP_BACKGROUND);

        createMenuBar();
        add(createHeader(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        refreshTransactionTable();
    }

    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(18, 18, 0, 18));
        headerPanel.setBackground(APP_BACKGROUND);

        JLabel titleLabel = new JLabel("Personal Finance Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel(
                "A simple desktop dashboard to add entries fast and review your money flow live."
        );
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(MUTED_TEXT);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(APP_BACKGROUND);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitleLabel);

        JLabel badgeLabel = new JLabel("SQLite Connected Design");
        badgeLabel.setOpaque(true);
        badgeLabel.setBackground(new Color(204, 251, 241));
        badgeLabel.setForeground(PRIMARY_DARK);
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        badgeLabel.setBorder(new EmptyBorder(8, 12, 8, 12));

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(badgeLabel, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(new EmptyBorder(12, 18, 18, 18));
        centerPanel.setBackground(APP_BACKGROUND);

        JPanel leftPanel = new JPanel(new BorderLayout(12, 12));
        leftPanel.setBackground(APP_BACKGROUND);
        leftPanel.add(createEntryAndActionsPanel(), BorderLayout.NORTH);
        leftPanel.add(createWelcomePanel(), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, createTransactionDetailsPanel());
        splitPane.setResizeWeight(0.38);
        splitPane.setDividerLocation(360);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setBackground(APP_BACKGROUND);

        centerPanel.add(splitPane, BorderLayout.CENTER);
        return centerPanel;
    }

    private JPanel createEntryAndActionsPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout(12, 12));
        wrapperPanel.setBackground(APP_BACKGROUND);
        wrapperPanel.add(createEntryPanel(), BorderLayout.NORTH);
        wrapperPanel.add(createButtonPanel(), BorderLayout.CENTER);
        return wrapperPanel;
    }

    private JPanel createEntryPanel() {
        JPanel entryPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        entryPanel.setBorder(createPanelBorder("Add Transaction"));
        entryPanel.setBackground(SURFACE_COLOR);

        JLabel amountLabel = new JLabel("Amount");
        JLabel categoryLabel = new JLabel("Category");
        JLabel typeLabel = new JLabel("Type");
        JLabel actionLabel = new JLabel("Action");

        styleLabel(amountLabel);
        styleLabel(categoryLabel);
        styleLabel(typeLabel);
        styleLabel(actionLabel);
        styleInputField(amountField, "Enter amount");
        styleInputField(categoryField, "Enter category");
        styleComboBox(transactionTypeDropdown);

        JButton addButton = createPrimaryButton("Add");
        addButton.addActionListener(event -> addTransactionFromFields());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(addButton);

        entryPanel.add(amountLabel);
        entryPanel.add(amountField);
        entryPanel.add(categoryLabel);
        entryPanel.add(categoryField);
        entryPanel.add(typeLabel);
        entryPanel.add(transactionTypeDropdown);
        entryPanel.add(actionLabel);
        entryPanel.add(actionPanel);

        return entryPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 12, 12));
        buttonPanel.setBorder(createPanelBorder("Services"));
        buttonPanel.setBackground(SURFACE_COLOR);

        JButton addIncomeButton = createPrimaryButton("Add Income");
        JButton addExpenseButton = createPrimaryButton("Add Expense");
        JButton refreshButton = createPrimaryButton("Refresh Transactions");
        JButton viewSummaryButton = createPrimaryButton("View Summary");
        JButton deleteTransactionButton = createPrimaryButton("Delete Transaction");
        JButton exitButton = createSecondaryButton("Exit");

        addIncomeButton.addActionListener(event -> openTransactionForm("Income"));
        addExpenseButton.addActionListener(event -> openTransactionForm("Expense"));
        refreshButton.addActionListener(event -> refreshTransactionTable());
        viewSummaryButton.addActionListener(event -> showSummaryDialog());
        deleteTransactionButton.addActionListener(event -> deleteTransaction());
        exitButton.addActionListener(event -> dispose());

        buttonPanel.add(addIncomeButton);
        buttonPanel.add(addExpenseButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(viewSummaryButton);
        buttonPanel.add(deleteTransactionButton);
        buttonPanel.add(exitButton);

        return buttonPanel;
    }

    private JScrollPane createWelcomePanel() {
        welcomeArea.setEditable(false);
        welcomeArea.setLineWrap(true);
        welcomeArea.setWrapStyleWord(true);
        welcomeArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        welcomeArea.setForeground(TEXT_COLOR);
        welcomeArea.setBackground(SURFACE_COLOR);
        welcomeArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        welcomeArea.setText("""
                Welcome to the Personal Finance Tracker dashboard.

                Quick workflow:
                1. Enter amount and category on the left.
                2. Choose Income or Expense from the dropdown.
                3. Click Add to save the transaction instantly.
                4. Review the latest records on the right.
                5. Use the service buttons for refresh, summary, and delete.

                The summary cards above the table update automatically when records change.
                """);

        JScrollPane scrollPane = new JScrollPane(welcomeArea);
        scrollPane.setBorder(createPanelBorder("How To Use"));
        scrollPane.getViewport().setBackground(SURFACE_COLOR);
        return scrollPane;
    }

    private JPanel createTransactionDetailsPanel() {
        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.setBorder(createPanelBorder("Transaction Details"));
        detailsPanel.setBackground(SURFACE_COLOR);

        JLabel tableTitle = new JLabel("Saved Transactions", SwingConstants.LEFT);
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableTitle.setForeground(TEXT_COLOR);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(SURFACE_COLOR);
        topPanel.add(tableTitle, BorderLayout.NORTH);
        topPanel.add(createSummaryPanel(), BorderLayout.CENTER);

        styleTable();
        transactionTable.setRowHeight(24);
        JScrollPane tableScrollPane = new JScrollPane(transactionTable);
        tableScrollPane.setPreferredSize(new Dimension(650, 420));
        tableScrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        detailsPanel.add(topPanel, BorderLayout.NORTH);
        detailsPanel.add(tableScrollPane, BorderLayout.CENTER);
        return detailsPanel;
    }

    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        summaryPanel.setBackground(SURFACE_COLOR);
        summaryPanel.add(createSummaryCard("Income", totalIncomeValueLabel, new Color(220, 252, 231), INCOME_COLOR));
        summaryPanel.add(createSummaryCard("Expense", totalExpenseValueLabel, new Color(254, 226, 226), EXPENSE_COLOR));
        summaryPanel.add(createSummaryCard("Balance", balanceValueLabel, new Color(224, 231, 255), new Color(79, 70, 229)));
        summaryPanel.add(createSummaryCard("Records", recordCountValueLabel, new Color(254, 249, 195), new Color(161, 98, 7)));
        return summaryPanel;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color background, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(background);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(accent);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valueLabel.setForeground(TEXT_COLOR);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        return card;
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorder(new EmptyBorder(6, 8, 6, 8));

        JMenu transactionMenu = new JMenu("Transactions");
        JMenu reportMenu = new JMenu("Reports");
        JMenu fileMenu = new JMenu("File");

        JMenuItem addIncomeItem = new JMenuItem("Add Income");
        JMenuItem addExpenseItem = new JMenuItem("Add Expense");
        JMenuItem viewTransactionsItem = new JMenuItem("View Transactions");
        JMenuItem deleteTransactionItem = new JMenuItem("Delete Transaction");
        JMenuItem summaryItem = new JMenuItem("View Summary");
        JMenuItem exitItem = new JMenuItem("Exit");

        addIncomeItem.addActionListener(event -> openTransactionForm("Income"));
        addExpenseItem.addActionListener(event -> openTransactionForm("Expense"));
        viewTransactionsItem.addActionListener(event -> showTransactionsTable());
        deleteTransactionItem.addActionListener(event -> deleteTransaction());
        summaryItem.addActionListener(event -> showSummaryDialog());
        exitItem.addActionListener(event -> dispose());

        transactionMenu.add(addIncomeItem);
        transactionMenu.add(addExpenseItem);
        transactionMenu.add(viewTransactionsItem);
        transactionMenu.add(deleteTransactionItem);
        reportMenu.add(summaryItem);
        fileMenu.add(exitItem);

        menuBar.add(transactionMenu);
        menuBar.add(reportMenu);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setBackground(new Color(71, 85, 105));
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        return button;
    }

    private void addTransactionFromFields() {
        try {
            String category = categoryField.getText().trim();
            String amountInput = amountField.getText().trim();
            String type = (String) transactionTypeDropdown.getSelectedItem();

            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a category.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (amountInput.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an amount.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            double amount = Double.parseDouble(amountInput);
            if (amount < 0) {
                JOptionPane.showMessageDialog(this, "Amount must be zero or greater.", "Invalid Amount",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            financeService.addTransaction(type, category, amount, "", LocalDate.now());
            clearEntryFields();
            refreshTransactionTable();
            JOptionPane.showMessageDialog(this, type + " added successfully.");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for amount.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void clearEntryFields() {
        amountField.setText("");
        categoryField.setText("");
        transactionTypeDropdown.setSelectedIndex(0);
    }

    private void openTransactionForm(String type) {
        try {
            String category = JOptionPane.showInputDialog(this, "Enter category for " + type + ":");
            if (category == null || category.trim().isEmpty()) {
                return;
            }

            String amountInput = JOptionPane.showInputDialog(this, "Enter amount:");
            if (amountInput == null || amountInput.trim().isEmpty()) {
                return;
            }

            double amount = Double.parseDouble(amountInput.trim());
            if (amount < 0) {
                JOptionPane.showMessageDialog(this, "Amount must be zero or greater.", "Invalid Amount",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String note = JOptionPane.showInputDialog(this, "Enter note (optional):");
            if (note == null) {
                note = "";
            }

            String dateInput = JOptionPane.showInputDialog(
                    this,
                    "Enter transaction date in yyyy-mm-dd format:",
                    LocalDate.now().toString()
            );
            if (dateInput == null || dateInput.trim().isEmpty()) {
                return;
            }

            LocalDate date = LocalDate.parse(dateInput.trim());
            financeService.addTransaction(type, category.trim(), amount, note.trim(), date);
            refreshTransactionTable();
            JOptionPane.showMessageDialog(this, type + " saved successfully.");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for amount.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (java.time.format.DateTimeParseException exception) {
            JOptionPane.showMessageDialog(this, "Please use yyyy-mm-dd for the date.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void showTransactionsTable() {
        try {
            List<TransactionRecord> transactions = financeService.getAllTransactions();
            transactionTableModel.setRowCount(0);

            for (TransactionRecord transaction : transactions) {
                transactionTableModel.addRow(new Object[]{
                        transaction.getId(),
                        transaction.getType(),
                        transaction.getCategory(),
                        String.format("%.2f", transaction.getAmount()),
                        transaction.getNote(),
                        transaction.getDate()
                });
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Transactions on the right side have been refreshed.",
                    "Transactions Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void showSummaryDialog() {
        try {
            FinancialSummary summary = financeService.getSummary();
            String message = String.format(
                    "Total Income: %.2f%nTotal Expense: %.2f%nCurrent Balance: %.2f",
                    summary.getTotalIncome(),
                    summary.getTotalExpense(),
                    summary.getBalance()
            );

            JOptionPane.showMessageDialog(this, message, "Financial Summary", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void deleteTransaction() {
        try {
            String input = JOptionPane.showInputDialog(this, "Enter transaction ID to delete:");
            if (input == null || input.trim().isEmpty()) {
                return;
            }

            int id = Integer.parseInt(input.trim());
            boolean deleted = financeService.deleteTransactionById(id);

            if (deleted) {
                refreshTransactionTable();
                JOptionPane.showMessageDialog(this, "Transaction deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "No transaction found for ID " + id + ".", "Not Found",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Transaction ID must be a valid number.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void refreshTransactionTable() {
        try {
            List<TransactionRecord> transactions = financeService.getAllTransactions();
            transactionTableModel.setRowCount(0);

            for (TransactionRecord transaction : transactions) {
                transactionTableModel.addRow(new Object[]{
                        transaction.getId(),
                        transaction.getType(),
                        transaction.getCategory(),
                        String.format("%.2f", transaction.getAmount()),
                        transaction.getNote(),
                        transaction.getDate()
                });
            }

            updateSummaryCards(transactions);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void updateSummaryCards(List<TransactionRecord> transactions) throws SQLException {
        FinancialSummary summary = financeService.getSummary();
        totalIncomeValueLabel.setText(String.format("%.2f", summary.getTotalIncome()));
        totalExpenseValueLabel.setText(String.format("%.2f", summary.getTotalExpense()));
        balanceValueLabel.setText(String.format("%.2f", summary.getBalance()));
        recordCountValueLabel.setText(String.valueOf(transactions.size()));
    }

    private void showDatabaseError(SQLException exception) {
        JOptionPane.showMessageDialog(
                this,
                exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private javax.swing.border.Border createPanelBorder(String title) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(12, 12, 12, 12),
                        title
                )
        );
    }

    private void styleInputField(JTextField textField, String tooltip) {
        textField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textField.setForeground(TEXT_COLOR);
        textField.setBackground(new Color(248, 250, 252));
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        textField.setToolTipText(tooltip);
    }

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setBackground(new Color(248, 250, 252));
        comboBox.setBorder(new LineBorder(BORDER_COLOR, 1, true));
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(MUTED_TEXT);
    }

    private void styleTable() {
        transactionTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        transactionTable.setForeground(TEXT_COLOR);
        transactionTable.setBackground(Color.WHITE);
        transactionTable.setSelectionBackground(new Color(204, 251, 241));
        transactionTable.setSelectionForeground(TEXT_COLOR);
        transactionTable.setGridColor(new Color(226, 232, 240));
        transactionTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        transactionTable.getTableHeader().setBackground(TABLE_HEADER);
        transactionTable.getTableHeader().setForeground(TEXT_COLOR);
        transactionTable.setFillsViewportHeight(true);
    }
}
