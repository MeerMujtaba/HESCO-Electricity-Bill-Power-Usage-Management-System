import javax.swing.*;
import java.awt.*;

interface ManagementInterface {
    void showManagementPanel();
}

interface ResidentInterface {
    void showResidentPanel();
}

class House {
    int houseId;
    double currentUnits;
    double previousUnits;

    House(int houseId, double currentUnits, double previousUnits) {
        this.houseId = houseId;
        this.currentUnits = currentUnits;
        this.previousUnits = previousUnits;
    }

    double calculateBill() {
        return currentUnits * 25;
    }

    double getChangePercent() {
        if (previousUnits == 0) {
            return 0;
        }
        return ((currentUnits - previousUnits) / previousUnits) * 100;
    }
}

class Area {
    String areaName;
    double transformerUnits;
    House[] houses;

    Area(String areaName, double transformerUnits, House[] houses) {
        this.areaName = areaName;
        this.transformerUnits = transformerUnits;
        this.houses = houses;
    }

    double getTotalBilledUnits() {
        double total = 0;
        for (int i = 0; i < houses.length; i++) {
            total = total + houses[i].currentUnits;
        }
        return total;
    }

    double getMissingUnits() {
        return transformerUnits - getTotalBilledUnits();
    }

    double getMissingPercent() {
        if (transformerUnits == 0) {
            return 0;
        }
        return (getMissingUnits() / transformerUnits) * 100;
    }

    boolean isFlagged() {
        return getMissingPercent() > 10;
    }
}

class DataStore {
    static Area[] areas = {
        new Area("Block A - Jamshoro", 1200, new House[] {
            new House(101, 380, 370),
            new House(102, 90, 350),
            new House(103, 200, 210)
        }),

        new Area("Block B - Jamshoro", 850, new House[] {
            new House(201, 280, 275),
            new House(202, 260, 265),
            new House(203, 195, 190)
        }),

        new Area("Block C - Jamshoro", 600, new House[] {
            new House(301, 290, 280),
            new House(302, 80, 270)
        })
    };

    static String[] usernames = {"ali", "sara", "raza"};
    static String[] passwords = {"1234", "pass", "abc"};
    static int[] houseIds = {101, 201, 301};

    static String[] complaints = new String[20];
    static int complaintCount = 0;

    static Area findAreaByHouseId(int id) {
        for (int i = 0; i < areas.length; i++) {
            for (int j = 0; j < areas[i].houses.length; j++) {
                if (areas[i].houses[j].houseId == id) {
                    return areas[i];
                }
            }
        }
        return null;
    }

    static House findHouseById(int id) {
        for (int i = 0; i < areas.length; i++) {
            for (int j = 0; j < areas[i].houses.length; j++) {
                if (areas[i].houses[j].houseId == id) {
                    return areas[i].houses[j];
                }
            }
        }
        return null;
    }

    static int checkResidentLogin(String user, String pass) {
        for (int i = 0; i < usernames.length; i++) {
            if (user.equals(usernames[i]) && pass.equals(passwords[i])) {
                return houseIds[i];
            }
        }
        return -1;
    }

    static void addComplaint(int houseId, String complaint) {
        if (complaintCount < complaints.length) {
            complaints[complaintCount] = "House ID: " + houseId + "\nComplaint: " + complaint;
            complaintCount++;
        }
    }
}

class LoginFrame extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JRadioButton managementButton;
    JRadioButton residentButton;

    LoginFrame() {
        setTitle("Electricity Bill and Power Usage Analyzer");
        setSize(420, 300);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("HESCO Electricity System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        managementButton = new JRadioButton("Management");
        residentButton = new JRadioButton("Resident");
        residentButton.setSelected(true);

        ButtonGroup group = new ButtonGroup();
        group.add(managementButton);
        group.add(residentButton);

        JButton loginButton = new JButton("Login");

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(managementButton);
        panel.add(residentButton);

        panel.add(new JLabel());
        panel.add(loginButton);

        add(title, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> login());

        setVisible(true);
    }

    void login() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        if (managementButton.isSelected()) {
            if (user.equals("admin") && pass.equals("1234")) {
                dispose();
                new ManagementFrame();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid management login");
            }
        } else {
            int houseId = DataStore.checkResidentLogin(user, pass);

            if (houseId != -1) {
                dispose();
                new ResidentFrame(houseId);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid resident login");
            }
        }
    }
}

class ManagementFrame extends JFrame implements ManagementInterface {
    JTextArea outputArea;

    ManagementFrame() {
        showManagementPanel();
    }

