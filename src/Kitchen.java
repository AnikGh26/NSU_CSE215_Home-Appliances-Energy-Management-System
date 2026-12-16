public class Kitchen extends Room {
    public Kitchen(String name) {
        super(name);
    }

    @Override
    public String getRoomType() {
        return "Kitchen";
    }
}
