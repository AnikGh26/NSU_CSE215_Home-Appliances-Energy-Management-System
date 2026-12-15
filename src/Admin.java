public class Admin extends Person {

    public Admin(String username, String password, String fullName){
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
    }

    @Override
    public String getRole(){
        return "ADMIN";
    }



}