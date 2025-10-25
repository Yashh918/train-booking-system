package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;

public class Ticket {
    private String ticketId;
    private String userId;
    private String trainId;
    private String source;
    private String destination;
    private LocalDate dateOfTravel;
    private String seatNumber;

    public Ticket(String ticketId, String userId, String trainId, String source, String destination, LocalDate dateOfTravel, String seatNumber){
        this.ticketId = ticketId;
        this.userId = userId;
        this.trainId = trainId;
        this.source = source;
        this.destination = destination;
        this.dateOfTravel = dateOfTravel;
        this.seatNumber = seatNumber;
    }

    public Ticket() {}

//    getters
    public String getTicketId() {
        return ticketId;
    }

    public String getUserId() {
        return userId;
    }

    public String getTrainId() {
        return trainId;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDateOfTravel() {
        return dateOfTravel;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

//    setters
    public void setTicketId(String ticketId){
        this.ticketId = ticketId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public void setDateOfTravel(LocalDate dateOfTravel) {
        this.dateOfTravel = dateOfTravel;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

//    helpers
    @JsonIgnore
    public String getTicketInfo() {
        return String.format("Ticket ID: %s belongs to User %s traveling through Train %s from %s to %s on %s", ticketId, userId, trainId, source, destination, dateOfTravel);
    }

    @Override
    public String toString() {
        return String.format("Ticket{ticketId = '%s', userId = '%s', trainId = '%s', source = '%s', destination = '%s', dateOfTravel = '%s', seatNumber = '%s'}", ticketId, userId, trainId, source, destination, dateOfTravel, seatNumber);
    }
}
