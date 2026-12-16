public class MicrowaveOven extends Appliances {
    public MicrowaveOven(String name, String room) throws InvalidApplianceException {
        super(name, room, 1200);
    }

    @Override
    public String getType() {
        return "Microwave Oven";
    }
}
