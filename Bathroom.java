public class Bathroom extends Room {
    public Bathroom(String name) {
        super(name);
    }

    @Override
    public String getRoomType() {
        return "Bathroom";
    }
}
