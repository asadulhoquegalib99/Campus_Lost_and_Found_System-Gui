import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LostFoundGUI {
    private LostFoundSystem system = new LostFoundSystem();
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel totalUsersVal, lostVal, foundVal, returnedVal;

    private final Color NAVY_SIDEBAR = new Color(15, 23, 42);
    private final Color LIGHT_BG     = new Color(241, 245, 249);
    private final Color TEAL_PRIMARY = new Color(13, 148, 136);
    private final Color AMBER_SECOND = new Color(245, 158, 11);
    private final Color CARD_WHITE   = Color.WHITE;

    public LostFoundGUI() {
        showLoginWindow();
    }

    private void showLoginWindow() {
        frame = new JFrame("Campus Lost & Found - Login");
        frame.setSize(420, 380);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(LIGHT_BG);
        frame.setLayout(new GridBagLayout()); 
        
        JPanel card = new JPanel(new GridLayout(7, 1, 8, 8));
        card.setBackground(CARD_WHITE);
        card.setBorder(new EmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("Campus Lost & Found", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(NAVY_SIDEBAR);

        JTextField userBox = new JTextField();
        userBox.setBorder(BorderFactory.createTitledBorder("Username"));

        JPasswordField passBox = new JPasswordField();
        passBox.setBorder(BorderFactory.createTitledBorder("Password"));

        JButton loginBtn = createStyledButton("Login to Dashboard", TEAL_PRIMARY, Color.WHITE);
        JButton regBtn   = createStyledButton("Register New Student", NAVY_SIDEBAR, Color.WHITE);
        JButton forgotBtn = new JButton("Forgot Password (OTP)?");
        forgotBtn.setBorderPainted(false);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setForeground(TEAL_PRIMARY);

        card.add(title);
        card.add(userBox);
        card.add(passBox);
        card.add(loginBtn);
        card.add(regBtn);
        card.add(forgotBtn);

        frame.add(card);

        loginBtn.addActionListener(e -> {
            String u = userBox.getText();
            String p = new String(passBox.getPassword());
            if (system.login(u, p)) {
                frame.dispose();
                showDashboardWindow();
            } else {
                JOptionPane.showMessageDialog(frame, "Wrong Username or Password!");
            }
        });

        regBtn.addActionListener(e -> {
            String u = JOptionPane.showInputDialog(frame, "Enter New Username:");
            if (u == null) return;
            String p = JOptionPane.showInputDialog(frame, "Enter Password:");
            String name = JOptionPane.showInputDialog(frame, "Enter Full Name:");
            String email = JOptionPane.showInputDialog(frame, "Enter Email:");
            String phone = JOptionPane.showInputDialog(frame, "Enter Phone:");
            String sid = JOptionPane.showInputDialog(frame, "Enter Student ID:");

            boolean ok = system.registerStudent(u, p, name, email, phone, sid);
            JOptionPane.showMessageDialog(frame, ok ? "Registration Successful!" : "Username already exists!");
        });

        forgotBtn.addActionListener(e -> {
            String u = JOptionPane.showInputDialog(frame, "Enter Username:");
            String email = JOptionPane.showInputDialog(frame, "Enter Registered Email:");
            User user = system.findUserForRecovery(u, email);

            if (user != null) {
                int otp = (int)(Math.random() * 9000) + 1000;
                String userOtp = JOptionPane.showInputDialog(frame, "Your 4-Digit OTP is: " + otp + "\nEnter OTP:");
                if (userOtp != null && userOtp.equals(String.valueOf(otp))) {
                    String newPass = JOptionPane.showInputDialog(frame, "OTP Matched! Enter New Password:");
                    system.resetPassword(user, newPass);
                    JOptionPane.showMessageDialog(frame, "Password Changed Successfully!");
                } else {
                    JOptionPane.showMessageDialog(frame, "Wrong OTP!");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "User or Email not found!");
            }
        });

        frame.setVisible(true);
    }

    private void showDashboardWindow() {
        frame = new JFrame("Campus Management Dashboard");
        frame.setSize(1050, 620);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

      
        JPanel sidebar = new JPanel(new GridLayout(9, 1, 0, 10));
        sidebar.setBackground(NAVY_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel brand = new JLabel("CAMPUS PORTAL", SwingConstants.CENTER);
        brand.setForeground(TEAL_PRIMARY);
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));
        sidebar.add(brand);

        JButton lostBtn   = createStyledButton("+ Report Lost", TEAL_PRIMARY, Color.WHITE);
        JButton foundBtn  = createStyledButton("+ Report Found", TEAL_PRIMARY, Color.WHITE);
        JButton matchBtn  = createStyledButton("Smart Match", new Color(30, 41, 59), Color.WHITE);
        JButton claimBtn  = createStyledButton("Claim Item", AMBER_SECOND, Color.BLACK);
        JButton adminBtn  = createStyledButton("Admin Verify", AMBER_SECOND, Color.BLACK);
        JButton logoutBtn = createStyledButton("Logout", new Color(220, 38, 38), Color.WHITE);

        sidebar.add(lostBtn);
        sidebar.add(foundBtn);
        sidebar.add(matchBtn);
        sidebar.add(claimBtn);
        if (system.getCurrentUser() instanceof Admin) {
            sidebar.add(adminBtn); 
        }
        sidebar.add(new JLabel()); 
        sidebar.add(logoutBtn);

        frame.add(sidebar, BorderLayout.WEST);

        
        JPanel rightArea = new JPanel(new BorderLayout(15, 15));
        rightArea.setBackground(LIGHT_BG);
        rightArea.setBorder(new EmptyBorder(15, 20, 20, 20));

    
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(CARD_WHITE);
        topbar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel pageTitle = new JLabel("Lost & Found Overview");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        pageTitle.setForeground(NAVY_SIDEBAR);

        String role = (system.getCurrentUser() instanceof Admin) ? "Admin" : "Student";
        JLabel userLabel = new JLabel("Welcome, " + system.getCurrentUser().getUsername() + " (" + role + ")");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        userLabel.setForeground(TEAL_PRIMARY);

        topbar.add(pageTitle, BorderLayout.WEST);
        topbar.add(userLabel, BorderLayout.EAST);
        rightArea.add(topbar, BorderLayout.NORTH);

        
        JPanel centerContent = new JPanel(new BorderLayout(15, 15));
        centerContent.setBackground(LIGHT_BG);

        
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsRow.setBackground(LIGHT_BG);

        totalUsersVal = new JLabel("0");
        lostVal       = new JLabel("0");
        foundVal      = new JLabel("0");
        returnedVal   = new JLabel("0");

        cardsRow.add(createStatCard("Total Users", totalUsersVal, NAVY_SIDEBAR));
        cardsRow.add(createStatCard("Lost Items", lostVal, AMBER_SECOND));
        cardsRow.add(createStatCard("Found Items", foundVal, TEAL_PRIMARY));
        cardsRow.add(createStatCard("Returned Items", returnedVal, new Color(22, 163, 74)));

        centerContent.add(cardsRow, BorderLayout.NORTH);

        
        JPanel tableCard = new JPanel(new BorderLayout(10, 10));
        tableCard.setBackground(CARD_WHITE);
        tableCard.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel tableHeader = new JLabel("Recent Campus Items");
        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 15));
        tableHeader.setForeground(NAVY_SIDEBAR);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] columns = {"ID", "Item Name", "Category", "Location", "Status", "Custody", "Secret Details"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28); 
        table.getTableHeader().setBackground(NAVY_SIDEBAR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        centerContent.add(tableCard, BorderLayout.CENTER);

        rightArea.add(centerContent, BorderLayout.CENTER);
        frame.add(rightArea, BorderLayout.CENTER);

        updateDashboard();

        
        lostBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Enter Lost Item Name:");
            if (name == null) return;
            String cat = JOptionPane.showInputDialog(frame, "Enter Category (e.g. Electronics/Wallet):");
            String loc = JOptionPane.showInputDialog(frame, "Enter Lost Location:");
            String date = JOptionPane.showInputDialog(frame, "Enter Date:");
            String desc = JOptionPane.showInputDialog(frame, "Enter Secret Details:");

            system.reportLostItem(name, cat, loc, date, desc);
            updateDashboard();
        });

        foundBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Enter Found Item Name:");
            if (name == null) return;
            String cat = JOptionPane.showInputDialog(frame, "Enter Category:");
            String loc = JOptionPane.showInputDialog(frame, "Enter Found Location:");
            String date = JOptionPane.showInputDialog(frame, "Enter Date:");
            String desc = JOptionPane.showInputDialog(frame, "Enter Secret Details:");
            String custody = JOptionPane.showInputDialog(frame, "Where is it now? (1 = Office, 2 = With Finder):");
            String finalCustody = "1".equals(custody) ? "Pending Office Handover" : "With Finder";

            system.reportFoundItem(name, cat, loc, date, desc, finalCustody);
            updateDashboard();
        });

        matchBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, system.getSmartMatches()));

        claimBtn.addActionListener(e -> {
            String idText = JOptionPane.showInputDialog(frame, "Enter Found Item ID:");
            if (idText == null) return;
            int id = Integer.parseInt(idText);
            String proof = JOptionPane.showInputDialog(frame, "Enter Ownership Proof:");

            boolean ok = system.submitClaim(id, proof);
            JOptionPane.showMessageDialog(frame, ok ? "Claim Submitted! Wait for Admin Approval." : "Invalid ID or Item not FOUND!");
        });

        adminBtn.addActionListener(e -> {
            String list = "Pending Claims:\n";
            for (Claim c : system.getClaims()) {
                if (c.getStatus().equals("PENDING")) {
                    list += "Claim ID: " + c.getClaimId() + " | Item ID: " + c.getItemId() + " | Proof: " + c.getProofDetails() + "\n";
                }
            }
            String cidText = JOptionPane.showInputDialog(frame, list + "\nEnter Claim ID to Approve:");
            if (cidText != null) {
                String result = system.approveClaim(Integer.parseInt(cidText));
                JOptionPane.showMessageDialog(frame, result);
                updateDashboard();
            }
        });

        logoutBtn.addActionListener(e -> {
            system.logout();
            frame.dispose();
            showLoginWindow();
        });

        frame.setVisible(true);
    }

    
    private JPanel createStatCard(String titleText, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(CARD_WHITE);
        
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.PLAIN, 13));
        title.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(NAVY_SIDEBAR);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    
    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(new EmptyBorder(10, 15, 10, 15));
        return btn;
    }

    
    private void updateDashboard() {
        tableModel.setRowCount(0);
        boolean isAdmin = system.getCurrentUser() instanceof Admin;

        for (Item i : system.getItems()) {
            String custody = (i instanceof FoundItem) ? ((FoundItem) i).getCustody() : "N/A";
            String desc = isAdmin ? i.getDescription() : "[HIDDEN - Admin Only]";
            tableModel.addRow(new Object[]{i.getId(), i.getName(), i.getCategory(), i.getLocation(), i.getStatus(), custody, desc});
        }

        int[] counts = system.getSummaryCounts();
        totalUsersVal.setText(String.valueOf(counts[0]));
        lostVal.setText(String.valueOf(counts[1]));
        foundVal.setText(String.valueOf(counts[2]));
        returnedVal.setText(String.valueOf(counts[3]));
    }

    public static void main(String[] args) {
        new LostFoundGUI();
    }
}