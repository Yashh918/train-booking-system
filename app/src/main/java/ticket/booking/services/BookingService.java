package ticket.booking.services;

import ticket.booking.data.TicketRepository;
import ticket.booking.data.TrainRepository;
import ticket.booking.data.UserRepository;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingService {
    private final TicketRepository ticketRepository;
    private final TrainRepository trainRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    private boolean usersChanged = false;
    private boolean trainsChanged = false;
    private boolean ticketsChanged = false;
    private final List<Ticket> newTickets = new ArrayList<>();
    private final List<String> deletedTicketIds = new ArrayList<>();

    public BookingService(AuthService authService) {
        this.ticketRepository = new TicketRepository();
        this.trainRepository = new TrainRepository();
        this.userRepository = new UserRepository();
        this.authService = authService;
    }

    public Ticket bookTicket(String trainId, String source, String destination, LocalDate travelDate, String seatNumber) throws IOException {
        if(!authService.isLoggedIn()) {
            throw new IllegalStateException("Please login to book tickets.");
        }

        User currentUser = authService.getCurrentUser();

        Train train = trainRepository.findTrainById(trainId)
                .orElseThrow(() -> new IllegalArgumentException("Train not found: " + trainId));

        validateStations(train, source, destination);

        validateAndBookSeat(train, seatNumber);

        Ticket ticket = createTicket(currentUser.getUserId(), trainId, source, destination, travelDate, seatNumber);

        updateUserBookedTickets(currentUser, ticket.getTicketId());

        saveAllChanges(currentUser, train);

        return ticket;
    }

    public Boolean cancelTicket(String ticketId) throws IOException {
        if(!authService.isLoggedIn()) {
            throw new IllegalStateException("Pleases login to cancel your booking.");
        }

        Ticket ticket = ticketRepository.findTicketById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));

        User currentUser = authService.getCurrentUser();

        if(!ticket.getUserId().equals(currentUser.getUserId())) {
            throw new IllegalArgumentException("You can only cancel your own tickets");
        }

        Train train = trainRepository.findTrainById(ticket.getTrainId())
                .orElseThrow(() -> new IllegalArgumentException("Train not found: " + ticket.getTrainId()));

        releaseSeat(train, ticket);

        removeTicketFromUser(currentUser, ticketId);

        saveAllChanges(currentUser, train);

        return true;
    }

    public List<Ticket> getUserTickets() throws IOException {
        if(!authService.isLoggedIn()) {
            throw new IllegalStateException("Please login to fetch your tickets");
        }

        User currentUser = authService.getCurrentUser();

        return ticketRepository.findTicketsByUserId(currentUser.getUserId());
    }

    private void validateStations(Train train, String source, String destination){
        List<String> stations = train.getStations();

        if(!stations.contains(source)) {
            throw new IllegalStateException("Source station not found in train route: " + source);
        }

        if(!stations.contains(destination)) {
            throw new IllegalStateException("Destination station not found in train route: " + destination);
        }

        int sourceIndex = stations.indexOf(source);
        int destinationIndex = stations.indexOf(destination);

        if(sourceIndex >= destinationIndex) {
            throw new IllegalArgumentException("Destination must come after source in train route");
        }
    }

    private void validateAndBookSeat(Train train, String seatNumber){
        int[] coordinates = parseSeatNumber(seatNumber);
        int row = coordinates[0];
        int col = coordinates[1];

        if(!train.bookSeat(row, col)) {
            throw new IllegalArgumentException("Seat " + seatNumber + " is not available.");
        }

        trainsChanged = true;
    }

    private void releaseSeat(Train train, Ticket ticket) throws IOException {
        int[] coordinates = parseSeatNumber(ticket.getSeatNumber());
        int row = coordinates[0];
        int col = coordinates[1];

        train.releaseSeat(row, col);

        trainsChanged = true;
    }

    private Ticket createTicket(String userId, String trainId, String source, String destination, LocalDate travelDate, String seatNumber) {
        Ticket ticket = new Ticket();
        ticket.setTicketId(UUID.randomUUID().toString());
        ticket.setUserId(userId);
        ticket.setTrainId(trainId);
        ticket.setSource(source);
        ticket.setDestination(destination);
        ticket.setDateOfTravel(travelDate);
        ticket.setSeatNumber(seatNumber);

        newTickets.add(ticket);
        ticketsChanged = true;
        return ticket;
    }

    private void updateUserBookedTickets(User user, String ticketId){
        user.addTicket(ticketId);
        usersChanged = true;
    }

    private void removeTicketFromUser(User user, String ticketId) {
        user.removeTicket(ticketId);
        usersChanged = true;
        deletedTicketIds.add(ticketId);
        ticketsChanged = true;
    }

    private int[] parseSeatNumber(String seatNumber) {
        try {
            char rowChar = seatNumber.charAt(0);
            String colStr = seatNumber.substring(1);

            int row = rowChar - 'A';
            int col = Integer.parseInt(colStr) - 1;

            return new int[] {row, col};
        }
        catch (Exception e) {
            throw new IllegalArgumentException("Invalid seat format: " + seatNumber + ". Expected format like A1, B2 etc.");
        }
    }

    private void saveAllChanges(User user, Train train) throws IOException {
        try {
            if (ticketsChanged) {
                saveTickets();
            }

            if(usersChanged) {
                saveUsers(user);
            }

            if(trainsChanged) {
                saveTrains(train);
            }

            resetChangeTracking();
        } catch (IOException e) {
            resetChangeTracking();
            throw new IOException("Failed to save changes: " + e.getMessage(), e);
        }
    }

    private void saveTickets() throws IOException {
        List<Ticket> allTickets = ticketRepository.loadTickets();

        allTickets.removeIf(ticket -> deletedTicketIds.contains(ticket.getTicketId()));
        allTickets.addAll(newTickets);

        ticketRepository.saveTickets(allTickets);
    }

    private void saveUsers(User currentUser) throws IOException {
        List<User> allUsers = userRepository.loadUsers();

        for (int i=0; i<allUsers.size(); ++i) {
            if (allUsers.get(i).getUserId().equals(currentUser.getUserId())) {
                allUsers.set(i, currentUser);

                if(authService.isLoggedIn()){
                    authService.getCurrentUser().setBookedTicketIds(currentUser.getBookedTicketIds());
                }
                break;
            }
        }

        userRepository.saveUsers(allUsers);
    }

    private void saveTrains(Train currentTrain) throws IOException {
        List<Train> allTrains = trainRepository.loadTrains();

        for (int i=0; i<allTrains.size(); ++i) {
            if (allTrains.get(i).getTrainId().equals(currentTrain.getTrainId())) {
                allTrains.set(i, currentTrain);
                break;
            }
        }

        trainRepository.saveTrains(allTrains);
    }

    private void resetChangeTracking() {
        usersChanged = false;
        trainsChanged = false;
        ticketsChanged = false;
        newTickets.clear();
        deletedTicketIds.clear();
    }
}