    public void showManagementPanel() {
        setTitle("Management Interface");
        setSize(750, 520);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Management Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        outputArea = new JTextArea();
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setEditable(false);

        JButton reportButton = new JButton("Full Report");
        JButton flaggedButton = new JButton("Flagged Areas");
        JButton meterButton = new JButton("House Meter Reading");
        JButton complaintButton = new JButton("Complaints");
        JButton logoutButton = new JButton("Logout");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(reportButton);
        buttonPanel.add(flaggedButton);
        buttonPanel.add(meterButton);
        buttonPanel.add(complaintButton);
        buttonPanel.add(logoutButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        reportButton.addActionListener(e -> showFullReport());
        flaggedButton.addActionListener(e -> showFlaggedAreas());
        meterButton.addActionListener(e -> showHouseMeterReadings());
        complaintButton.addActionListener(e -> showComplaints());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }

    void showFullReport() {
        outputArea.setText("");

        for (int i = 0; i < DataStore.areas.length; i++) {
            Area area = DataStore.areas[i];

            outputArea.append("Area: " + area.areaName + "\n");
            outputArea.append("Transformer Units: " + area.transformerUnits + "\n");
            outputArea.append("Total Billed Units: " + area.getTotalBilledUnits() + "\n");
            outputArea.append("Missing Units: " + area.getMissingUnits() + "\n");
            outputArea.append("Missing Percentage: " + String.format("%.2f", area.getMissingPercent()) + "%\n");

            if (area.isFlagged()) {
                outputArea.append("Status: Suspicious Area\n");
            } else {
                outputArea.append("Status: Normal Area\n");
            }

            outputArea.append("--------------------------------------\n");
        }
    }

    void showFlaggedAreas() {
        outputArea.setText("Flagged Areas:\n\n");

        for (int i = 0; i < DataStore.areas.length; i++) {
            Area area = DataStore.areas[i];

            if (area.isFlagged()) {
                outputArea.append("Area: " + area.areaName + "\n");
                outputArea.append("Missing Power: " + String.format("%.2f", area.getMissingPercent()) + "%\n");

                for (int j = 0; j < area.houses.length; j++) {
                    House h = area.houses[j];

                    if (h.getChangePercent() < -40) {
                        outputArea.append("Suspicious House ID: " + h.houseId + "\n");
                    }
                }

                outputArea.append("--------------------------------------\n");
            }
        }
    }

    void showHouseMeterReadings() {
        outputArea.setText("House Meter Readings:\n\n");

        for (int i = 0; i < DataStore.areas.length; i++) {
            Area area = DataStore.areas[i];

            outputArea.append("Area: " + area.areaName + "\n");

            for (int j = 0; j < area.houses.length; j++) {
                House h = area.houses[j];

                outputArea.append("House ID: " + h.houseId + "\n");
                outputArea.append("Current Units: " + h.currentUnits + "\n");
                outputArea.append("Previous Units: " + h.previousUnits + "\n");
                outputArea.append("Change: " + String.format("%.2f", h.getChangePercent()) + "%\n");
                outputArea.append("--------------------------\n");
            }

            outputArea.append("======================================\n");
        }
    }

    void showComplaints() {
        outputArea.setText("Resident Complaints:\n\n");

        if (DataStore.complaintCount == 0) {
            outputArea.append("No complaints submitted yet.\n");
        } else {
            for (int i = 0; i < DataStore.complaintCount; i++) {
                outputArea.append(DataStore.complaints[i] + "\n");
                outputArea.append("--------------------------------------\n");
            }
        }
    }
}

class ResidentFrame extends JFrame implements ResidentInterface {
    int houseId;
    JTextArea outputArea;

    ResidentFrame(int houseId) {
        this.houseId = houseId;
        showResidentPanel();
    }

    public void showResidentPanel() {
        setTitle("Resident Interface");
        setSize(650, 480);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Resident Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        outputArea = new JTextArea();
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setEditable(false);

        JButton billButton = new JButton("My Bill");
        JButton areaButton = new JButton("Area Status");
        JButton complaintButton = new JButton("Submit Complaint");
        JButton logoutButton = new JButton("Logout");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(billButton);
        buttonPanel.add(areaButton);
        buttonPanel.add(complaintButton);
        buttonPanel.add(logoutButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        billButton.addActionListener(e -> showBill());
        areaButton.addActionListener(e -> showAreaStatus());
        complaintButton.addActionListener(e -> submitComplaint());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }

    void showBill() {
        House house = DataStore.findHouseById(houseId);
        Area area = DataStore.findAreaByHouseId(houseId);

        outputArea.setText("");

        outputArea.append("House ID: " + house.houseId + "\n");
        outputArea.append("Area: " + area.areaName + "\n");
        outputArea.append("Current Units: " + house.currentUnits + "\n");
        outputArea.append("Previous Units: " + house.previousUnits + "\n");
        outputArea.append("Bill Amount: PKR " + house.calculateBill() + "\n");
        outputArea.append("Usage Change: " + String.format("%.2f", house.getChangePercent()) + "%\n");

        if (house.getChangePercent() < -40) {
            outputArea.append("Warning: Your usage dropped too much.\n");
        } else {
            outputArea.append("Status: Normal usage.\n");
        }
    }

    void showAreaStatus() {
        Area area = DataStore.findAreaByHouseId(houseId);

        outputArea.setText("");

        outputArea.append("Your Area: " + area.areaName + "\n");
        outputArea.append("Transformer Units: " + area.transformerUnits + "\n");
        outputArea.append("Total Billed Units: " + area.getTotalBilledUnits() + "\n");
        outputArea.append("Missing Units: " + area.getMissingUnits() + "\n");
        outputArea.append("Missing Percentage: " + String.format("%.2f", area.getMissingPercent()) + "%\n");

        if (area.isFlagged()) {
            outputArea.append("Area Status: Suspicious / Flagged\n");
        } else {
            outputArea.append("Area Status: Normal\n");
        }
    }

    void submitComplaint() {
        String complaint = JOptionPane.showInputDialog(this, "Enter your complaint:");

        if (complaint != null && complaint.length() > 0) {
            DataStore.addComplaint(houseId, complaint);
            JOptionPane.showMessageDialog(this, "Complaint submitted successfully");
        } else {
            JOptionPane.showMessageDialog(this, "Complaint not submitted");
        }
    }
}

public class gui {
    public static void main(String[] args) {
        new LoginFrame();
    }
}