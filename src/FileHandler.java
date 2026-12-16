import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;


public class FileHandler {
    
private String dataFolder;
private String usersFile;
private String settingsFile;
private String roomsFile;
private String appliancesFile;
private String logFile;



public FileHandler(){
    this("details");
}
public FileHandler(String dataFolder){
     this.dataFolder = dataFolder;
    this.usersFile = dataFolder + "/users.txt";
this.settingsFile = dataFolder + "/settings.txt";
    this.roomsFile = dataFolder + "/rooms.txt";
    this.appliancesFile = dataFolder + "/appliances.txt";
    this.logFile = dataFolder + "/log.txt";


File folder = new File(dataFolder);

if(!folder.exists()) {
    boolean created = folder.mkdir();
    if(!created){

System.out.println("Failed to create this folder:  "+ dataFolder);


    }
}

}

public String getDataFolder(){

    return dataFolder;
}

public String getUsersFile(){
    return usersFile;
}

public String getSettingsFile(){
    return settingsFile;
}

public String getRoomsFile(){
    return roomsFile;

}

public String getAppliancesFile(){
    return appliancesFile;

}


public String getLogFile(){
    return logFile;

}

//Save and load Admin and users accounts

public boolean saveUsers(ArrayList<Person> users){
    try{
        PrintWriter writer =new PrintWriter(new FileWriter(usersFile,false));
        for(int i=0;i<users.size();i++){
            Person person =users.get(i);
            writer.println(person.getRole()+","+removeCommas(person.getUsername())+","+removeCommas(person.getPassword())
            +","+removeCommas(person.getFullName()));

        }
        writer.close();
        return true;
    }catch(IOException e){
        System.out.println("Could not save users account :  "+e.getMessage());
        return false;
    }

}


public ArrayList<Person> loadUsers(){
    ArrayList<Person>usersList = new ArrayList<Person>();
    File file= new File(usersFile);
    if(!file.exists()){
        usersList.add(new Admin("admin","admin123","Default Admin"));
        saveUsers(usersList);
        return usersList;
    }
    try{
        Scanner s =new Scanner(file);
        
        while(s.hasNextLine()){
           String line=s.nextLine().trim();
            if(!line.isEmpty()){
                String[] cols=line.split(",",4);
       if(cols.length==4){
                
        String role = cols[0].trim();
         String username = cols[1].trim();
         String password = cols[2].trim();
         String fullName = cols[3].trim();

         if(role.equals("ADMIN")){
            usersList.add(new Admin(username,password,fullName));
         }else if(role.equals("USER")){
            usersList.add(new User(username,password,fullName));    
         
        }
       }
            }
        }
        s.close();
    }catch(IOException e){
        System.out.println("Could not read the users file:    "+e.getMessage());

    } 
    if(usersList.isEmpty()){
        usersList.add(new Admin("admin","admin123","Default Admin"));
        saveUsers(usersList);   
    }

       return usersList;

        }

  
    // Save and load settings (tariff rate and household budget)
public boolean saveSettings(double tariffRate, double householdBudget) {
if (tariffRate <= 0) {
    throw new IllegalArgumentException("Tariff rate must be greater than 0");
}
if (householdBudget < 0) {
    throw new IllegalArgumentException("Household budget cannot be negative");
}
    try {
        PrintWriter writer = new PrintWriter(new FileWriter(settingsFile, false));
        writer.println("tariffRate," + tariffRate);
        writer.println("householdBudget," + householdBudget);

        writer.close();

        return true;

    } catch (IOException e) {
        System.out.println("Could not save settings: " + e.getMessage());

        return false;
    }
}
   

    // returns tariffRate and householdBudget
   public double[] loadSettings(){
    double tariffRate=7.5;
    double householdBudget=5000.0;
    File file = new File(settingsFile);

    if(!file.exists()){
        saveSettings(tariffRate,householdBudget);
        double[] defaults = new double[2];
        defaults[0] = tariffRate;
        defaults[1] = householdBudget;
        return defaults;
    }

    try{
        
        Scanner s = new Scanner(file);
        
        while(s.hasNextLine()){
            String line = s.nextLine().trim();
         
            if(!line.isEmpty()){
                String [] cols =line.split(",",2);
            if(cols.length==2) {
             String key = cols[0].trim();
             String value = cols[1].trim();

          if(key.equals("tariffRate")){
           tariffRate = Double.parseDouble(value);
          }else if(key.equals("householdBudget")){
            householdBudget = Double.parseDouble(value);
          }
            }
            }
        }
    

        s.close();
    } catch (IOException e) {
        System.out.println("Could not  read the settings file: " + e.getMessage());
    } catch (NumberFormatException e) {
        System.out.println("Invalid number format in settings file: " + e.getMessage());
    }
    return new double[]{tariffRate, householdBudget};
}

