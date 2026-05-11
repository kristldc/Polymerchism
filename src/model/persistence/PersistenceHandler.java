package model.persistence;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PersistenceHandler {
//static methods since the class is mostly used for its methods
    // path to the users data file 
    //private static final String FILE_PATH = "users.txt";
   
    //this method reads all users from users.txt 
    public static List<User> loadUsers(String FILE_PATH) {
        List<User> users = new ArrayList<>();
        File file = new File(FILE_PATH);

        // if file doesn't exist yet, return empty list
        if (!file.exists()) return users;

        // //wraps FileReader with a buffer (reads chunks of data at once instead of one character at a time)
        // try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
        //     //stores each line
        // 	String line;
        //     while ((line = reader.readLine()) != null) {
        //         line = line.trim();
        //         //if the line is blank after trimming, skip it
        //         if (line.isEmpty()) continue;

        //         // split 7 fields by comma 
        //         String[] parts = line.split(",", 7);
        //         if (parts.length < 7) continue; // skip malformed lines

        //         String username     = parts[0];
        //         String email        = parts[1];
        //         String firstName    = parts[2];
        //         String middleName   = parts[3]; // may be empty string
        //         String lastName     = parts[4];
        //         String userType     = parts[5];
        //         String password     = parts[6];

        //         //creates a new user object with parsed values and adds it to list
        //         users.add(new User(username, email, firstName,
        //                            middleName, lastName, userType, password));
        //     }
        // //catches any file-reading errors 
        // } catch (IOException e) {
        //     System.err.println("Error reading users.txt: " + e.getMessage());
        // }

        // //return the populated list
        // return users;
    }

 
    
    //writes all users to users.txt, overwriting existing content
    public static void saveUsers(List<User> users, String FILE_PATH) {
    	// //wraps FileWriter with a buffer for efficient writing
     //    try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
     //        //iterates through every User object in the list
     //    	for (User user : users) {
     //    		//returns the CSV-formatted string
     //            writer.write(user.toString());
     //            //writes that string to the file
     //            writer.newLine();
     //        }
     //    } catch (IOException e) {
     //        System.err.println("Error writing users.txt: " + e.getMessage());
     //    }
    }
}
