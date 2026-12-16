public class Television extends Appliances {
    public Television(String name, String room) throws InvalidApplianceException {
        super(name, room, 100);
    }

    @Override
    public String getType() {
        return "Television";
    }
}
