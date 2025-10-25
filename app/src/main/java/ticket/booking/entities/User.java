package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String userId;
    private String name;
    private String hashedPassword;
    private List<String> bookedTicketIds;

    public User(String userId, String name, String hashedPassword, List<String> bookedTicketIds) {
        this.userId = userId;
        this.name = name;
        this.hashedPassword = hashedPassword;
        this.bookedTicketIds = bookedTicketIds != null ? bookedTicketIds : new ArrayList<>();
    }

    public User() {
        this.bookedTicketIds = new ArrayList<>();
    }

//     Getters
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public List<String> getBookedTicketIds() {
        return new ArrayList<>(bookedTicketIds);
    }

//    setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    public void setBookedTicketIds(List<String> bookedTicketIds) {
        this.bookedTicketIds = bookedTicketIds != null ? new ArrayList<>(bookedTicketIds) : new ArrayList<>();
    }

//    helpers
    public void addTicket(String ticketId) {
        if(ticketId != null && !ticketId.trim().isEmpty()){
            this.bookedTicketIds.add(ticketId);
        }
    }

    public boolean removeTicket(String ticketId) {
        return this.bookedTicketIds.remove(ticketId);
    }

    @JsonIgnore
    public void printTickets() {
        if(this.bookedTicketIds.isEmpty()){
            System.out.println("No tickets booked yet.");
            return;
        }
        System.out.println("Booked tickets: (" + this.bookedTicketIds.size() + "):");
        for (int i = 0; i < bookedTicketIds.size(); i++) {
            System.out.println((i+1) + ". " + bookedTicketIds.get(i));
        }
    }

    @Override
    public String toString() {
        return String.format("User{userId = '%s', name = '%s', tickets = '%d'}", userId, name, bookedTicketIds.size());
    }
}