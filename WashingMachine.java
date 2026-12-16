public class WashingMachine extends Appliances {
    public WashingMachine(String name, String room) throws InvalidApplianceException {
        super(name, room, 500);
    }

    @Override
    public String getType() {
        return "Washing Machine";
    }
}
