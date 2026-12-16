import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class GUIClass {

    private Controller controller;
    private Authentication auth;
    private FileHandler files;

    private JFrame frame;
    private Person currentUser;

    private JComboBox<String> roomBox;
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> applianceList = new JList<>(listModel);
    private ArrayList<Appliances> shownAppliances = new ArrayList<>();

    private JLabel summaryLabel = new JLabel();
    private JTextArea reportArea = new JTextArea();
    private PieChartPanel pieChartPanel = new PieChartPanel();
    private DecimalFormat df = new DecimalFormat("0.00");
    private boolean updatingRooms = false;

    public GUIClass(Controller c, Authentication a, FileHandler f) {
        this.controller = c;
        this.auth = a;
        this.files = f;
    }

    public void show() {
        frame = new JFrame("Home Energy Management System");
        frame.setSize(1080, 700);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.switchOffAll();
                saveData();
                frame.dispose();
                System.exit(0);
            }
        });

        loginScreen();
        frame.setVisible(true);
    }

    private Image getBackgroundImage() {
        String path = new File("living_room.png").exists() ? "living_room.png" : "src/living_room.png";
        return new ImageIcon(path).getImage();
    }

    private JPanel makeBgPanel() {
        Image bg = getBackgroundImage();
        return new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
    }

    private void loginScreen() {
        JPanel bg = makeBgPanel();
        bg.setLayout(new GridBagLayout());

        JPanel box = new JPanel(new GridLayout(9, 1, 6, 6));
        box.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        box.setBackground(new Color(255, 255, 255, 235));

        JLabel title = new JLabel("HOME ENERGY SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(28, 75, 95));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleBox = new JComboBox<>(new String[] { "USER", "ADMIN" });
        JButton loginButton = makeButton("LOGIN", new Color(28, 85, 105));

        box.add(title);
        box.add(new JLabel("Username:"));
        box.add(usernameField);
        box.add(new JLabel("Password:"));
        box.add(passwordField);
        box.add(new JLabel("Login As:"));
        box.add(roleBox);
        box.add(new JLabel(""));
        box.add(loginButton);

        ActionListener doLogin = e -> {
            try {
                currentUser = auth.login(
                        usernameField.getText(),
                        new String(passwordField.getPassword()),
                        (String) roleBox.getSelectedItem());
                dashboardScreen();
            } catch (InvalidLoginException ex) {
                showMessage(ex.getMessage());
            }
        };

        loginButton.addActionListener(doLogin);
        passwordField.addActionListener(doLogin);

        bg.add(box);
        setScreen(bg);
    }

    private void dashboardScreen() {
        JPanel root = makeBgPanel();
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);

        JPanel topBar = new JPanel(new BorderLayout(5, 8));
        topBar.setBackground(new Color(255, 255, 255, 235));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel heading = new JLabel("HOME ENERGY DASHBOARD");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(new Color(28, 75, 95));

        JPanel userRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userRight.setOpaque(false);
        JLabel welcome = new JLabel("User: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        JButton logoutBtn = makeButton("LOGOUT", Color.DARK_GRAY);
        logoutBtn.addActionListener(e -> {
            saveData();
            currentUser = null;
            loginScreen();
        });

        userRight.add(welcome);
        userRight.add(logoutBtn);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(heading, BorderLayout.WEST);
        headerRow.add(userRight, BorderLayout.EAST);

        summaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryLabel.setForeground(new Color(28, 75, 95));

        topBar.add(headerRow, BorderLayout.NORTH);
        topBar.add(summaryLabel, BorderLayout.SOUTH);

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(new Color(255, 255, 255, 235));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel roomRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        roomRow.setOpaque(false);
        roomRow.add(new JLabel("Select Room:"));
        roomBox = new JComboBox<>();
        roomBox.setPreferredSize(new Dimension(200, 28));
        roomBox.addActionListener(e -> {
            if (!updatingRooms) {
                refreshDashboard();
            }
        });
        roomRow.add(roomBox);

        applianceList.setFont(new Font("Arial", Font.PLAIN, 14));
        applianceList.setFixedCellHeight(30);
        JScrollPane listScroll = new JScrollPane(applianceList);

        JPanel buttonGrid = new JPanel(new GridLayout(0, 2, 8, 8));
        buttonGrid.setOpaque(false);

        JButton onBtn = makeButton("SWITCH ON", new Color(35, 135, 75));
        JButton offBtn = makeButton("SWITCH OFF", new Color(190, 65, 65));
        onBtn.addActionListener(e -> switchAppliance(true));
        offBtn.addActionListener(e -> switchAppliance(false));
        buttonGrid.add(onBtn);
        buttonGrid.add(offBtn);

        if (currentUser instanceof Admin) {
            JButton addRoomBtn = makeButton("ADD ROOM", new Color(35, 105, 145));
            JButton addAppBtn = makeButton("ADD APPLIANCE", new Color(35, 105, 145));
            JButton delRoomBtn = makeButton("REMOVE ROOM", new Color(180, 65, 65));
            JButton delAppBtn = makeButton("REMOVE APPLIANCE", new Color(180, 65, 65));
            JButton addUserBtn = makeButton("ADD USER", new Color(35, 135, 75));
            JButton delUserBtn = makeButton("REMOVE USER", new Color(180, 65, 65));

            addRoomBtn.addActionListener(e -> addRoom());
            addAppBtn.addActionListener(e -> addAppliance());
            delRoomBtn.addActionListener(e -> removeRoom());
            delAppBtn.addActionListener(e -> removeAppliance());
            addUserBtn.addActionListener(e -> addUser());
            delUserBtn.addActionListener(e -> removeUser());

            buttonGrid.add(addRoomBtn);
            buttonGrid.add(addAppBtn);
            buttonGrid.add(delRoomBtn);
            buttonGrid.add(delAppBtn);
            buttonGrid.add(addUserBtn);
            buttonGrid.add(delUserBtn);
        }

        leftPanel.add(roomRow, BorderLayout.NORTH);
        leftPanel.add(listScroll, BorderLayout.CENTER);
        leftPanel.add(buttonGrid, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(new Color(255, 255, 255, 235));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.setPreferredSize(new Dimension(380, 0));

        JLabel reportHeading = new JLabel("ENERGY REPORT & PIE CHART");
        reportHeading.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel rightCenter = new JPanel(new GridLayout(2, 1, 8, 8));
        rightCenter.setOpaque(false);

        pieChartPanel.setBackground(Color.WHITE);
        pieChartPanel.setBorder(BorderFactory.createLineBorder(new Color(210, 220, 225)));

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane reportScroll = new JScrollPane(reportArea);

        rightCenter.add(pieChartPanel);
        rightCenter.add(reportScroll);

        JButton refreshBtn = makeButton("REFRESH DETAILS", new Color(28, 85, 105));
        refreshBtn.addActionListener(e -> refreshDashboard());

        rightPanel.add(reportHeading, BorderLayout.NORTH);
        rightPanel.add(rightCenter, BorderLayout.CENTER);
        rightPanel.add(refreshBtn, BorderLayout.SOUTH);

        content.add(topBar, BorderLayout.NORTH);
        content.add(leftPanel, BorderLayout.CENTER);
        content.add(rightPanel, BorderLayout.EAST);

        root.add(content, BorderLayout.CENTER);

        refreshDashboard();
        setScreen(root);
    }

    private void refreshDashboard() {
        if (roomBox == null || summaryLabel.getParent() == null) {
            return;
        }

        String previousRoom = (String) roomBox.getSelectedItem();

        updatingRooms = true;
        roomBox.removeAllItems();
        for (Room r : controller.getRooms()) {
            roomBox.addItem(r.getName());
        }
        if (previousRoom != null) {
            roomBox.setSelectedItem(previousRoom);
        }
        updatingRooms = false;

        listModel.clear();
        shownAppliances.clear();

        Room selectedRoom = controller.findRoom((String) roomBox.getSelectedItem());
        if (selectedRoom != null) {
            for (Appliances a : selectedRoom.getAppliances()) {
                shownAppliances.add(a);
                String status = a.isOn() ? "ON" : "OFF";
                String bill = df.format(a.getBill(controller.getRate()));
                listModel.addElement(a.getName() + " | " + a.getType() + " | " + status + " | BDT " + bill);
            }
        }

        summaryLabel.setText(
                "Rooms: " + controller.getRooms().size()
                        + "    Appliances: " + controller.getAllAppliances().size()
                        + "    Units: " + df.format(controller.getHomeUnits()) + " kWh"
                        + "    Total Bill: BDT " + df.format(controller.getHomeBill()));

        StringBuilder sb = new StringBuilder();
        sb.append("HOME ENERGY REPORT\n");
        sb.append("----------------------\n");
        sb.append("Rate: BDT ").append(df.format(controller.getRate())).append("/unit\n");
        sb.append("Total Units: ").append(df.format(controller.getHomeUnits())).append(" kWh\n");
        sb.append("Total Bill: BDT ").append(df.format(controller.getHomeBill())).append("\n");
        sb.append("Budget: BDT ").append(df.format(controller.getHomeBudget())).append("\n");
        sb.append("Status: ").append(controller.isHomeOverBudget() ? "OVER BUDGET" : "Within Budget").append("\n\n");
        sb.append("ROOM DETAILS\n");
        sb.append("----------------------\n");

        for (Room r : controller.getRooms()) {
            sb.append(r.getName()).append(" (").append(r.getRoomType()).append(")\n");
            sb.append("Units: ").append(df.format(r.getUnits())).append("\n");
            sb.append("Bill: BDT ").append(df.format(r.getBill(controller.getRate()))).append("\n\n");
        }

        reportArea.setText(sb.toString());
        pieChartPanel.repaint();
    }

    private class PieChartPanel extends JPanel {
        private final Color[] sliceColors = {
                new Color(41, 128, 185),
                new Color(39, 174, 96),
                new Color(230, 126, 34),
                new Color(142, 68, 173),
                new Color(231, 76, 60),
                new Color(22, 160, 133),
                new Color(241, 196, 15)
        };

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(new Color(28, 75, 95));
            g2.drawString("Room Cost Share (Pie Chart)", 10, 18);

            ArrayList<Room> rooms = controller.getRooms();
            double totalBill = controller.getHomeBill();

            if (rooms.isEmpty() || totalBill <= 0) {
                g2.setFont(new Font("Arial", Font.PLAIN, 12));
                g2.setColor(Color.GRAY);
                g2.drawString("Switch on appliances & refresh to see chart", 10, 45);
                return;
            }

            int diameter = Math.min(getWidth() - 180, getHeight() - 40);
            if (diameter < 70) {
                diameter = 70;
            }
            int x = 15;
            int y = 28;

            int startAngle = 0;
            int legendY = 36;

            for (int i = 0; i < rooms.size(); i++) {
                Room r = rooms.get(i);
                double bill = r.getBill(controller.getRate());
                if (bill <= 0) {
                    continue;
                }

                Color c = sliceColors[i % sliceColors.length];
                int arcAngle = (int) Math.round((bill / totalBill) * 360.0);
                if (i == rooms.size() - 1) {
                    arcAngle = 360 - startAngle;
                }

                g2.setColor(c);
                g2.fillArc(x, y, diameter, diameter, startAngle, arcAngle);
                startAngle += arcAngle;

                int legendX = x + diameter + 15;
                g2.fillRect(legendX, legendY - 10, 10, 10);
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Arial", Font.PLAIN, 11));
                int percent = (int) Math.round((bill / totalBill) * 100.0);
                g2.drawString(r.getName() + " (" + percent + "%)", legendX + 15, legendY);
                legendY += 18;
            }
        }
    }

    private void addRoom() {
        String name = JOptionPane.showInputDialog(frame, "Enter room name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        String[] roomTypes = {
                "Bedroom", "Kitchen", "Bathroom", "Dining Room",
                "Living Room", "Study Room", "Others"
        };

        String type = (String) JOptionPane.showInputDialog(
                frame, "Select room type:", "Add Room",
                JOptionPane.QUESTION_MESSAGE, null, roomTypes, roomTypes[0]);
        if (type == null) {
            return;
        }

        Room room = buildRoom(type, name.trim());
        if (controller.addRoom(room)) {
            saveData();
            refreshDashboard();
        } else {
            showMessage("Room already exists.");
        }
    }

    private Room buildRoom(String type, String name) {
        switch (type) {
            case "Bedroom":
                return new Bedroom(name);
            case "Kitchen":
                return new Kitchen(name);
            case "Bathroom":
                return new Bathroom(name);
            case "Dining Room":
                return new DiningRoom(name);
            case "Living Room":
                return new LivingRoom(name);
            case "Study Room":
                return new StudyRoom(name);
            default:
                return new OtherRoom(name);
        }
    }

    private void addAppliance() {
        String roomName = (String) roomBox.getSelectedItem();
        if (roomName == null) {
            showMessage("Add a room first.");
            return;
        }

        String[] appTypes = {
                "Light", "Fan", "Exhaust Fan", "Air Conditioner", "Television",
                "Refrigerator", "Microwave Oven", "Electric Kettle", "Rice Cooker",
                "Blender", "Geyser", "Washing Machine", "Iron", "Computer", "Water Pump"
        };

        String type = (String) JOptionPane.showInputDialog(
                frame, "Select appliance type:", "Add Appliance",
                JOptionPane.QUESTION_MESSAGE, null, appTypes, appTypes[0]);
        if (type == null) {
            return;
        }

        String name = JOptionPane.showInputDialog(frame, "Enter appliance name:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }

        try {
            Appliances appliance = buildAppliance(type, name.trim(), roomName);
            controller.addAppliances(roomName, appliance);
            saveData();
            refreshDashboard();
        } catch (InvalidApplianceException ex) {
            showMessage(ex.getMessage());
        }
    }

    private Appliances buildAppliance(String type, String name, String room) throws InvalidApplianceException {
        switch (type) {
            case "Light":
                return new Light(name, room);
            case "Fan":
                return new Fan(name, room);
            case "Exhaust Fan":
                return new ExhaustFan(name, room);
            case "Air Conditioner":
                return new AirConditioner(name, room);
            case "Television":
                return new Television(name, room);
            case "Refrigerator":
                return new Refrigerator(name, room);
            case "Microwave Oven":
                return new MicrowaveOven(name, room);
            case "Electric Kettle":
                return new ElectricKettle(name, room);
            case "Rice Cooker":
                return new RiceCooker(name, room);
            case "Blender":
                return new Blender(name, room);
            case "Geyser":
                return new Geyser(name, room);
            case "Washing Machine":
                return new WashingMachine(name, room);
            case "Iron":
                return new Iron(name, room);
            case "Computer":
                return new Computer(name, room);
            default:
                return new WaterPump(name, room);
        }
    }

    private void addUser() {
        JTextField fullNameField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        Object[] fields = {
                "Full Name:", fullNameField,
                "Username:", usernameField,
                "Password:", passwordField
        };

        int choice = JOptionPane.showConfirmDialog(
                frame, fields, "Create New User", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            auth.addUser(
                    currentUser,
                    usernameField.getText(),
                    fullNameField.getText(),
                    new String(passwordField.getPassword()));
            showMessage("User account created successfully!");
            saveData();
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
    }

    private void removeUser() {
        String username = JOptionPane.showInputDialog(frame, "Enter username to remove:");
        if (username == null || username.trim().isEmpty()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame, "Remove user '" + username.trim() + "'?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            auth.removeUser(currentUser, username.trim());
            showMessage("User removed successfully!");
            saveData();
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
    }

    private void switchAppliance(boolean turnOn) {
        int index = applianceList.getSelectedIndex();
        if (index < 0) {
            showMessage("Select an appliance first.");
            return;
        }

        Appliances selected = shownAppliances.get(index);
        if (turnOn) {
            selected.switchOn();
        } else {
            selected.switchOff();
        }

        saveData();
        refreshDashboard();
    }

    private void removeAppliance() {
        String roomName = (String) roomBox.getSelectedItem();
        if (roomName == null) {
            showMessage("Select a room first.");
            return;
        }

        Room room = controller.findRoom(roomName);
        if (room == null || room.getAppliances().isEmpty()) {
            showMessage("No appliances in this room.");
            return;
        }

        Appliances target = null;
        int index = applianceList.getSelectedIndex();
        if (index >= 0 && index < shownAppliances.size()) {
            target = shownAppliances.get(index);
        } else {
            ArrayList<String> names = new ArrayList<>();
            for (Appliances a : room.getAppliances()) {
                names.add(a.getName());
            }
            Object chosen = JOptionPane.showInputDialog(
                    frame, "Select appliance to remove:", "Remove Appliance",
                    JOptionPane.QUESTION_MESSAGE, null, names.toArray(), names.get(0));
            if (chosen == null) {
                return;
            }
            target = controller.findAppliances(roomName, chosen.toString());
        }

        if (target != null) {
            controller.deleteAppliances(roomName, target.getName());
            saveData();
            refreshDashboard();
        }
    }

    private void removeRoom() {
        String roomName = (String) roomBox.getSelectedItem();
        if (roomName == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame, "Remove room '" + roomName + "' and its appliances?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteRoom(roomName);
            saveData();
            refreshDashboard();
        }
    }

    private void setScreen(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void saveData() {
        files.saveAll(controller);
    }

    private JButton makeButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void showMessage(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }
}
