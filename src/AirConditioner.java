public class AirConditioner extends Appliances {
    public AirConditioner(String name, String room) throws InvalidApplianceException {
        super(name, room, 1500);
    }

    @Override
    public String getType() {
        return "Air Conditioner";
    }
}
