package src;
import java.util.Scanner; 
public class PCManagement {
    public void managePCs() {
        String PCName;
        int PCID;
        String PCSpecs;
        String PCType;
        String PCStatus;
        double HourlyRate;
        Scanner sc = new Scanner(System.in);
        int choice;
        do{
            System.out.println("Customer Management:");
            System.out.println("1. Add PC");
            System.out.println("2. Search PC");
            System.out.println("3. Display PCs");
            System.out.println("4. Update PCs Status");
            System.out.println("5. Return to Main Menu");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
        }while(choice!=5);{
        }
    }
    
}
