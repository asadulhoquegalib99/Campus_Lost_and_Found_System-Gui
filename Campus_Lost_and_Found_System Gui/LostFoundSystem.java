import java.io.*;
import java.util.*;

public class LostFoundSystem {
    private ArrayList<User> users = new ArrayList<>();
    private ArrayList<Item> items = new ArrayList<>();
    private ArrayList<Claim> claims = new ArrayList<>();
    private User currentUser = null;

    public LostFoundSystem() {
        
        users.add(new Admin("admin", "Admin123#", "Campus Admin", "admin@ustc.edu", "01700000000"));
        loadFromFile();
    }

    public User getCurrentUser() { return currentUser; }
    public ArrayList<Item> getItems() { return items; }
    public ArrayList<Claim> getClaims() { return claims; }

    public boolean login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                currentUser = u;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean registerStudent(String uname, String pass, String name, String email, String phone, String sid) {
        for (User u : users) {
            if (u.getUsername().equals(uname)) return false; 
        }
        users.add(new Student(uname, pass, name, email, phone, sid));
        saveToFile();
        return true;
    }

    public User findUserForRecovery(String uname, String email) {
        for (User u : users) {
            if (u.getUsername().equals(uname) && u.getEmail().equals(email)) {
                return u;
            }
        }
        return null;
    }

    public void resetPassword(User u, String newPass) {
        u.setPassword(newPass);
        saveToFile();
    }

    public void reportLostItem(String name, String cat, String loc, String date, String desc) {
        int id = items.size() + 1;
        items.add(new LostItem(id, name, cat, loc, date, desc, currentUser.getUsername()));
        saveToFile();
    }

    public void reportFoundItem(String name, String cat, String loc, String date, String desc, String custody) {
        int id = items.size() + 1;
        items.add(new FoundItem(id, name, cat, loc, date, desc, currentUser.getUsername(), custody));
        saveToFile();
    }

    public String getSmartMatches() {
        StringBuilder sb = new StringBuilder();
        for (Item lost : items) {
            if (lost instanceof LostItem && lost.getStatus().equals("LOST")) {
                for (Item found : items) {
                    if (found instanceof FoundItem && found.getStatus().equals("FOUND")) {
                        if (lost.getCategory().equalsIgnoreCase(found.getCategory()) &&
                            lost.getName().equalsIgnoreCase(found.getName())) {
                            sb.append("Match Found! Lost ID: ").append(lost.getId())
                              .append(" (").append(lost.getName()).append(") <-> Found ID: ")
                              .append(found.getId()).append("\n");
                        }
                    }
                }
            }
        }
        return sb.length() == 0 ? "No matching items found." : sb.toString();
    }

    public boolean submitClaim(int itemId, String proof) {
        for (Item i : items) {
            if (i.getId() == itemId && i.getStatus().equals("FOUND")) {
                int claimId = claims.size() + 1;
                claims.add(new Claim(claimId, itemId, currentUser.getUsername(), proof));
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public String approveClaim(int claimId) {
        for (Claim c : claims) {
            if (c.getClaimId() == claimId && c.getStatus().equals("PENDING")) {
                c.approve();
                for (Item i : items) {
                    if (i.getId() == c.getItemId()) {
                        i.setStatus("RETURNED");
                        if (i instanceof FoundItem) {
                            ((FoundItem) i).setCustody("Returned to Owner");
                        }
                    }
                }
                saveToFile();
                Notification n = new Notification(c.getClaimantUsername(), "Your claim #" + claimId + " is APPROVED!");
                n.sendNotification();
                return "Claim Approved & Item Returned! Notification sent to " + c.getClaimantUsername();
            }
        }
        return "Pending Claim ID not found!";
    }

    public int[] getSummaryCounts() {
        int lost = 0, found = 0, returned = 0;
        for (Item i : items) {
            if (i.getStatus().equals("LOST")) lost++;
            else if (i.getStatus().equals("FOUND")) found++;
            else if (i.getStatus().equals("RETURNED")) returned++;
        }
        return new int[]{users.size(), lost, found, returned};
    }

    public void saveToFile() {
        try {
            PrintWriter userWriter = new PrintWriter(new FileWriter("users.txt"));
            for (User u : users) {
                if (u instanceof Student) {
                    Student s = (Student) u;
                    userWriter.println(s.getUsername() + "," + s.getPassword() + "," + s.getFullName() + "," + s.getEmail() + "," + s.getPhone() + "," + s.getStudentId());
                }
            }
            userWriter.close();

            PrintWriter itemWriter = new PrintWriter(new FileWriter("items.txt"));
            for (Item i : items) {
                String type = (i instanceof LostItem) ? "LOST" : "FOUND";
                String custody = (i instanceof FoundItem) ? ((FoundItem) i).getCustody() : "N/A";
                itemWriter.println(type + "," + i.getId() + "," + i.getName() + "," + i.getCategory() + "," + i.getLocation() + "," + i.getDate() + "," + i.getDescription() + "," + i.getReportedBy() + "," + i.getStatus() + "," + custody);
            }
            itemWriter.close();

            PrintWriter claimWriter = new PrintWriter(new FileWriter("claims.txt"));
            for (Claim c : claims) {
                claimWriter.println(c.getClaimId() + "," + c.getItemId() + "," + c.getClaimantUsername() + "," + c.getProofDetails() + "," + c.getStatus());
            }
            claimWriter.close();
        } catch (Exception e) {
            System.out.println("Save Error: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        try {
            File uFile = new File("users.txt");
            if (uFile.exists()) {
                Scanner sc = new Scanner(uFile);
                while (sc.hasNextLine()) {
                    String[] p = sc.nextLine().split(",");
                    if (p.length >= 6) users.add(new Student(p[0], p[1], p[2], p[3], p[4], p[5]));
                }
                sc.close();
            }

            File iFile = new File("items.txt");
            if (iFile.exists()) {
                Scanner sc = new Scanner(iFile);
                while (sc.hasNextLine()) {
                    String[] p = sc.nextLine().split(",");
                    if (p.length >= 9) {
                        if (p[0].equals("LOST")) {
                            Item item = new LostItem(Integer.parseInt(p[1]), p[2], p[3], p[4], p[5], p[6], p[7]);
                            item.setStatus(p[8]);
                            items.add(item);
                        } else {
                            String custody = (p.length >= 10) ? p[9] : "With Finder";
                            Item item = new FoundItem(Integer.parseInt(p[1]), p[2], p[3], p[4], p[5], p[6], p[7], custody);
                            item.setStatus(p[8]);
                            items.add(item);
                        }
                    }
                }
                sc.close();
            }

            File cFile = new File("claims.txt");
            if (cFile.exists()) {
                Scanner sc = new Scanner(cFile);
                while (sc.hasNextLine()) {
                    String[] p = sc.nextLine().split(",");
                    if (p.length >= 5) {
                        Claim c = new Claim(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2], p[3]);
                        c.setStatus(p[4]);
                        claims.add(c);
                    }
                }
                sc.close();
            }
        } catch (Exception e) {
            System.out.println("Load Error: " + e.getMessage());
        }
    }
}