    // Save and load rooms
  public boolean saveRooms(ArrayList<String[]> rooms) {

    try {
        PrintWriter writer = new PrintWriter(new FileWriter(roomsFile, false));

        for (int i = 0; i < rooms.size(); i++) {
             String[] room = rooms.get(i);
            writer.println(removeCommas(room[0]) + "," + room[1]);
        }
        writer.close();

        return true;

    } catch (IOException e) {

        System.out.println("Could not save the rooms: " + e.getMessage());

        return false;
    }
}

    public ArrayList<String[]> loadRooms() {
        ArrayList<String[]> roomList = new ArrayList<String[]>();
        File file = new File(roomsFile);



        if (!file.exists()) {
            return roomList;
        }
        try{
            Scanner s = new Scanner(file);

            while(s.hasNextLine()){
                String line=s.nextLine().trim();

                if(!line.isEmpty()){
                    String[] cols = line.split(",",2);

                if(cols.length==2){

                cols[0]=cols[0].trim();
                cols[1]=cols[1].trim(); 
                roomList.add(cols);
                   
                }
                }
            }
            s.close();

        }catch(IOException e){
            System.out.println("Could not read the rooms file: "+e.getMessage());
        }
        return roomList;
    }
       

    // Save and loads appliances

    public boolean saveAppliances(ArrayList<String[]> appliances) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(appliancesFile,false));
            for (int i = 0; i < appliances.size(); i++) {
                String[]  appliance = appliances.get(i);
                  writer.println(removeCommas(appliance[0]) + "," + removeCommas(appliance[1])
                        + "," + appliance[2]);
            }

            writer.close();
            return true;

        } catch (IOException e) {
            System.out.println("Could not save the appliances :  " + e.getMessage());

            return false;
        }
    }

    public ArrayList<String[]> loadAppliances() {
        ArrayList<String[]> applianceList = new ArrayList<String[]>();
        File file = new File(appliancesFile);

        if (!file.exists()) {

        return applianceList;
        }

        try {
            Scanner s = new Scanner(file);

            while (s.hasNextLine()) {
                  String line=s.nextLine().trim();

                if (!line.isEmpty()) {
                     String[] cols = line.split(",", 3);

                if (cols.length== 3) {
                  for (int i = 0; i < cols.length; i++) {
                    cols[i] = cols[i].trim();
                }
                applianceList.add(cols);
                }
                }
               
            }
            s.close();
        } catch (IOException e) {
            System.out.println("Could not read the  appliances file: " + e.getMessage());
        }
        return applianceList;
    }

    // Usage logs 

    public boolean appendUsageLog(String date,String roomName,String applianceName,
        double hours,double units,double cost){
    
if (hours < 0 || units < 0 || cost < 0) {
    throw new IllegalArgumentException("Hours, units and cost cannot be negative");
}

            try{
                PrintWriter writer = new PrintWriter(new FileWriter(logFile,true));
            writer.println(removeCommas(date)+","+removeCommas(roomName)+
            ","+removeCommas(applianceName)+","+hours+","+units+","+cost);

              writer.close();
                return true;
            }catch(IOException e){
                System.out.println("Could not append to the usage log: "+e.getMessage());
                return false;
            }

        }

public ArrayList<String[]> loadUsageLogs() {
        ArrayList<String[]> logList = new ArrayList<String[]>();
        File file = new File(logFile);

        if (!file.exists()) {
            return logList;
        }

        try  {
            Scanner s = new Scanner(file);
    
            while (s.hasNextLine()) {

                String line= s.nextLine().trim();
               
                if (!line.isEmpty()) {

                    String[] cols = line.split(",", 6);

                if (cols.length== 6) {

                    for (int i = 0; i < cols.length; i++) {
                    cols[i] = cols[i].trim();
                  }
                  logList.add(cols);
                }
                
                }
             
            }
            s.close();

        } catch (IOException e) {
            System.out.println("Could not read the usage log file: " + e.getMessage());
        }
        return logList;
    }

// Helper method to remove commas from text
    private String removeCommas(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ");
    }
}