public class RiceCooker extends Appliances {
    public RiceCooker(String name, String room) throws InvalidApplianceException {
        super(name, room, 700);
    }

    @Override
    public String getType() {
        return "Rice Cooker";
    }
}
