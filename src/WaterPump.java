public class WaterPump extends Appliances {
    public WaterPump(String name, String room) throws InvalidApplianceException {
        super(name, room, 750);
    }

    @Override
    public String getType() {
        return "Water Pump";
    }
}
