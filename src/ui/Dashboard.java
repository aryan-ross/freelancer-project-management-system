package ui;

import dao.ClientDAO;
import dao.FreelancerDAO;
import dao.PaymentDAO;
import dao.ProjectDAO;
import dao.TaskDAO;
import model.Payment;
import model.Project;
import model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class Dashboard extends JFrame {

    private JLabel freelancerCountLabel, clientCountLabel, activeCountLabel,
            completedCountLabel, pendingTasksLabel, overdueLabel,
            revenueLabel, outstandingLabel, statusLabel;

    private final FreelancerDAO freelancerDao = new FreelancerDAO();
    private final ClientDAO clientDao = new ClientDAO();
    private final ProjectDAO projectDao = new ProjectDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();
    private final TaskDAO taskDao = new TaskDAO();

    public Dashboard() {
        setTitle("Freelancer PMS — Dashboard");
        setSize(1080, 680);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                        Dashboard.this, "Are you sure you want to exit?",
                        "Confirm Exit", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
        setLayout(new BorderLayout());
        getContentPane().setBackground(util.UITheme.BACKGROUND);

        // ---- Top bar: title + navigation ----
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(util.UITheme.PRIMARY);
        topBar.setBorder(new EmptyBorder(14, 20, 6, 20));
        JLabel appTitle = new JLabel("Freelancer Project Management");
        appTitle.setFont(new Font(util.UITheme.FONT_TITLE.getFamily(), Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);
        JLabel appSub = new JLabel("Clients · Freelancers · Projects · Tasks · Payments");
        appSub.setFont(util.UITheme.FONT_SUBTITLE);
        appSub.setForeground(new Color(199, 210, 254));
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(appTitle);
        titlePanel.add(appSub);
        topBar.add(titlePanel, BorderLayout.WEST);

        JButton refreshBtn = new JButton("↻ Refresh");
        util.UITheme.styleWarmButton(refreshBtn);
        refreshBtn.addActionListener(e -> refreshCounts());
        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        refreshPanel.setOpaque(false);
        refreshPanel.add(refreshBtn);
        topBar.add(refreshPanel, BorderLayout.EAST);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        navPanel.setBackground(util.UITheme.PRIMARY);
        navPanel.setBorder(new EmptyBorder(0, 14, 10, 14));

        JButton dashboardBtn = new JButton("Dashboard");
        JButton freelancersBtn = new JButton("Freelancers");
        JButton clientsBtn = new JButton("Clients");
        JButton projectsBtn = new JButton("Projects");
        JButton tasksBtn = new JButton("Tasks");
        JButton paymentsBtn = new JButton("Payments");
        JButton assignBtn = new JButton("Assignments");
        JButton reportsBtn = new JButton("Reports");
        JButton logoutBtn = new JButton("Logout");
        for (JButton btn : new JButton[]{dashboardBtn, freelancersBtn, clientsBtn, projectsBtn,
                tasksBtn, paymentsBtn, assignBtn, reportsBtn, logoutBtn}) {
            util.UITheme.styleNavButton(btn);
            navPanel.add(btn);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(util.UITheme.PRIMARY);
        header.add(topBar, BorderLayout.NORTH);
        header.add(navPanel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // ---- Statistic cards ----
        JPanel cardPanel = new JPanel(new GridLayout(2, 4, 18, 18));
        cardPanel.setBackground(util.UITheme.BACKGROUND);
        cardPanel.setBorder(new EmptyBorder(26, 26, 10, 26));

        clientCountLabel = new JLabel("0");
        freelancerCountLabel = new JLabel("0");
        activeCountLabel = new JLabel("0");
        pendingTasksLabel = new JLabel("0");
        revenueLabel = new JLabel("₹0");
        outstandingLabel = new JLabel("₹0");
        completedCountLabel = new JLabel("0");
        overdueLabel = new JLabel("0");

        cardPanel.add(util.UITheme.createStatCard("Total Clients", clientCountLabel, util.UITheme.ACCENT));
        cardPanel.add(util.UITheme.createStatCard("Total Freelancers", freelancerCountLabel, util.UITheme.PRIMARY));
        cardPanel.add(util.UITheme.createStatCard("Active Projects", activeCountLabel, util.UITheme.SUCCESS));
        cardPanel.add(util.UITheme.createStatCard("Pending Tasks", pendingTasksLabel, util.UITheme.WARM));
        cardPanel.add(util.UITheme.createStatCard("Payments Received", revenueLabel, util.UITheme.SUCCESS));
        cardPanel.add(util.UITheme.createStatCard("Outstanding Amount", outstandingLabel, util.UITheme.DANGER));
        cardPanel.add(util.UITheme.createStatCard("Completed Projects", completedCountLabel, util.UITheme.ACCENT));
        cardPanel.add(util.UITheme.createStatCard("Overdue Tasks", overdueLabel, util.UITheme.DANGER));
        add(cardPanel, BorderLayout.CENTER);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(util.UITheme.FONT_SUBTITLE);
        statusLabel.setForeground(util.UITheme.TEXT_MUTED);
        statusLabel.setBorder(new EmptyBorder(6, 16, 16, 16));
        add(statusLabel, BorderLayout.SOUTH);

        // ---- Navigation ----
        freelancersBtn.addActionListener(e -> new FreelancerForm());
        clientsBtn.addActionListener(e -> new ClientForm());
        projectsBtn.addActionListener(e -> new ProjectForm());
        tasksBtn.addActionListener(e -> new TaskForm());
        paymentsBtn.addActionListener(e -> new PaymentForm());
        dashboardBtn.addActionListener(e -> refreshCounts());
        reportsBtn.addActionListener(e -> new ReportsForm());
        assignBtn.addActionListener(e -> new AssignmentForm());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        refreshCounts();
        setVisible(true);
    }

    private void refreshCounts() {
        // DAOs return empty lists when the database is unreachable, so the
        // dashboard degrades gracefully instead of crashing.
        try {
            clientCountLabel.setText(String.valueOf(clientDao.getAllClients().size()));
            freelancerCountLabel.setText(String.valueOf(freelancerDao.getAllFreelancers().size()));

            List<Project> projects = projectDao.getAllProjects();
            activeCountLabel.setText(String.valueOf(
                    projects.stream().filter(p -> "Active".equalsIgnoreCase(p.getStatus())).count()));
            completedCountLabel.setText(String.valueOf(
                    projects.stream().filter(p -> "Completed".equalsIgnoreCase(p.getStatus())).count()));

            List<Task> tasks = taskDao.getAllTasks();
            pendingTasksLabel.setText(String.valueOf(tasks.stream()
                    .filter(t -> !"Completed".equalsIgnoreCase(t.getStatus())).count()));
            overdueLabel.setText(String.valueOf(tasks.stream()
                    .filter(t -> t.getDueDate() != null
                            && t.getDueDate().isBefore(LocalDate.now())
                            && !"Completed".equalsIgnoreCase(t.getStatus())).count()));

            List<Payment> payments = paymentDao.getAllPayments();
            double received = payments.stream().mapToDouble(Payment::getAmountPaid).sum();
            double outstanding = payments.stream()
                    .mapToDouble(p -> Math.max(0, p.getPendingAmount())).sum();
            revenueLabel.setText(String.format("₹%,.0f", received));
            outstandingLabel.setText(String.format("₹%,.0f", outstanding));

            boolean dbDown = util.DBConnection.getConnection() == null;
            statusLabel.setText(dbDown
                    ? "⚠ Could not reach the database — showing zeros. Check MySQL is running and DB_PASSWORD is set, then press Refresh."
                    : "All figures are live from your database. Press ↻ Refresh after making changes.");
            statusLabel.setForeground(dbDown ? util.UITheme.DANGER : util.UITheme.TEXT_MUTED);
        } catch (Exception e) {
            statusLabel.setText("⚠ Something went wrong loading statistics: " + e.getMessage());
            statusLabel.setForeground(util.UITheme.DANGER);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Dashboard::new);
    }
}
