public abstract class Appliances implements Billable, Controllable {
    private String name;
    private String room;
    private double powerInWatt;
    private boolean on;
    private long startTime;
    private long totalTime;

    public Appliances(String name, String room, double powerInWatt) throws InvalidApplianceException {
        if (powerInWatt <= 0) {
            throw new InvalidApplianceException("Watt must be more than zero");
        }
        this.name = name;
        this.room = room;
        this.powerInWatt = powerInWatt;
    }

    public String getName() {
        return name;
    }

    public String getRoom() {
        return room;
    }

    public double getPowerInWatt() {
        return powerInWatt;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public void switchOn() {
        if (on == false) {
            on = true;
            startTime = System.currentTimeMillis();
        }
    }

    @Override
    public void switchOff() {
        if (on == true) {
            totalTime = totalTime + (System.currentTimeMillis() - startTime);
            on = false;
        }
    }

    public long getTotalTime() {
        if (on == true) {
            return totalTime + (System.currentTimeMillis() - startTime);
        }
        return totalTime;
    }

    public void setTotalTime(long totalTime) {
        this.totalTime = totalTime;
    }

    public double getHours() {
        return getTotalTime() / 3600000.0;
    }

    @Override
    public double getUnits() {
        return (powerInWatt * getHours()) / 1000;
    }

    @Override
    public double getBill(double rateOfUnit) {
        return getUnits() * rateOfUnit;
    }

    public abstract String getType();
}
