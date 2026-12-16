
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
    private ArrayList<Appliances> shown = new ArrayList<>();

    private JLabel summary = new JLabel();
    private JTextArea report = new JTextArea();
    private DecimalFormat df = new DecimalFormat("0.00");
    private boolean refreshingRooms = false;

    public GUIClass(Controller c, Authentication a, FileHandler f) {
        controller = c;
        auth = a;
        files = f;
    }

    public void show() {
        frame = new JFrame("Home Energy Management System");
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                controller.switchOffAll();
                save();
                frame.dispose();
                System.exit(0);
            }
        });

        loginScreen();
        frame.setVisible(true);
    }

    // Background image
    private JPanel background() {
        return new JPanel() {
            String path = new File("living_room.png").exists()
                    ? "living_room.png"
                    : "src/living_room.png";
            Image photo = new ImageIcon(path).getImage();

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(photo, 0, 0, getWidth(), getHeight(), this);
            }
        };
    }

    // Login screen
    private void loginScreen() {
        JPanel bg = background();
        bg.setLayout(null);

        JPanel card = new JPanel(null);
        card.setBackground(new Color(255, 255, 255, 230));
        card.setBounds(345, 155, 410, 390);

        JLabel title = new JLabel("HOME ENERGY SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(28, 75, 95));
        title.setBounds(25, 25, 360, 40);
        card.add(title);

        JLabel sub = new JLabel("Manage your home energy efficiently",
                SwingConstants.CENTER);
        sub.setBounds(30, 65, 350, 25);
        card.add(sub);

        JLabel u = new JLabel("Username");
        u.setBounds(55, 110, 100, 25);
        card.add(u);

        JTextField username = new JTextField();
        username.setBounds(55, 137, 300, 35);
        card.add(username);

        JLabel p = new JLabel("Password");
        p.setBounds(55, 180, 100, 25);
        card.add(p);

        JPasswordField password = new JPasswordField();
        password.setBounds(55, 207, 300, 35);
        card.add(password);

        JLabel roleLabel = new JLabel("Login as:");
        roleLabel.setBounds(55, 250, 70, 30);
        card.add(roleLabel);

        JComboBox<String> roles = new JComboBox<>(new String[] { "USER", "ADMIN" });
        roles.setBounds(125, 250, 150, 30);
        card.add(roles);

        JButton login = button("LOGIN", new Color(28, 85, 105));
        login.setBounds(55, 300, 300, 38);
        card.add(login);

        login.addActionListener(e -> {
            try {
                currentUser = auth.login(username.getText(),
                        new String(password.getPassword()),
                        (String) roles.getSelectedItem());

                dashboard();

            } catch (InvalidLoginException ex) {
                message(ex.getMessage());
            }
        });

        password.addActionListener(e -> login.doClick());

        bg.add(card);
        frame.setContentPane(bg);
        frame.revalidate();
        frame.repaint();
    }

    // Main dashboard
    private void dashboard() {
        JPanel bg = background();
        bg.setLayout(null);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(255, 255, 255, 230));
        panel.setBounds(25, 20, 1035, 635);
        bg.add(panel);

        JLabel heading = new JLabel("HOME ENERGY DASHBOARD");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(28, 75, 95));
        heading.setBounds(25, 15, 500, 40);
        panel.add(heading);

        JLabel welcome = new JLabel("Welcome, " +
                currentUser.getFullName() + " | " + currentUser.getRole());
        welcome.setBounds(620, 20, 270, 30);
        panel.add(welcome);

        JButton logout = button("LOGOUT", Color.DARK_GRAY);
        logout.setBounds(915, 17, 95, 35);
        panel.add(logout);

        logout.addActionListener(e -> {
            save();
            currentUser = null;
            loginScreen();
        });

        summary.setFont(new Font("Arial", Font.BOLD, 15));
        summary.setForeground(new Color(28, 75, 95));
        summary.setBounds(30, 70, 960, 35);
        panel.add(summary);

        JLabel roomLabel = new JLabel("Choose a room:");
        roomLabel.setBounds(35, 120, 110, 30);
        panel.add(roomLabel);

        roomBox = new JComboBox<>();
        roomBox.setBounds(145, 120, 220, 30);
        panel.add(roomBox);

        roomBox.addActionListener(e -> {
            if (!refreshingRooms)
                refresh();
        });

        applianceList.setFont(new Font("Arial", Font.PLAIN, 14));
        applianceList.setFixedCellHeight(32);

        JScrollPane scroll = new JScrollPane(applianceList);
        scroll.setBounds(35, 165, 580, 310);
        panel.add(scroll);

        JButton on = button("SWITCH ON", new Color(35, 135, 75));
        JButton off = button("SWITCH OFF", new Color(190, 65, 65));

        on.setBounds(35, 485, 135, 38);
        off.setBounds(180, 485, 135, 38);
        panel.add(on);
        panel.add(off);

        on.addActionListener(e -> switchAppliance(true));
        off.addActionListener(e -> switchAppliance(false));

        // Admin-only buttons
        if (currentUser instanceof Admin) {

            JButton addRoom = button("ADD ROOM", new Color(35, 105, 145));
            JButton addApp = button("ADD APPLIANCE", new Color(35, 105, 145));
            JButton delRoom = button("REMOVE ROOM", new Color(180, 65, 65));
            JButton delApp = button("REMOVE APPLIANCE", new Color(180, 65, 65));
            JButton addUser = button("ADD USER", new Color(35, 135, 75));
            JButton delUser = button("REMOVE USER", new Color(180, 65, 65));

            addRoom.setBounds(330, 485, 130, 38);
            addApp.setBounds(470, 485, 145, 38);
            delRoom.setBounds(330, 530, 130, 38);
            delApp.setBounds(470, 530, 145, 38);
            addUser.setBounds(330, 575, 130, 38);
            delUser.setBounds(470, 575, 145, 38);

            panel.add(addRoom);
            panel.add(addApp);
            panel.add(delRoom);
            panel.add(delApp);
            panel.add(addUser);
            panel.add(delUser);

            addRoom.addActionListener(e -> addRoom());
            addApp.addActionListener(e -> addAppliance());
            delRoom.addActionListener(e -> removeRoom());
            delApp.addActionListener(e -> removeAppliance());
            addUser.addActionListener(e -> addUser());
            delUser.addActionListener(e -> removeUser());
        }

        JLabel reportTitle = new JLabel("ENERGY REPORT");
        reportTitle.setFont(new Font("Arial", Font.BOLD, 16));
        reportTitle.setBounds(650, 85, 250, 25);
        panel.add(reportTitle);

        report.setEditable(false);
        report.setFont(new Font("Monospaced", Font.PLAIN, 13));
        report.setBackground(new Color(248, 250, 250));

        JScrollPane reportScroll = new JScrollPane(report);
        reportScroll.setBounds(650, 120, 350, 405);
        panel.add(reportScroll);

        JButton update = button("REFRESH DETAILS",
                new Color(28, 85, 105));
        update.setBounds(650, 540, 170, 38);
        panel.add(update);

        update.addActionListener(e -> refresh());

        refresh();
        frame.setContentPane(bg);
        frame.revalidate();
        frame.repaint();
    }

    // Refresh dashboard information
    private void refresh() {
        if (roomBox == null || summary.getParent() == null)
            return;

        String selected = (String) roomBox.getSelectedItem();

        refreshingRooms = true;
        roomBox.removeAllItems();

        for (Room r : controller.getRooms()) {
            roomBox.addItem(r.getName());
        }

        if (selected != null)
            roomBox.setSelectedItem(selected);
        refreshingRooms = false;

        listModel.clear();
        shown.clear();

        Room room = controller.findRoom(
                (String) roomBox.getSelectedItem());

        if (room != null) {
            for (Appliances a : room.getAppliances()) {
                shown.add(a);
                listModel.addElement(a.getName() + " | " + a.getType()
                        + " | " + (a.isOn() ? "ON" : "OFF")
                        + " | BDT " + df.format(a.getBill(controller.getRate())));
            }
        }

        summary.setText("Rooms: " + controller.getRooms().size()
                + "    Appliances: " + controller.getAllAppliances().size()
                + "    Units: " + df.format(controller.getHomeUnits())
                + " kWh    Total Bill: BDT "
                + df.format(controller.getHomeBill()));

        report.setText("HOME ENERGY REPORT\n----------------------\n"
                + "Rate: BDT " + df.format(controller.getRate())
                + "/unit\nTotal Units: " + df.format(controller.getHomeUnits())
                + " kWh\nTotal Bill: BDT " + df.format(controller.getHomeBill())
                + "\nBudget: BDT " + df.format(controller.getHomeBudget())
                + "\nStatus: "
                + (controller.isHomeOverBudget() ? "OVER BUDGET" : "Within Budget")
                + "\n\nROOM DETAILS\n----------------------\n");

        for (Room r : controller.getRooms()) {
            report.append(r.getName() + " (" + r.getRoomType() + ")"
                    + "\nUnits: " + df.format(r.getUnits())
                    + "\nBill: BDT " + df.format(r.getBill(controller.getRate()))
                    + "\n\n");
        }
    }

    // Add a room
    private void addRoom() {
        String name = JOptionPane.showInputDialog(frame, "Enter room name:");
        if (name == null || name.trim().isEmpty())
            return;

        String[] types = { "Bedroom", "Kitchen", "Bathroom", "Dining Room",
                "Living Room", "Study Room", "Others" };

        String type = (String) JOptionPane.showInputDialog(frame,
                "Select room type:", "Add Room",
                JOptionPane.QUESTION_MESSAGE, null, types, types[0]);

        if (type == null)
            return;

        Room r;

        switch (type) {
            case "Bedroom":
                r = new Bedroom(name.trim());
                break;
            case "Kitchen":
                r = new Kitchen(name.trim());
                break;
            case "Bathroom":
                r = new Bathroom(name.trim());
                break;
            case "Dining Room":
                r = new DiningRoom(name.trim());
                break;
            case "Living Room":
                r = new LivingRoom(name.trim());
                break;
            case "Study Room":
                r = new StudyRoom(name.trim());
                break;
            default:
                r = new OtherRoom(name.trim());
        }

        if (controller.addRoom(r)) {
            save();
            refresh();
        } else {
            message("Room already exists.");
        }
    }

    // Add an appliance
    private void addAppliance() {
        String room = (String) roomBox.getSelectedItem();

        if (room == null) {
            message("Add a room first.");
            return;
        }

        String[] types = { "Light", "Fan", "Exhaust Fan",
                "Air Conditioner", "Television", "Refrigerator",
                "Microwave Oven", "Electric Kettle", "Rice Cooker",
                "Blender", "Geyser", "Washing Machine", "Iron",
                "Computer", "Water Pump" };

        String type = (String) JOptionPane.showInputDialog(frame,
                "Select appliance type:", "Add Appliance",
                JOptionPane.QUESTION_MESSAGE, null, types, types[0]);

        if (type == null)
            return;

        String name = JOptionPane.showInputDialog(frame,
                "Enter appliance name:");

        if (name == null || name.trim().isEmpty())
            return;

        try {
            Appliances a;

            switch (type) {
                case "Light":
                    a = new Light(name.trim(), room);
                    break;
                case "Fan":
                    a = new Fan(name.trim(), room);
                    break;
                case "Exhaust Fan":
                    a = new ExhaustFan(name.trim(), room);
                    break;
                case "Air Conditioner":
                    a = new AirConditioner(name.trim(), room);
                    break;
                case "Television":
                    a = new Television(name.trim(), room);
                    break;
                case "Refrigerator":
                    a = new Refrigerator(name.trim(), room);
                    break;
                case "Microwave Oven":
                    a = new MicrowaveOven(name.trim(), room);
                    break;
                case "Electric Kettle":
                    a = new ElectricKettle(name.trim(), room);
                    break;
                case "Rice Cooker":
                    a = new RiceCooker(name.trim(), room);
                    break;
                case "Blender":
                    a = new Blender(name.trim(), room);
                    break;
                case "Geyser":
                    a = new Geyser(name.trim(), room);
                    break;
                case "Washing Machine":
                    a = new WashingMachine(name.trim(), room);
                    break;
                case "Iron":
                    a = new Iron(name.trim(), room);
                    break;
                case "Computer":
                    a = new Computer(name.trim(), room);
                    break;
                default:
                    a = new WaterPump(name.trim(), room);
            }

            controller.addAppliances(room, a);
            save();
            refresh();

        } catch (InvalidApplianceException ex) {
            message(ex.getMessage());
        }
    }

    // Admin creates a new User account
    private void addUser() {
        JTextField name = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        Object[] fields = {
                "Full Name:", name,
                "Username:", username,
                "Password:", password
        };

        int result = JOptionPane.showConfirmDialog(frame, fields,
                "Create New User", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
            return;

        try {
            auth.addUser(currentUser, username.getText(),
                    name.getText(), new String(password.getPassword()));

            message("User account created successfully!");
            save();

        } catch (Exception ex) {
            message(ex.getMessage());
        }
    }

    // Admin removes a User account
    private void removeUser() {
        String username = JOptionPane.showInputDialog(frame,
                "Enter the username to remove:");

        if (username == null || username.trim().isEmpty())
            return;

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to remove " + username + "?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            auth.removeUser(currentUser, username.trim());
            message("User removed successfully!");
            save();

        } catch (Exception ex) {
            message(ex.getMessage());
        }
    }

    // Switch an appliance ON or OFF
    private void switchAppliance(boolean turnOn) {
        int index = applianceList.getSelectedIndex();

        if (index < 0) {
            message("Select an appliance first.");
            return;
        }

        if (turnOn)
            shown.get(index).switchOn();
        else
            shown.get(index).switchOff();

        save();
        refresh();
    }

    // Remove an appliance
    private void removeAppliance() {
        int index = applianceList.getSelectedIndex();

        if (index < 0) {
            message("Select an appliance first.");
            return;
        }

        controller.deleteAppliances(
                (String) roomBox.getSelectedItem(),
                shown.get(index).getName());

        save();
        refresh();
    }

    // Remove a room
    private void removeRoom() {
        String room = (String) roomBox.getSelectedItem();

        if (room == null)
            return;

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Remove this room and its appliances?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteRoom(room);
            save();
            refresh();
        }
    }

    // Save project data
    private void save() {
        files.saveAll(controller);
    }

    // Common button design
    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }

    // Display messages
    private void message(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }
}
