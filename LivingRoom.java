public class LivingRoom extends Room {
    public LivingRoom(String name) {
        super(name);
    }

    @Override
    public String getRoomType() {
        return "Living Room";
    }
}
