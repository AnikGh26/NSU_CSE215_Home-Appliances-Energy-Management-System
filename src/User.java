public class User extends Person {

    public User(String username, String password, String fullName) {

        setUsername(username);
        setPassword(password);
        setFullName(fullName);
    }

    @Override
    public String getRole() {
        return "USER";
    }
}