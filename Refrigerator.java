public class Refrigerator extends Appliances {
    public Refrigerator(String name, String room) throws InvalidApplianceException {
        super(name, room, 150);
    }

    @Override
    public String getType() {
        return "Refrigerator";
    }
}
