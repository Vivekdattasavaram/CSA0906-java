import java.util.Scanner;

public class RailwayBooking {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int trainNo[] = {101,102,103,104,105};
        String trainName[] = {"Express","SuperFast","Intercity","Rajdhani","Shatabdi"};
        int seats[] = {50,40,60,30,45};
        double fare[] = {500,800,600,1000,700};
        int choice, pnr = 1000;
        do {
            System.out.println("\n1.View Trains");
            System.out.println("2.Book Ticket");
            System.out.println("3.Cancel Ticket");
            System.out.println("4.Seat Availability");
            System.out.println("5.Exit");
            System.out.print("Choice: ");
            choice = sc.nextInt();
            switch(choice) {
                case 1:
                    for(int i=0;i<5;i++)
                        System.out.println(trainNo[i]+" "+trainName[i]+" Seats:"+seats[i]+" Fare:"+fare[i]);
                    break;
                case 2:
                    System.out.print("Train Number: ");
                    int t = sc.nextInt();
                    int i;
                    for(i=0;i<5;i++)
                        if(trainNo[i]==t) break;
                    if(i==5){
                        System.out.println("Invalid Train");
                        break;
                    }
                    System.out.print("Passengers: ");
                    int p = sc.nextInt();
                    if(p>seats[i]){
                        System.out.println("Seats Not Available");
                        break;
                    }
                    double total = 0;
                    for(int j=1;j<=p;j++){
                        System.out.print("Age: ");
                        int age = sc.nextInt();
                        if(age>=60){
                            total += fare[i]*0.5;
                            System.out.println("50% Concession");
                        }
                        else if(age<12){
                            total += fare[i]*0.75;
                            System.out.println("25% Concession");
                        }
                        else
                            total += fare[i];
                    }
                    seats[i]-=p;
                    pnr++;
                    System.out.println("PNR: "+pnr);
                    System.out.println("Fare: "+total);
                    System.out.println("Remaining Seats: "+seats[i]);
                    break;
                case 3:
                    System.out.print("Enter PNR: ");
                    sc.nextInt();
                    System.out.println("Ticket Cancelled");
                    System.out.println("Refund: 90%");
                    break;
                case 4:
                    for(i=0;i<5;i++)
                        System.out.println(trainNo[i]+" Seats: "+seats[i]);
                    break;
                case 5:
                    System.out.println("Thank You");
                    break;
                default:
                    System.out.println("Invalid Choice");
            }

        } while(choice!=5);
        sc.close();
    }
}