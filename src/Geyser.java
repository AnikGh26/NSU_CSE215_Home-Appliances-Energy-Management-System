public class Geyser extends Appliances {
    public Geyser(String name, String room) throws InvalidApplianceException {
        super(name, room, 2000);
    }

    @Override
    public String getType() {
        return "Geyser";
    }
}
