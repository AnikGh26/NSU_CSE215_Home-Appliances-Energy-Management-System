public class Fan extends Appliances {
    public Fan(String name, String room) throws InvalidApplianceException {
        super(name, room, 75);
    }

    @Override
    public String getType() {
        return "Fan";
    }
}
