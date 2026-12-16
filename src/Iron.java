public class Iron extends Appliances {
    public Iron(String name, String room) throws InvalidApplianceException {
        super(name, room, 1000);
    }

    @Override
    public String getType() {
        return "Iron";
    }
}
