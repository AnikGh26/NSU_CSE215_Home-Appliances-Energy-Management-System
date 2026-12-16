import java.io.*;
import java.util.*;

public class FileHandler {

    private String dataFolder;
    private String usersFile;
    private String settingsFile;
    private String roomsFile;
    private String appliancesFile;
    private String logFile;

    public FileHandler() {
        this("details");
    }

    public FileHandler(String dataFolder) {
        this.dataFolder = dataFolder;
        this.usersFile = dataFolder + "/users.txt";
        this.settingsFile = dataFolder + "/settings.txt";
        this.roomsFile = dataFolder + "/rooms.txt";
        this.appliancesFile = dataFolder + "/appliances.txt";
        this.logFile = dataFolder + "/log.txt";

        File folder = new File(dataFolder);

        if (!folder.exists()) {
            boolean created = folder.mkdir();
            if (!created) {

                System.out.println("Failed to create this folder:  " + dataFolder);

            }
        }

    }

    public String getDataFolder() {

        return dataFolder;
    }

    public String getUsersFile() {
        return usersFile;
    }

    public String getSettingsFile() {
        return settingsFile;
    }

    public String getRoomsFile() {
        return roomsFile;

    }

    public String getAppliancesFile() {
        return appliancesFile;

    }

    public String getLogFile() {
        return logFile;

    }

