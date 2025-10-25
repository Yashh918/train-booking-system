package ticket.booking.tests;

import ticket.booking.data.TicketRepository;
import ticket.booking.data.TrainRepository;
import ticket.booking.data.UserRepository;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class RepositoryTest {
    public static void main(String[] args) {
        System.out.println("=== Testing Repositories ===\n");

        try {
            testUserRepository();
            testTrainRepository();
            testTicketRepository();

            System.out.println("\nAll tests passed");
        } catch(Exception e) {
            System.out.println("\nTest failed ,,,, " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testUserRepository() throws IOException {
        System.out.println("\n--- Testing UserRepository ---");
        UserRepository userRepo = new UserRepository();

        List<User> users = userRepo.loadUsers();
        System.out.printf("Loaded %d users%n", users.size());

//        Test finding user by id
        Optional<User> user = userRepo.findUserById("user-1");
        if(user.isPresent()){
            System.out.printf("Found user by id: %s%n", user.get().getName());
        } else {
            System.out.println("User not found");
        }

//        Test finding user by name
        Optional<User> user2 = userRepo.findUserByName("john_doe");
        if(user2.isPresent()) {
            System.out.printf("Found user by name: %s%n", user2.get().getUserId());
        } else {
            System.out.println("User not found");
        }
    }

    private static void testTrainRepository() throws IOException {
        System.out.println("\n---Testing TrainRepository---");
        TrainRepository trainRepo = new TrainRepository();

        List<Train> trains = trainRepo.loadTrains();
        System.out.printf("Loaded %d trains%n", trains.size());

//        Test finding train by id
        Optional<Train> train = trainRepo.findTrainById("train-1");
        if(train.isPresent()) {
            System.out.printf("Found train by id: %s%n", train.get().getTrainName());
        } else {
            System.out.println("Train not found");
        }

//        Test finding trains by station
        List<Train> trainsByStation = trainRepo.findTrainsByStation("Station A");
        System.out.printf("Found %d trains stopping at station A%n", trainsByStation.size());
    }

    private static void testTicketRepository() throws IOException {
        System.out.println("\n---Testing TicketRepository---");
        TicketRepository ticketRepo = new TicketRepository();

        List<Ticket> tickets = ticketRepo.loadTickets();
        System.out.printf("Loaded %d tickets%n",  tickets.size());

//        Test finding ticket by id
        Optional<Ticket> ticket = ticketRepo.findTicketById("ticket-1");
        if(ticket.isPresent()) {
            System.out.printf("Found ticket by id: %s%n", ticket.get().getTicketId());
        } else {
            System.out.println("Ticket not found");
        }

//        Test finding tickets by userId
        List<Ticket> ticket2 = ticketRepo.findTicketsByUserId("user-1");
        System.out.printf("Found %d tickets for userId: %s%n", ticket2.size(), ticket2.getFirst().getUserId());

//        Test finding tickets by trainId
        List<Ticket> ticket3 = ticketRepo.findTicketsByTrainId("train-1");
        System.out.printf("Found %d tickets for trainId: %s%n", ticket3.size(), ticket3.getFirst().getTicketId());
    }
}
