package util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Central modern theme for the whole application.
 *
 * Palette: deep indigo/violet primary, warm amber accent, soft lavender-grey
 * background, white cards. Every form styles its components through the
 * helpers here so the look stays consistent everywhere.
 */
public class UITheme {

    // ---- COLOUR PALETTE ----
    public static final Color PRIMARY = new Color(67, 56, 202);       // indigo-700
    public static final Color PRIMARY_DARK = new Color(49, 46, 129);  // indigo-900
    public static final Color ACCENT = new Color(124, 58, 237);       // violet-600
    public static final Color ACCENT_HOVER = new Color(109, 40, 217); // violet-700
    public static final Color WARM = new Color(245, 158, 11);         // amber-500
    public static final Color WARM_HOVER = new Color(217, 119, 6);    // amber-600
    public static final Color DANGER = new Color(220, 38, 38);        // red-600
    public static final Color DANGER_HOVER = new Color(185, 28, 28);  // red-700
    public static final Color SUCCESS = new Color(22, 163, 74);       // green-600
    public static final Color BACKGROUND = new Color(243, 244, 250);  // soft lavender grey
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color TEXT_DARK = new Color(30, 27, 55);
    public static final Color TEXT_MUTED = new Color(100, 100, 125);
    public static final Color BORDER = new Color(221, 220, 240);
    public static final Color ROW_ALT = new Color(245, 243, 255);     // violet-50
    public static final Color ROW_OVERDUE = new Color(254, 226, 226); // red-100
    public static final Color SELECTION = new Color(224, 231, 255);   // indigo-100

    // ---- FONTS (modern sans with fallbacks) ----
    private static String pickFont() {
        String[] preferred = {"Segoe UI", "Inter", "Roboto", "Helvetica Neue", "SansSerif"};
        java.util.Set<String> available = new java.util.HashSet<>(
                java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames()));
        for (String name : preferred) {
            if (available.contains(name)) return name;
        }
        return "SansSerif";
    }

    private static final String FONT_NAME = pickFont();
    public static final Font FONT_TITLE = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_LABEL = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font FONT_LABEL_BOLD = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_BUTTON = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_TABLE = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_CARD_VALUE = new Font(FONT_NAME, Font.BOLD, 30);
    public static final Font FONT_CARD_TITLE = new Font(FONT_NAME, Font.BOLD, 12);

    // ---- BUTTONS ----

    /** Rounded, filled button with hover feedback. */
    private static void styleFilledButton(JButton button, Color base, Color hover) {
        button.setFont(FONT_BUTTON);
        button.setBackground(base);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 20, 9, 20));
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 14, 14);
                g2.dispose();
                super.paint(g, c);
            }
        });
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(base); }
        });
    }

    public static void styleButton(JButton button) {
        styleFilledButton(button, ACCENT, ACCENT_HOVER);
    }

    public static void styleWarmButton(JButton button) {
        styleFilledButton(button, WARM, WARM_HOVER);
    }

    public static void styleDangerButton(JButton button) {
        styleFilledButton(button, DANGER, DANGER_HOVER);
    }

    /** Top navigation button: pill highlight on hover over the indigo bar. */
    public static void styleNavButton(JButton button) {
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 16, 16);
                g2.dispose();
                super.paint(g, c);
            }
        });
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(ACCENT); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(PRIMARY); }
        });
    }

    // ---- INPUTS ----

    private static Border roundedFieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_LABEL);
        field.setForeground(TEXT_DARK);
        field.setBackground(CARD_WHITE);
        field.setCaretColor(ACCENT);
        field.setBorder(roundedFieldBorder());
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_LABEL);
        area.setForeground(TEXT_DARK);
        area.setBackground(CARD_WHITE);
        area.setCaretColor(ACCENT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(7, 10, 7, 10));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_LABEL);
        combo.setForeground(TEXT_DARK);
        combo.setBackground(CARD_WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    public static void styleLabel(JLabel label) {
        label.setFont(FONT_LABEL_BOLD);
        label.setForeground(TEXT_DARK);
    }

    // ---- TABLES ----

    /**
     * Modern table: indigo header, striped rows, taller rows, sortable
     * columns (click a header). Overdue highlighting is applied separately
     * with {@link #highlightOverdueRows}.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_DARK);
        table.setRowHeight(32);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, stripedRenderer());
    }

    private static DefaultTableCellRenderer stripedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
    }

    /**
     * Paint rows soft red when the date in {@code dateColumn} is before today
     * and the status in {@code statusColumn} is not a finished state
     * (Completed / Cancelled / Fully Paid). Pass -1 for statusColumn to
     * highlight on date alone.
     */
    public static void highlightOverdueRows(JTable table, int dateColumn, int statusColumn) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    int modelRow = t.convertRowIndexToModel(row);
                    boolean overdue = false;
                    Object dateVal = t.getModel().getValueAt(modelRow, dateColumn);
                    LocalDate date = toLocalDate(dateVal);
                    if (date != null && date.isBefore(LocalDate.now())) {
                        overdue = true;
                        if (statusColumn >= 0) {
                            Object s = t.getModel().getValueAt(modelRow, statusColumn);
                            String status = s == null ? "" : s.toString();
                            if (status.equalsIgnoreCase("Completed")
                                    || status.equalsIgnoreCase("Cancelled")
                                    || status.equalsIgnoreCase("Fully Paid")) {
                                overdue = false;
                            }
                        }
                    }
                    c.setBackground(overdue ? ROW_OVERDUE
                            : (row % 2 == 0 ? CARD_WHITE : ROW_ALT));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Double.class, renderer);
    }

    private static LocalDate toLocalDate(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDate) return (LocalDate) value;
        if (value instanceof java.sql.Date) return ((java.sql.Date) value).toLocalDate();
        try {
            return LocalDate.parse(value.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    // ---- SEARCH ----

    /**
     * Wrap a table in a panel with a live search box on top: typing filters
     * rows across all columns instantly. Sorting still works via headers.
     */
    public static JPanel createSearchableTablePanel(JTable table, String placeholder) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(4, 16, 16, 16));

        JTextField searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText(placeholder);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(FONT_LABEL_BOLD);
        searchLabel.setForeground(PRIMARY);

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(BACKGROUND);
        searchBar.add(searchLabel, BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        panel.add(searchBar, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(CARD_WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void apply() {
                String text = searchField.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text)));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { apply(); }
            @Override public void removeUpdate(DocumentEvent e) { apply(); }
            @Override public void changedUpdate(DocumentEvent e) { apply(); }
        });
        return panel;
    }

    // ---- CARDS / PANELS ----

    /** White rounded card panel with a soft shadow, for dashboard stats. */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, 20, 20);
                g2.setColor(CARD_WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        return card;
    }

    /** Accent top-strip card used for dashboard statistics. */
    public static JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        strip.setPreferredSize(new Dimension(10, 5));
        strip.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(FONT_CARD_VALUE);
        valueLabel.setForeground(PRIMARY_DARK);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(FONT_CARD_TITLE);
        titleLabel.setForeground(TEXT_MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(strip);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(titleLabel);
        return card;
    }
}
