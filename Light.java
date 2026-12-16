public class Light extends Appliances {
    public Light(String name, String room) throws InvalidApplianceException {
        super(name, room, 20);
    }

    @Override
    public String getType() {
        return "Light";
    }
}
