public class ElectricKettle extends Appliances {
    public ElectricKettle(String name, String room) throws InvalidApplianceException {
        super(name, room, 1500);
    }

    @Override
    public String getType() {
        return "Electric Kettle";
    }
}
