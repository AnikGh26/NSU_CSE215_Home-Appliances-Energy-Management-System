
import java.util.ArrayList;

public class Authentication {

    private Controller controller;
    private FileHandler fileHandler;

    public Authentication(Controller controller, FileHandler fileHandler) {
        this.controller = controller;
        this.fileHandler = fileHandler;

        ArrayList<Person> saved = fileHandler.loadUsers();
        for (int i = 0; i < saved.size(); i++) {
            controller.addPerson(saved.get(i));
        }
    }

    public Person login(String username, String password, String role) throws InvalidLoginException {
        username = username.trim();
        password = password.trim();
        Person p = controller.login(username, password);
        if (!p.getRole().equalsIgnoreCase(role)) {
            throw new InvalidLoginException("Wrong username, password or role!");
        }
        return p;
    }

    private void requireAdmin(Person who) throws AccessDeniedException {
        if (who == null || !who.getRole().equals("ADMIN")) {
            throw new AccessDeniedException("Only the admin can do this.");
        }
    }

    public void addUser(Person who, String username, String fullName, String password) throws Exception {
        requireAdmin(who);

        username = username.trim();
        fullName = fullName.trim();
        password = password.trim();

        if (username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            throw new Exception("Please fill in all the fields.");
        }
        if (username.contains(",") || fullName.contains(",") || password.contains(",")) {
            throw new Exception("Comma ( , ) is not allowed.");
        }
        if (password.length() < 4) {
            throw new Exception("Password must have at least 4 characters.");
        }
        if (controller.findPerson(username) != null) {
            throw new Exception("This username already exists.");
        }

        controller.addPerson(new User(username, password, fullName));
        fileHandler.saveUsers(controller.getPersons());
    }

    public void removeUser(Person who, String username) throws Exception {
        requireAdmin(who);

        Person p = controller.findPerson(username);
        if (p instanceof User) {
            controller.deletePerson(username);
            fileHandler.saveUsers(controller.getPersons());
            return;
        }
        throw new Exception("No user found with that username.");
    }

    public ArrayList<User> getUsers(Person who) throws AccessDeniedException {
        requireAdmin(who);

        ArrayList<User> users = new ArrayList<>();
        ArrayList<Person> all = controller.getPersons();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i) instanceof User) {
                users.add((User) all.get(i));
            }
        }
        return users;
    }

}
