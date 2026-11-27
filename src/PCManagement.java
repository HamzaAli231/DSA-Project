package src;
import java.util.Scanner; 
public class PCManagement {
    int count = 0;
    String PCName;
    int PCID;
    String PCSpecs;
    String PCType;
    String PCStatus;
    double HourlyRate;
    PCManagement[] pcs = new PCManagement[1000];

    public void setPCDetails(String PCName, int PCID, String PCSpecs, String PCType, String PCStatus, double HourlyRate) {
        this.PCName = PCName;
        this.PCID = PCID;
        this.PCSpecs = PCSpecs;
        this.PCType = PCType;
        this.PCStatus = PCStatus;
        this.HourlyRate = HourlyRate;
    }
    public void managePCs() {
        Scanner sc = new Scanner(System.in);
        int choice;
        if (count >= pcs.length) {
            System.out.println("Maximum PC records reached. Cannot add more.");
            return;
        }
        do{
            System.out.println("Customer Management:");
            System.out.println("1. Add PC");
            System.out.println("2. Search PC");
            System.out.println("3. Display PCs");
            System.out.println("4. Update PCs Status");
            System.out.println("5. Return to Main Menu");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            if (choice == 1) {
                addPC();
            } else if (choice == 2) {
                searchPC();
            } else if (choice == 3) {
                displayPCs();
            } else if (choice == 4) {
                updatePCStatus();
            } else {
                System.out.println("Invalid choice.");
            }
        }  while (choice != 5);
    }
    public void addPC() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter PC Name: ");
        String PCName = sc.nextLine();
        System.out.print("Enter PC ID: ");
        int PCID = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter PC Specs: ");
        String PCSpecs = sc.nextLine();
        System.out.print("Enter PC Type: ");
        String PCType = sc.nextLine();
        System.out.print("Enter PC Status: ");
        String PCStatus = sc.nextLine();
        System.out.print("Enter Hourly Rate: ");
        double HourlyRate = sc.nextDouble();

        PCManagement newPC = new PCManagement();
        newPC.setPCDetails(PCName, PCID, PCSpecs, PCType, PCStatus, HourlyRate);
        pcs[count] = newPC;
        count++;
    }
    public void searchPC() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter PC ID to search: ");
        int searchPCID = sc.nextInt();
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (pcs[i].PCID == searchPCID) {
                System.out.println("PC Found:");
                System.out.println("PC Name: " + pcs[i].PCName);
                System.out.println("PC ID: " + pcs[i].PCID);
                System.out.println("PC Specs: " + pcs[i].PCSpecs);
                System.out.println("PC Type: " + pcs[i].PCType);
                System.out.println("PC Status: " + pcs[i].PCStatus);
                System.out.println("Hourly Rate: " + pcs[i].HourlyRate);
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("PC with ID " + searchPCID + " not found.");
        }
    }
    public void displayPCs() {
        if (count == 0) {
            System.out.println("No PCs available.");
            return;
        }
        System.out.println("List of PCs:");
        for (int i = 0; i < count; i++) {
            System.out.println("PC Name: " + pcs[i].PCName);
            System.out.println("PC ID: " + pcs[i].PCID);
            System.out.println("PC Specs: " + pcs[i].PCSpecs);
            System.out.println("PC Type: " + pcs[i].PCType);
            System.out.println("PC Status: " + pcs[i].PCStatus);
            System.out.println("Hourly Rate: " + pcs[i].HourlyRate);
        }
    }
    public void updatePCStatus() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter PC ID to update status: ");
        int updatePCID = sc.nextInt();
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (pcs[i].PCID == updatePCID) {
                System.out.print("Enter new status for PC ID " + updatePCID + ": ");
                sc.nextLine();
                String newStatus = sc.nextLine();
                pcs[i].PCStatus = newStatus;
                System.out.println("PC status updated successfully.");
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("PC with ID " + updatePCID + " not found.");
        }
    }
}
