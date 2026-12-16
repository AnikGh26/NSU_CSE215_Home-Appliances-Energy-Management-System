public class Computer extends Appliances {
    public Computer(String name, String room) throws InvalidApplianceException {
        super(name, room, 200);
    }

    @Override
    public String getType() {
        return "Computer";
    }
}
