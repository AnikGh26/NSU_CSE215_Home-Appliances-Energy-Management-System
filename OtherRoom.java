public class OtherRoom extends Room {
    public OtherRoom(String name) {
        super(name);
    }

    @Override
    public String getRoomType() {
        return "Others";
    }
}