    public boolean saveUsers(ArrayList<Person> users) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(usersFile, false));
            for (int i = 0; i < users.size(); i++) {
                Person person = users.get(i);
                writer.println(person.getRole() + "," + removeCommas(person.getUsername()) + ","
                        + removeCommas(person.getPassword())
                        + "," + removeCommas(person.getFullName()));

            }
            writer.close();
            return true;
        } catch (IOException e) {
            System.out.println("Could not save users account :  " + e.getMessage());
            return false;
        }

    }

    public ArrayList<Person> loadUsers() {
        ArrayList<Person> usersList = new ArrayList<Person>();
        File file = new File(usersFile);
        if (!file.exists()) {
            usersList.add(new Admin("admin", "admin@123", "Default Admin"));
            saveUsers(usersList);
            return usersList;
        }
        try {
            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {
                String line = s.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] cols = line.split(",", 4);
                    if (cols.length == 4) {

                        String role = cols[0].trim();
                        String username = cols[1].trim();
                        String password = cols[2].trim();
                        String fullName = cols[3].trim();

                        if (role.equals("ADMIN")) {
                            usersList.add(new Admin(username, password, fullName));
                        } else if (role.equals("USER")) {
                            usersList.add(new User(username, password, fullName));

                        }
                    }
                }
            }
            s.close();
        } catch (IOException e) {
            System.out.println("Could not read the users file:    " + e.getMessage());

        }
        boolean hasAdmin = false;
        for (int i = 0; i < usersList.size(); i++) {
            if (usersList.get(i).getRole().equals("ADMIN")) {
                hasAdmin = true;
            }
        }
        if (!hasAdmin) {
            usersList.add(new Admin("admin", "admin123", "Default Admin"));
            saveUsers(usersList);
        }

        return usersList;

    }

    public boolean saveSettings(double tariffRate, double householdBudget) {
        if (tariffRate <= 0) {
            throw new IllegalArgumentException("Tariff rate must be greater than 0");
        }
        if (householdBudget < 0) {
            throw new IllegalArgumentException("Household budget cannot be negative");
        }
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(settingsFile, false));
            writer.println("tariffRate," + tariffRate);
            writer.println("householdBudget," + householdBudget);

            writer.close();

            return true;

        } catch (IOException e) {
            System.out.println("Could not save settings: " + e.getMessage());

            return false;
        }
    }

    public double[] loadSettings() {
        double tariffRate = 7.5;
        double householdBudget = 5000.0;
        File file = new File(settingsFile);

        if (!file.exists()) {
            saveSettings(tariffRate, householdBudget);
            double[] defaults = new double[2];
            defaults[0] = tariffRate;
            defaults[1] = householdBudget;
            return defaults;
        }

        try {

            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {
                String line = s.nextLine().trim();

                if (!line.isEmpty()) {
                    String[] cols = line.split(",", 2);
                    if (cols.length == 2) {
                        String key = cols[0].trim();
                        String value = cols[1].trim();

                        if (key.equals("tariffRate")) {
                            tariffRate = Double.parseDouble(value);
                        } else if (key.equals("householdBudget")) {
                            householdBudget = Double.parseDouble(value);
                        }
                    }
                }
            }

            s.close();
        } catch (IOException e) {
            System.out.println("Could not  read the settings file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format in settings file: " + e.getMessage());
        }
        return new double[] { tariffRate, householdBudget };
    }

    public boolean saveRooms(ArrayList<String[]> rooms) {

        try {
            PrintWriter writer = new PrintWriter(new FileWriter(roomsFile, false));

            for (int i = 0; i < rooms.size(); i++) {
                String[] room = rooms.get(i);
                writer.println(removeCommas(room[0]) + "," + removeCommas(room[1]) + "," + room[2]);
            }
            writer.close();

            return true;

        } catch (IOException e) {

            System.out.println("Could not save the rooms: " + e.getMessage());

            return false;
        }
    }

    public ArrayList<String[]> loadRooms() {
        ArrayList<String[]> roomList = new ArrayList<String[]>();
        File file = new File(roomsFile);

        if (!file.exists()) {
            return roomList;
        }
        try {
            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {
                String line = s.nextLine().trim();

                if (!line.isEmpty()) {
                    String[] cols = line.split(",", 3);

                    if (cols.length == 3) {

                        cols[0] = cols[0].trim();
                        cols[1] = cols[1].trim();
                        roomList.add(cols);

                    }
                }
            }
            s.close();

        } catch (IOException e) {
            System.out.println("Could not read the rooms file: " + e.getMessage());
        }
        return roomList;
    }

    public boolean saveAppliances(ArrayList<String[]> appliances) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(appliancesFile, false));
            for (int i = 0; i < appliances.size(); i++) {
                String[] appliance = appliances.get(i);
                writer.println(removeCommas(appliance[0]) + "," + removeCommas(appliance[1])
                        + "," + removeCommas(appliance[2]) + "," + appliance[3]);
            }

            writer.close();
            return true;

        } catch (IOException e) {
            System.out.println("Could not save the appliances :  " + e.getMessage());

            return false;
        }
    }

    public ArrayList<String[]> loadAppliances() {
        ArrayList<String[]> applianceList = new ArrayList<String[]>();
        File file = new File(appliancesFile);

        if (!file.exists()) {

            return applianceList;
        }

        try {
            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {
                String line = s.nextLine().trim();

                if (!line.isEmpty()) {
                    String[] cols = line.split(",", 4);

                    if (cols.length == 4) {
                        for (int i = 0; i < cols.length; i++) {
                            cols[i] = cols[i].trim();
                        }
                        applianceList.add(cols);
                    }
                }

            }
            s.close();
        } catch (IOException e) {
            System.out.println("Could not read the  appliances file: " + e.getMessage());
        }
        return applianceList;
    }

    public boolean appendUsageLog(String date, String roomName, String applianceName,
            double hours, double units, double cost) {

        if (hours < 0 || units < 0 || cost < 0) {
            throw new IllegalArgumentException("Hours, units and cost cannot be negative");
        }

        try {
            PrintWriter writer = new PrintWriter(new FileWriter(logFile, true));
            writer.println(removeCommas(date) + "," + removeCommas(roomName) +
                    "," + removeCommas(applianceName) + "," + hours + "," + units + "," + cost);

            writer.close();
            return true;
        } catch (IOException e) {
            System.out.println("Could not append to the usage log: " + e.getMessage());
            return false;
        }

    }

    public ArrayList<String[]> loadUsageLogs() {
        ArrayList<String[]> logList = new ArrayList<String[]>();
        File file = new File(logFile);

        if (!file.exists()) {
            return logList;
        }

        try {
            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {

                String line = s.nextLine().trim();

                if (!line.isEmpty()) {

                    String[] cols = line.split(",", 6);

                    if (cols.length == 6) {

                        for (int i = 0; i < cols.length; i++) {
                            cols[i] = cols[i].trim();
                        }
                        logList.add(cols);
                    }

                }

            }
            s.close();

        } catch (IOException e) {
            System.out.println("Could not read the usage log file: " + e.getMessage());
        }
        return logList;
    }

    public void saveAll(Controller controller) {
        ArrayList<String[]> roomRows = new ArrayList<String[]>();
        for (Room r : controller.getRooms()) {
            roomRows.add(new String[] { r.getName(), r.getRoomType(), "" + r.getBudget() });
        }
        saveRooms(roomRows);

        ArrayList<String[]> applianceRows = new ArrayList<String[]>();
        for (Appliances a : controller.getAllAppliances()) {
            applianceRows.add(new String[] { a.getType(), a.getName(), a.getRoom(),
                    "" + a.getTotalTime() });
        }
        saveAppliances(applianceRows);

        saveSettings(controller.getRate(), controller.getHomeBudget());
    }

    public void loadAll(Controller controller)
            throws InvalidApplianceException, InvalidRateException {
        double[] settings = loadSettings();
        controller.setRate(settings[0]);
        controller.setHomeBudget(settings[1]);

        controller.getRooms().clear();
        for (String[] row : loadRooms()) {
            Room room = createRoom(row[1], row[0]);
            try {
                room.setBudget(Double.parseDouble(row[2]));
            } catch (NumberFormatException e) {
                // bad number in the file, so the room keeps no budget
            }
            controller.addRoom(room);
        }

        for (String[] row : loadAppliances()) {
            Appliances appliance = createAppliance(row[0], row[1], row[2]);
            if (appliance != null) {
                try {
                    appliance.setTotalTime(Long.parseLong(row[3]));
                } catch (NumberFormatException e) {
                    // bad number in the file, so the usage time stays 0
                }
                if (controller.findRoom(row[2]) != null) {
                    controller.addAppliances(row[2], appliance);
                }
            }
        }
    }

    private Room createRoom(String type, String name) {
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

    private Appliances createAppliance(String type, String name, String room)
            throws InvalidApplianceException {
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
            case "Water Pump":
                return new WaterPump(name, room);
            default:
                return null;
        }
    }

    private String removeCommas(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ");
    }
}