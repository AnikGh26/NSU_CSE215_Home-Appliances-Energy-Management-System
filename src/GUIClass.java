import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.io.File;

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

    private JPanel background() {
        return new JPanel() {
            String imagePath = new File("living_room.png").exists() ? "living_room.png" : "src/living_room.png";
            Image photo = new ImageIcon(imagePath).getImage();

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(photo, 0, 0, getWidth(), getHeight(), this);
            }
        };
    }

    private void loginScreen() {
        JPanel bg = background();
        bg.setLayout(null);
        JPanel card = new JPanel(null);
        card.setBackground(new Color(255, 255, 255, 225));
        card.setBounds(345, 155, 410, 370);
        JLabel title = new JLabel("HOME ENERGY", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(28, 75, 95));
        title.setBounds(35, 28, 340, 40);
        card.add(title);
        JLabel sub = new JLabel("A smarter way to manage your home", SwingConstants.CENTER);
        sub.setBounds(30, 68, 350, 25);
        card.add(sub);
        JLabel u = new JLabel("Username");
        u.setBounds(55, 125, 100, 25);
        card.add(u);
        JTextField user = new JTextField();
        user.setBounds(55, 152, 300, 35);
        card.add(user);
        JLabel p = new JLabel("Password");
        p.setBounds(55, 202, 100, 25);
        card.add(p);
        JPasswordField pass = new JPasswordField();
        pass.setBounds(55, 229, 300, 35);
        card.add(pass);
        JLabel role = new JLabel("Login as");
        role.setBounds(55, 275, 70, 25);
        card.add(role);
        JComboBox<String> roles = new JComboBox<>(new String[] { "USER", "ADMIN" });
        roles.setBounds(125, 275, 120, 28);
        card.add(roles);
        JButton login = button("LOGIN");
        login.setBounds(55, 320, 300, 38);
        card.add(login);
        login.addActionListener(e -> {
            try {
                currentUser = auth.login(user.getText(), new String(pass.getPassword()),
                        (String) roles.getSelectedItem());
                dashboard();
            } catch (InvalidLoginException ex) {
                message(ex.getMessage());
            }
        });
        pass.addActionListener(e -> login.doClick());
        bg.add(card);
        frame.setContentPane(bg);
        frame.revalidate();
        frame.repaint();
    }

    private void dashboard() {
        JPanel bg = background();
        bg.setLayout(null);
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(255, 255, 255, 225));
        panel.setBounds(25, 20, 1035, 635);
        bg.add(panel);
        JLabel heading = new JLabel("Home Energy Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(28, 75, 95));
        heading.setBounds(25, 18, 500, 40);
        panel.add(heading);
        JLabel welcome = new JLabel("Welcome, " + currentUser.getFullName() + "  |  " + currentUser.getRole());
        welcome.setBounds(650, 22, 300, 30);
        panel.add(welcome);
        JButton logout = button("Logout");
        logout.setBounds(930, 18, 80, 34);
        panel.add(logout);
        logout.addActionListener(e -> {
            save();
            loginScreen();
        });

        summary.setFont(new Font("Arial", Font.BOLD, 16));
        summary.setForeground(new Color(28, 75, 95));
        summary.setBounds(30, 75, 960, 35);
        panel.add(summary);
        JLabel roomLabel = new JLabel("Choose a room:");
        roomLabel.setBounds(35, 125, 110, 28);
        panel.add(roomLabel);
        roomBox = new JComboBox<>();
        roomBox.setBounds(145, 125, 220, 30);
        panel.add(roomBox);
        roomBox.addActionListener(e -> {
            if (!refreshingRooms)
                refresh();
        });
        applianceList.setFont(new Font("Arial", Font.PLAIN, 15));
        applianceList.setFixedCellHeight(34);
        JScrollPane scroll = new JScrollPane(applianceList);
        scroll.setBounds(35, 170, 580, 310);
        panel.add(scroll);

        JButton on = button("Switch ON"), off = button("Switch OFF");
        on.setBounds(35, 495, 135, 38);
        off.setBounds(180, 495, 135, 38);
        panel.add(on);
        panel.add(off);
        on.addActionListener(e -> switchAppliance(true));
        off.addActionListener(e -> switchAppliance(false));
        if (currentUser instanceof Admin) {
            JButton addRoom = button("Add Room"), addApp = button("Add Appliance"), delRoom = button("Remove Room"),
                    delApp = button("Remove Appliance");
            addRoom.setBounds(330, 495, 130, 38);
            addApp.setBounds(470, 495, 145, 38);
            delRoom.setBounds(330, 540, 130, 38);
            delApp.setBounds(470, 540, 145, 38);
            panel.add(addRoom);
            panel.add(addApp);
            panel.add(delRoom);
            panel.add(delApp);
            addRoom.addActionListener(e -> addRoom());
            addApp.addActionListener(e -> addAppliance());
            delRoom.addActionListener(e -> removeRoom());
            delApp.addActionListener(e -> removeAppliance());
        }
        report.setEditable(false);
        report.setFont(new Font("Monospaced", Font.PLAIN, 13));
        report.setBackground(new Color(248, 250, 250));
        JScrollPane reportScroll = new JScrollPane(report);
        reportScroll.setBounds(650, 125, 350, 405);
        panel.add(reportScroll);
        JLabel reportTitle = new JLabel("ENERGY REPORT");
        reportTitle.setFont(new Font("Arial", Font.BOLD, 16));
        reportTitle.setBounds(650, 90, 250, 25);
        panel.add(reportTitle);
        JButton update = button("Refresh Details");
        update.setBounds(650, 545, 160, 38);
        panel.add(update);
        update.addActionListener(e -> refresh());
        refresh();
        frame.setContentPane(bg);
        frame.revalidate();
        frame.repaint();
    }

    private void refresh() {
        if (roomBox == null || summary.getParent() == null)
            return;
        String selected = (String) roomBox.getSelectedItem();
        refreshingRooms = true;
        roomBox.removeAllItems();
        for (Room r : controller.getRooms())
            roomBox.addItem(r.getName());
        if (selected != null)
            roomBox.setSelectedItem(selected);
        refreshingRooms = false;
        listModel.clear();
        shown.clear();
        Room room = controller.findRoom((String) roomBox.getSelectedItem());
        if (room != null)
            for (Appliances a : room.getAppliances()) {
                shown.add(a);
                listModel.addElement(a.getName() + "  |  " + a.getType() + "  |  " + (a.isOn() ? "ON" : "OFF")
                        + "  |  BDT " + df.format(a.getBill(controller.getRate())));
            }
        summary.setText(
                "Rooms: " + controller.getRooms().size() + "     Appliances: " + controller.getAllAppliances().size() +
                        "     Units: " + df.format(controller.getHomeUnits()) + " kWh     Total bill: BDT "
                        + df.format(controller.getHomeBill()));
        report.setText("HOME ENERGY REPORT\n--------------------------\nRate: BDT " + df.format(controller.getRate())
                + "/unit\nTotal units: " + df.format(controller.getHomeUnits()) +
                " kWh\nTotal bill: BDT " + df.format(controller.getHomeBill()) + "\nBudget: BDT "
                + df.format(controller.getHomeBudget()) +
                "\nStatus: " + (controller.isHomeOverBudget() ? "OVER BUDGET" : "Within budget")
                + "\n\nROOM DETAILS\n--------------------------\n");
        for (Room r : controller.getRooms())
            report.append(r.getName() + " (" + r.getRoomType() + ")\nUnits: " + df.format(r.getUnits()) + "\nBill: BDT "
                    + df.format(r.getBill(controller.getRate())) + "\n\n");
    }

    private void addRoom() {
        String name = JOptionPane.showInputDialog(frame, "Enter room name:");
        if (name == null || name.trim().isEmpty())
            return;
        String[] types = { "Bedroom", "Kitchen", "Bathroom", "Dining Room", "Living Room", "Study Room", "Others" };
        String type = (String) JOptionPane.showInputDialog(frame, "Room type:", "Add Room",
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
        } else
            message("Room already exists.");
    }

    private void addAppliance() {
        String room = (String) roomBox.getSelectedItem();
        if (room == null) {
            message("Add a room first.");
            return;
        }
        String[] types = { "Light", "Fan", "Exhaust Fan", "Air Conditioner", "Television", "Refrigerator",
                "Microwave Oven", "Electric Kettle", "Rice Cooker", "Blender", "Geyser", "Washing Machine", "Iron",
                "Computer", "Water Pump" };
        String type = (String) JOptionPane.showInputDialog(frame, "Appliance type:", "Add Appliance",
                JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (type == null)
            return;
        String name = JOptionPane.showInputDialog(frame, "Appliance name:");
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

    private void removeAppliance() {
        int i = applianceList.getSelectedIndex();
        if (i < 0) {
            message("Select an appliance first.");
            return;
        }
        controller.deleteAppliances((String) roomBox.getSelectedItem(), shown.get(i).getName());
        save();
        refresh();
    }

    private void removeRoom() {
        String room = (String) roomBox.getSelectedItem();
        if (room == null)
            return;
        if (JOptionPane.showConfirmDialog(frame, "Remove room and its appliances?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controller.deleteRoom(room);
            save();
            refresh();
        }
    }

    private void save() {
        files.saveAll(controller);
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(new Color(35, 105, 120));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }
}
