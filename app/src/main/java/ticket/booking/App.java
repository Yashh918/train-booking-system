package ticket.booking;

import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.services.AuthService;
import ticket.booking.services.BookingService;
import ticket.booking.services.TrainService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class App {
    private static AuthService authService;
    private static TrainService trainService;
    private static BookingService bookingService;
    private static final Scanner scanner = new Scanner(System.in);

   public static void main(String[] args) {
       System.out.println("Welcome to Train Booking System");

       authService = new AuthService();
       trainService = new TrainService();
       bookingService = new BookingService(authService);

       try {
           showMainMenu();
       } catch (Exception e){
           System.out.println("❌ Error: " + e.getMessage());
       } finally {
           scanner.close();
       }
   }

   private static void showMainMenu() throws IOException {
       while (true) {
           System.out.println("\n=== Main Menu ===");
           System.out.println("1. Login");
           System.out.println("2. Register");
           System.out.println("3. Exit");
           System.out.println("Please choose an option");

           int choice = scanner.nextInt();
           scanner.nextLine();

           switch (choice) {
               case 1:
                   login();
                   break;

               case 2:
                   register();
                   break;

               case 3:
                   System.out.println("Thank you for using Train Booking System! 👋");
                   return;

               default:
                   System.out.println("❌ Invalid option. Please try again");
           }
       }
   }

   private static void login() throws IOException {
       System.out.println("Enter username: ");
       String username = scanner.nextLine();

       System.out.println("Enter password: ");
       String password = scanner.nextLine();

       try {
           User user = authService.login(username, password);
           System.out.println("✅ Login successful! Welcome " + user.getName());
           showUserMenu();
       } catch (IllegalArgumentException e) {
           System.out.println("❌ Login failed: " + e.getMessage());
       }
   }

   private static void register() throws IOException{
       System.out.println("Choose a username: ");
       String username = scanner.nextLine();
       System.out.println("Choose a password: ");
       String password = scanner.nextLine();

       try {
           User user = authService.register(username, password);
           System.out.println("✅ Registration successful! Welcome " + user.getName());
           showUserMenu();
       } catch (IllegalArgumentException e) {
           System.out.println("❌ Registration failed: " + e.getMessage());
       }
   }

   private static void showUserMenu() throws  IOException {
       while (true) {
           System.out.println("\n=== User Dashboard ===");
           System.out.println("1. Search trains");
           System.out.println("2. View my tickets");
           System.out.println("3. Cancel Ticket");
           System.out.println("4. Logout");
           System.out.println("Choose an option");

           int choice = scanner.nextInt();
           scanner.nextLine();

           switch (choice) {
               case 1:
                   searchTrains();
                   break;

               case 2:
                   viewMyTickets();
                   break;

               case 3:
                   cancelTicket();
                   break;

               case 4:
                   authService.logout();
                   System.out.println("✅ Logged out successfully.");
                   return;

               default:
                   System.out.println("❌ Invalid Option. Please try again");
           }
       }
   }

   private static void searchTrains() throws IOException {
       System.out.println("Enter source station: ");
       String source  = scanner.nextLine();
       System.out.println("Enter destination station: ");
       String destination = scanner.nextLine();

       List<Train> trains = trainService.searchTrains(source, destination);

       if(trains.isEmpty()) {
           System.out.println("❌ No trains found for this route.");
           return;
       }

       for(int i=0; i<trains.size(); i++) {
           Train train = trains.get(i);
           System.out.println((i+1) + ". " + train.getTrainInfo());
           System.out.println("   Stations: " + String.join("->", train.getStations()));
           System.out.println("   Available seats: " + train.getAvailableSeats());
           System.out.println();
       }

       System.out.println("Book a train ? (Enter number or 0 to cancel)");
       int trainChoice = scanner.nextInt();
       scanner.nextLine();

       if(trainChoice > 0 && trainChoice <= trains.size()) {
           bookTicket(trains.get(trainChoice - 1));
       }
   }

   private static void viewMyTickets() throws IOException{
       List<Ticket> tickets = bookingService.getUserTickets();

       if(tickets.isEmpty()){
           System.out.println("📪 You have no booked tickets.");
       }

       System.out.println("\n=== Your Tickets ===");
       for(int i=0; i<tickets.size(); i++) {
           Ticket ticket = tickets.get(i);
           System.out.println((i+1) + ". " + ticket.getTicketInfo());
       }
   }

   private static void cancelTicket() throws IOException {
       viewMyTickets();

       List<Ticket> tickets = bookingService.getUserTickets();
       if(tickets.isEmpty()){
           return;
       }

       System.out.println("Enter ticket number to cancel: ");
       int ticketChoice = scanner.nextInt();
       scanner.nextLine();

       if(ticketChoice > 0 && ticketChoice <= tickets.size()) {
           String ticketId = tickets.get(ticketChoice - 1).getTicketId();

           try {
               boolean cancelled = bookingService.cancelTicket(ticketId);
               if(cancelled) {
                   System.out.println("✅ Ticket cancelled successfully!");
               }
           } catch (Exception e) {
               System.out.println("❌ Cancellation failed: " + e.getMessage());
           }
       } else {
           System.out.println("❌ Invalid ticket number.");
       }
   }

   private static void bookTicket(Train train) {
       System.out.println("\nBooking ticker for: " + train.getTrainInfo());

       System.out.println("Enter travel date (YYYY-MM-DD): ");
       String dateStr = scanner.nextLine();
       LocalDate travelDate = LocalDate.parse(dateStr);

       System.out.println("Enter seat number (e.g, A1, B2): ");
       String seatNumber = scanner.nextLine();

       try {
           Ticket ticket = bookingService.bookTicket(
                   train.getTrainId(),
                   train.getStations().getFirst(),
                   train.getStations().getLast(),
                   travelDate,
                   seatNumber
           );

           System.out.println("✅ Ticket booked successfully!");
           System.out.println("🎫 Ticket ID: " + ticket.getTicketId());
           System.out.println("🧳 "+ ticket.getSource() + " -> " + ticket.getDestination());
           System.out.println("📅 " + ticket.getDateOfTravel());
           System.out.println("💺 " + ticket.getSeatNumber());

       } catch (Exception e) {
           System.out.println("❌ Booking failed: " + e.getMessage());
       }
   }
}
