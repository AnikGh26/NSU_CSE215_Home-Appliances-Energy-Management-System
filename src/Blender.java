public class Blender extends Appliances {
    public Blender(String name, String room) throws InvalidApplianceException {
        super(name, room, 400);
    }

    @Override
    public String getType() {
        return "Blender";
    }
}
