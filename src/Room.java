import java.util.ArrayList;

public abstract class Room implements Billable, Controllable {

    private String name;
    private double budget;
    private ArrayList<Appliances> appliances = new ArrayList<Appliances>();

    public Room(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        if (budget < 0) {
            throw new IllegalArgumentException("Budget cannot be NEGATIVE.");
        }
        this.budget = budget;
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

    @Override
    public double getUnits() {
        double totalUnits = 0;
        for (Appliances a : appliances) {
            totalUnits = totalUnits + a.getUnits();
        }
        return totalUnits;
    }

    @Override
    public double getBill(double rateOfUnit) {
        double totalBill = 0;
        for (Appliances a : appliances) {
            totalBill = totalBill + a.getBill(rateOfUnit);
        }
        return totalBill;
    }

    public boolean isOverBudget(double rateOfUnit) {
        return budget > 0 && getBill(rateOfUnit) > budget;
    }

    @Override
    public void switchOn() {
        for (Appliances a : appliances) {
            a.switchOn();
        }
    }

    @Override
    public void switchOff() {
        switchOffAll();
    }

    @Override
    public boolean isOn() {
        return getNumberOfRunningAppliances() > 0;
    }

    public abstract String getRoomType();
}
