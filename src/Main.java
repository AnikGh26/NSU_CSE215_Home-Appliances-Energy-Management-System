import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            FileHandler files = new FileHandler("details");
            double[] settings = files.loadSettings();

            Controller controller = new Controller(settings[0]);
            files.loadAll(controller);

            Authentication auth = new Authentication(controller, files);
            GUIClass gui = new GUIClass(controller, auth, files);
            gui.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
