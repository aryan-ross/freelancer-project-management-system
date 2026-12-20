package ui;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportsForm extends JFrame {

    public ReportsForm() {
        setTitle("Reports & Summary");
        setSize(1020, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(util.UITheme.BACKGROUND);

        JLabel heading = new JLabel("Reports & Summary");
        heading.setFont(util.UITheme.FONT_TITLE);
        heading.setForeground(util.UITheme.PRIMARY_DARK);
        heading.setBorder(new EmptyBorder(18, 20, 6, 20));
        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(util.UITheme.FONT_BUTTON);
        tabs.setBackground(util.UITheme.BACKGROUND);
        tabs.addTab("Project Summary", buildProjectReport());
        tabs.addTab("Payment Summary", buildPaymentReport());
        tabs.addTab("Payments by Month", buildMonthlyPaymentReport());
        tabs.addTab("Freelancer Summary", buildFreelancerReport());

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(util.UITheme.BACKGROUND);
        body.setBorder(new EmptyBorder(8, 16, 16, 16));
        body.add(tabs, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        setVisible(true);
    }

    private JLabel makeSummaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(util.UITheme.FONT_BUTTON);
        label.setForeground(util.UITheme.PRIMARY_DARK);
        label.setBorder(new EmptyBorder(12, 14, 12, 14));
        label.setOpaque(true);
        label.setBackground(util.UITheme.CARD_WHITE);
        return label;
    }

    /** Summary strip on top, searchable/sortable table, CSV export button. */
    private JPanel reportPanel(String summary, JTable table, String csvName, String searchHint) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(util.UITheme.BACKGROUND);
        panel.add(makeSummaryLabel(summary), BorderLayout.NORTH);
        panel.add(util.UITheme.createSearchableTablePanel(table, searchHint), BorderLayout.CENTER);

        JButton exportBtn = new JButton("⬇ Export CSV");
        util.UITheme.styleWarmButton(exportBtn);
        exportBtn.addActionListener(e -> util.CsvExport.exportTable(this, table, csvName));
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setBackground(util.UITheme.BACKGROUND);
        footer.add(exportBtn);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildProjectReport() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Project Name", "Budget (₹)", "Status", "Deadline"}, 0);
        List<Project> projects = new ProjectDAO().getAllProjects();
        double totalBudget = 0;
        for (Project p : projects) {
            model.addRow(new Object[]{p.getProjectName(), p.getBudget(), p.getStatus(), p.getDeadline()});
            totalBudget += p.getBudget();
        }
        JTable table = new JTable(model);
        util.UITheme.styleTable(table);
        util.UITheme.highlightOverdueRows(table, 3, 2); // deadline + status

        long active = projects.stream().filter(p -> "Active".equalsIgnoreCase(p.getStatus())).count();
        long completed = projects.stream().filter(p -> "Completed".equalsIgnoreCase(p.getStatus())).count();
        long pending = projects.stream().filter(p -> "Pending".equalsIgnoreCase(p.getStatus())).count();
        long cancelled = projects.stream().filter(p -> "Cancelled".equalsIgnoreCase(p.getStatus())).count();

        return reportPanel(String.format(
                "Total Projects: %d   |   Active: %d   |   Completed: %d   |   Pending: %d   |   Cancelled: %d   |   Total Budget: ₹%,.0f",
                projects.size(), active, completed, pending, cancelled, totalBudget),
                table, "project-summary.csv", "Search projects by name or status");
    }

    private JPanel buildPaymentReport() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Project ID", "Total Budget (₹)", "Paid (₹)", "Pending (₹)", "Status", "Date"}, 0);
        List<Payment> payments = new PaymentDAO().getAllPayments();
        double totalBudget = 0, totalPaid = 0, totalPending = 0;
        long fullyPaid = 0, partiallyPaid = 0, unpaid = 0;
        for (Payment p : payments) {
            model.addRow(new Object[]{p.getProjectId(), p.getTotalBudget(), p.getAmountPaid(),
                    Math.max(0, p.getPendingAmount()), p.getPaymentStatus(), p.getPaymentDate()});
            totalBudget += p.getTotalBudget();
            totalPaid += p.getAmountPaid();
            totalPending += Math.max(0, p.getPendingAmount());
            if ("Fully Paid".equalsIgnoreCase(p.getPaymentStatus())) fullyPaid++;
            else if ("Partially Paid".equalsIgnoreCase(p.getPaymentStatus())) partiallyPaid++;
            else if ("Unpaid".equalsIgnoreCase(p.getPaymentStatus())) unpaid++;
        }
        JTable table = new JTable(model);
        util.UITheme.styleTable(table);

        return reportPanel(String.format(
                "Collected: ₹%,.0f of ₹%,.0f   |   Outstanding: ₹%,.0f   |   Fully Paid: %d   |   Partially Paid: %d   |   Unpaid: %d",
                totalPaid, totalBudget, totalPending, fullyPaid, partiallyPaid, unpaid),
                table, "payment-summary.csv", "Search payments by status or amount");
    }

    private JPanel buildMonthlyPaymentReport() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Month", "Payments", "Amount Received (₹)"}, 0);
        List<Payment> payments = new PaymentDAO().getAllPayments();
        Map<String, double[]> byMonth = new TreeMap<>(); // month -> [count, amount]
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        double grandTotal = 0;
        for (Payment p : payments) {
            String month = p.getPaymentDate() == null ? "(no date)" : p.getPaymentDate().format(fmt);
            double[] agg = byMonth.computeIfAbsent(month, k -> new double[2]);
            agg[0] += 1;
            agg[1] += p.getAmountPaid();
            grandTotal += p.getAmountPaid();
        }
        for (Map.Entry<String, double[]> e : byMonth.entrySet()) {
            model.addRow(new Object[]{e.getKey(), (int) e.getValue()[0],
                    String.format("%,.0f", e.getValue()[1])});
        }
        JTable table = new JTable(model);
        util.UITheme.styleTable(table);

        return reportPanel(String.format(
                "Total received across %d month(s): ₹%,.0f", byMonth.size(), grandTotal),
                table, "payments-by-month.csv", "Search by month, e.g. 2026-12");
    }

    private JPanel buildFreelancerReport() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Name", "Skill", "Hourly Rate (₹)"}, 0);
        List<Freelancer> freelancers = new FreelancerDAO().getAllFreelancers();
        double avgRate = freelancers.stream().mapToDouble(Freelancer::getHourlyRate)
                .average().orElse(0);
        for (Freelancer f : freelancers) {
            model.addRow(new Object[]{f.getFullName(), f.getSkill(), f.getHourlyRate()});
        }
        JTable table = new JTable(model);
        util.UITheme.styleTable(table);

        return reportPanel(String.format(
                "Total Freelancers: %d   |   Average Hourly Rate: ₹%,.0f",
                freelancers.size(), avgRate),
                table, "freelancer-summary.csv", "Search freelancers by name or skill");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ReportsForm::new);
    }
}
