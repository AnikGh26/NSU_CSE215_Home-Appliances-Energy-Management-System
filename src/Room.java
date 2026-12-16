import java.util.ArrayList;

public abstract class Room {

    private String name;
    private ArrayList<Appliances> appliances = new ArrayList<Appliances>();

    public Room(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Appliances> getAppliances() {
        return appliances;
    }

    public void addAppliances(Appliances appliance) throws InvalidApplianceException {
        if (appliance == null) {
            throw new InvalidApplianceException("Appliance cannot be null");
        }
        if (appliance.getRoom() == null || !appliance.getRoom().equals(name)) {
            throw new InvalidApplianceException(appliance.getName() + " does not belong to " + name);
        }
        if (!appliances.contains(appliance)) {
            appliances.add(appliance);
        }
    }

    public void deleteAppliances(Appliances appliance) {
        appliance.switchOff();
        appliances.remove(appliance);
    }

    public void switchOffAll() {
        for (Appliances a : appliances) {
            a.switchOff();
        }
    }

    public int getNumberOfAppliances() {
        return appliances.size();
    }

    public int getNumberOfRunningAppliances() {
        int count = 0;
        for (Appliances a : appliances) {
            if (a.isOn()) {
                count++;
            }
        }
        return count;
    }

    public double getTotalUnits() {
        double totalUnits = 0;
        for (Appliances a : appliances) {
            totalUnits = totalUnits + a.getUnits();
        }
        return totalUnits;
    }

    public double getTotalBill(double rateOfUnit) {
        double totalBill = 0;
        for (Appliances a : appliances) {
            totalBill = totalBill + a.getBill(rateOfUnit);
        }
        return totalBill;
    }

    public abstract String getRoomType();
}
