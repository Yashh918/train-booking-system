package ticket.booking.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;

import javax.swing.text.html.Option;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TicketRepository {
    private static final String TICKETS_PATH = "app/src/main/java/ticket/booking/localDb/tickets.json";
    private final ObjectMapper objectMapper;

    public TicketRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    public List<Ticket> loadTickets() throws IOException {
        File ticketsFile = new File(TICKETS_PATH);
        if(!ticketsFile.exists()){
            return new ArrayList<>();
        }
        return objectMapper.readValue(ticketsFile, new TypeReference<List<Ticket>>() {});
    }

    public void saveTickets(List<Ticket> tickets) throws IOException {
        File ticketsFile = new File(TICKETS_PATH);
        ticketsFile.getParentFile().mkdirs();
        objectMapper.writeValue(ticketsFile, tickets);
    }

    public Optional<Ticket> findTicketById (String ticketId) throws IOException {
        List<Ticket> tickets = loadTickets();
        return tickets.stream()
                .filter(ticket -> ticket.getTicketId().equals(ticketId))
                .findFirst();
    }

    public List<Ticket> findTicketsByUserId (String userId) throws IOException {
        List<Ticket> tickets = loadTickets();
        return tickets.stream()
                .filter(ticket -> ticket.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Ticket> findTicketsByTrainId(String trainId) throws IOException {
        List<Ticket> tickets = loadTickets();
        return tickets.stream()
                .filter(ticket -> ticket.getTrainId().equals(trainId))
                .collect(Collectors.toList());
    }
}
