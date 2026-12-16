import java.util.ArrayList;

public class Controller {

    private ArrayList<Person> persons = new ArrayList<Person>();
    private ArrayList<Room> rooms = new ArrayList<Room>();
    private ElectricityBillCalculator calculator;
    private double homeBudget;

    public Controller(double rateOfUnit) throws InvalidRateException {
        calculator = new ElectricityBillCalculator(rateOfUnit);
    }

    public Person findPerson(String username) {
        for (Person p : persons) {
            if (p.getUsername().equals(username)) {
                return p;
            }
        }
        return null;
    }

    public boolean addPerson(Person person) {
        if (findPerson(person.getUsername()) != null) {
            return false;
        }
        persons.add(person);
        return true;
    }

    public boolean deletePerson(String username) {
        Person p = findPerson(username);
        if (p == null) {
            return false;
        }
        persons.remove(p);
        return true;
    }

    public Person login(String username, String password) throws InvalidLoginException {
        Person p = findPerson(username);
        if (p == null || (p.getPassword().equals(password)) == false) {
            throw new InvalidLoginException("Wrong username or password");
        }
        return p;
    }

    public ArrayList<Person> getPersons() {
        return persons;
    }

    public Room findRoom(String name) {
        for (Room r : rooms) {
            if (r.getName().equals(name)) {
                return r;
            }
        }
        return null;
    }

    public boolean addRoom(Room room) {

        if (room == null) {
            return false;
        }

        if (findRoom(room.getName()) != null) {
            return false;
        }

        rooms.add(room);
        return true;
    }

    public boolean deleteRoom(String name) {
        Room r = findRoom(name);
        if (r == null) {
            return false;
        }
        r.switchOffAll();
        rooms.remove(r);
        return true;
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    public void addAppliances(String roomName, Appliances appliance) throws InvalidApplianceException {
        Room room = findRoom(roomName);
        if (room == null) {
            throw new InvalidApplianceException("Room Name: " + roomName + " not found.");
        }
        room.addAppliances(appliance);
    }

    public Appliances findAppliances(String roomName, String applianceName) {
        Room room = findRoom(roomName);
        if (room == null) {
            return null;
        }
        for (Appliances a : room.getAppliances()) {
            if (a.getName().equals(applianceName)) {
                return a;
            }
        }
        return null;
    }

    public boolean deleteAppliances(String roomName, String applianceName) {
        Room room = findRoom(roomName);
        Appliances appliance = findAppliances(roomName, applianceName);
        if (room == null || appliance == null) {
            return false;
        }
        room.deleteAppliances(appliance);
        return true;
    }

    public ArrayList<Appliances> getAllAppliances() {
        ArrayList<Appliances> all = new ArrayList<Appliances>();
        for (Room r : rooms) {
            all.addAll(r.getAppliances());
        }
        return all;
    }

    public void switchOffAll() {
        for (Room r : rooms) {
            r.switchOffAll();
        }
    }

    public double getRate() {
        return calculator.getRateOfUnit();
    }

    public void setRate(double rateOfUnit) throws InvalidRateException {
        calculator.setRateOfUnit(rateOfUnit);
    }

    public double getBillOf(Billable item) {
        return item.getBill(getRate());
    }

    public double getHomeUnits() {
        double totalUnits = 0;
        for (Room r : rooms) {
            totalUnits = totalUnits + r.getUnits();
        }
        return totalUnits;
    }

    public double getHomeBill() {
        return calculator.getTotalBill(getAllAppliances());
    }

    public Room getMostExpensiveRoom() {
        Room expRoom = null;
        for (Room r : rooms) {
            if (expRoom == null || r.getBill(getRate()) > expRoom.getBill(getRate())) {
                expRoom = r;
            }
        }
        if (expRoom != null && expRoom.getBill(getRate()) == 0) {
            return null;
        }
        return expRoom;
    }

    public Appliances getMostExpensiveAppliance() {
        Appliances expAppliance = null;
        for (Appliances a : getAllAppliances()) {
            if (expAppliance == null || a.getBill(getRate()) > expAppliance.getBill(getRate())) {
                expAppliance = a;
            }
        }
        if (expAppliance != null && expAppliance.getBill(getRate()) == 0) {
            return null;
        }
        return expAppliance;
    }

    public double getHomeBudget() {
        return homeBudget;
    }

    public void setHomeBudget(double budget) {
        if (budget < 0) {
            throw new IllegalArgumentException("Budget cannot be NEGATIVE.");
        }
        homeBudget = budget;
    }

    public boolean isHomeOverBudget() {
        return homeBudget > 0 && getHomeBill() > homeBudget;
    }

    public ArrayList<Room> getRoomsOverBudget() {
        ArrayList<Room> overBudgetRooms = new ArrayList<Room>();
        for (Room r : rooms) {
            if (r.isOverBudget(getRate())) {
                overBudgetRooms.add(r);
            }
        }
        return overBudgetRooms;
    }

}
