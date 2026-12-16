public class ExhaustFan extends Appliances {
    public ExhaustFan(String name, String room) throws InvalidApplianceException {
        super(name, room, 40);
    }

    @Override
    public String getType() {
        return "Exhaust Fan";
    }
}
