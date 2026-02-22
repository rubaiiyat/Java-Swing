import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ModernBankUI {

    private static double balance = 50000.0;
    private static JLabel balanceLabel;
    private static DefaultListModel<String> transactionModel;
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);   // Material Blue
    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);    // Green
    private static final Color DANGER_COLOR = new Color(211, 47, 47);     // Red
    private static final Color BG_COLOR = new Color(245, 247, 250);       // Light gray background

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                // Smooth fonts
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            JFrame frame = new JFrame("Rubaiyat Digital Bank");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1280, 760);
            frame.setLocationRelativeTo(null);
            frame.getContentPane().setBackground(BG_COLOR);
            frame.setLayout(new BorderLayout());

            // Navbar
            frame.add(createNavbar(), BorderLayout.NORTH);

            // Main content with sidebar and right area
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            splitPane.setDividerLocation(300);
            splitPane.setBorder(null);
            splitPane.setBackground(BG_COLOR);

            // Left: Transactions
            splitPane.setLeftComponent(createTransactionSidebar());

            // Right: Balance + Transfer
            JPanel rightPanel = new JPanel(new GridBagLayout());
            rightPanel.setBackground(BG_COLOR);
            rightPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 0.6;
            rightPanel.add(createBalanceCard(), gbc);
            gbc.weighty = 0.4;
            gbc.insets = new Insets(20, 0, 0, 0);
            rightPanel.add(createTransferPanel(), gbc);

            splitPane.setRightComponent(rightPanel);
            frame.add(splitPane, BorderLayout.CENTER);

            frame.setVisible(true);
        });
    }

    // ================= NAVBAR =================
    private static JPanel createNavbar() {
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setPreferredSize(new Dimension(0, 80));
        navbar.setBackground(Color.WHITE);
        navbar.setBorder(new EmptyBorder(0, 30, 0, 30));

        JLabel logo = new JLabel("Rubaiyat Digital Bank");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(PRIMARY_COLOR);

        JLabel userLabel = new JLabel("Welcome, Rubaiyat");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        userLabel.setForeground(Color.DARK_GRAY);

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightNav.setOpaque(false);
        rightNav.add(userLabel);

        navbar.add(logo, BorderLayout.WEST);
        navbar.add(rightNav, BorderLayout.EAST);

        navbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        return navbar;
    }

    // ================= TRANSACTION SIDEBAR =================
    private static JPanel createTransactionSidebar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel title = new JLabel("Recent Transactions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(PRIMARY_COLOR);
        title.setBorder(new EmptyBorder(0, 5, 15, 5));

        transactionModel = new DefaultListModel<>();
        JList<String> list = new JList<>(transactionModel);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        list.setBackground(Color.WHITE);
        list.setSelectionBackground(new Color(230, 240, 255));
        list.setCellRenderer(new TransactionListRenderer());

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        // Initial transaction without sign
        addTransaction("Welcome bonus 500.00 Tk. added to your account");

        return panel;
    }

    private static class TransactionListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(12, 15, 12, 15));
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            label.setBackground(isSelected ? new Color(230, 240, 255) : Color.WHITE);
            label.setOpaque(true);
            label.setForeground(Color.DARK_GRAY); // All text in same color
            return label;
        }
    }

    // ================= BALANCE CARD =================
    private static JPanel createBalanceCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, getWidth(), getHeight(), new Color(15, 85, 160));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Total Balance");
        title.setForeground(new Color(255, 255, 255, 220));
        title.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        balanceLabel = new JLabel(String.format("%,.2f Tk.", balance));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        balanceLabel.setForeground(Color.WHITE);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton depositBtn = createModernButton("Deposit", SUCCESS_COLOR);
        JButton withdrawBtn = createModernButton("Withdraw", DANGER_COLOR);

        depositBtn.addActionListener(e -> handleDeposit());
        withdrawBtn.addActionListener(e -> handleWithdraw());

        actions.add(depositBtn);
        actions.add(withdrawBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(balanceLabel, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    // ================= TRANSFER PANEL =================
    private static JPanel createTransferPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(new RoundedBorder(15, Color.WHITE),
                new EmptyBorder(25, 25, 25, 25)));

        JLabel title = new JLabel("Quick Transfer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(PRIMARY_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField accountField = new JTextField(15);
        accountField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Account Number", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.PLAIN, 12), Color.GRAY));
        accountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTextField amountField = new JTextField(15);
        amountField.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Amount (Tk.)", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.PLAIN, 12), Color.GRAY));
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton transferBtn = createModernButton("Send Money", PRIMARY_COLOR);
        transferBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        transferBtn.addActionListener(e -> handleTransfer(accountField, amountField));

        panel.add(title);
        panel.add(Box.createVerticalStrut(20));
        panel.add(accountField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(amountField);
        panel.add(Box.createVerticalStrut(25));
        panel.add(transferBtn);

        return panel;
    }

    // ================= MODERN BUTTON =================
    private static JButton createModernButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setMaximumSize(new Dimension(200, 45));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg.darker());
                btn.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
                btn.repaint();
            }
        });
        return btn;
    }

    // ================= HANDLERS =================
    private static void handleTransfer(JTextField accountField, JTextField amountField) {
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            String acc = accountField.getText().trim();

            if (acc.isEmpty() || amt <= 0 || balance < amt) {
                JOptionPane.showMessageDialog(null, "Insufficient balance or invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            balance -= amt;
            String shortAcc = acc.length() > 8 ? acc.substring(0, 8) + "…" : acc;
            updateBalance(String.format("Transferred %.2f Tk. to account %s", amt, shortAcc));

            amountField.setText("");
            accountField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Please enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void handleDeposit() {
        String input = JOptionPane.showInputDialog("Enter deposit amount:");
        if (input == null) return;

        try {
            double amt = Double.parseDouble(input);
            if (amt <= 0) throw new NumberFormatException();

            balance += amt;
            updateBalance(String.format("Deposited %.2f Tk. into your account", amt));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void handleWithdraw() {
        String input = JOptionPane.showInputDialog("Enter withdrawal amount:");
        if (input == null) return;

        try {
            double amt = Double.parseDouble(input);
            if (amt <= 0 || balance < amt) {
                JOptionPane.showMessageDialog(null, "Insufficient balance or invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            balance -= amt;
            updateBalance(String.format("Withdrew %.2f Tk. from your account", amt));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void updateBalance(String message) {
        balanceLabel.setText(String.format("%,.2f Tk.", balance));
        addTransaction(message);
    }

    private static void addTransaction(String desc) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"));
        transactionModel.add(0, time + "   " + desc);
    }

    // ================= CUSTOM ROUNDED BORDER =================
    static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius, radius, radius, radius);
        }
    }
}