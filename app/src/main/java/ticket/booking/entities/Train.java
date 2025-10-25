package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Train {
    private String trainId;
    private String trainName;
    private List<String> stations;
    private Map<String, String> stationTimes;
    private List<List<Integer>> seats;

    public Train(String trainId, String trainName, List<List<Integer>> seats, Map<String, String> stationTimes, List<String> stations) {
        this.trainId = trainId;
        this.trainName = trainName;
        this.stations = stations != null ? stations : new ArrayList<>();
        this.stationTimes = stationTimes != null ? stationTimes : new HashMap<>();
        this.seats = initializeSeats(seats);
    }

    public Train() {
        this.stations = new ArrayList<>();
        this.stationTimes = new HashMap<>();
        this.seats = new ArrayList<>();
    }

    private List<List<Integer>> initializeSeats(List<List<Integer>> seats) {
        if(seats == null) return new ArrayList<>();

        List<List<Integer>> copy = new ArrayList<>();
        for(List<Integer> row : seats){
            copy.add(new ArrayList<>(row));
        }

        return copy;
    }

//    getter
    public String getTrainId() {
        return trainId;
    }

    public String getTrainName() {
        return trainName;
    }

    public List<String> getStations() {
        return new ArrayList<>(stations);
    }

    public Map<String, String> getStationTimes() {
        return new HashMap<>(stationTimes) ;
    }

    public List<List<Integer>> getSeats() {
        return initializeSeats(seats);
    }

//    setter
    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }

    public void setStations(List<String> stations) {
        this.stations = stations != null ? stations : new ArrayList<>();
    }

    public void setStationTimes(Map<String, String> stationTimes) {
        this.stationTimes = stationTimes != null ? stationTimes : new HashMap<>();
    }

    public void setSeats(List<List<Integer>> seats) {
        this.seats = initializeSeats(seats);
    }

//    helpers
    @JsonIgnore
    public String getTrainInfo() {
        return String.format("Train ID: %s, Name: %s, Stations: %d, Available Seats: %d", trainId, trainName, stations.size(), getAvailableSeats());
    }

    public boolean addStation(String station, String time) {
        if(station != null && !station.trim().isEmpty()){
            if(!stations.contains(station)) {
                stations.add(station);
            }

            if(time != null && !time.trim().isEmpty()){
                stationTimes.put(station, time);
            }

            return true;
        }
        return false;
    }

    public boolean removeStation(String station) {
        if(station != null && stations.contains(station)) {
            stations.remove(station);
            stationTimes.remove(station);
            return true;
        }
        return false;
    }

    @JsonIgnore
    public String getStationTime(String station) {
        if(station != null && stations.contains(station)) {
            return stationTimes.get(station);
        }
        return null;
    }

    @JsonIgnore
    public int getAvailableSeats() {
        int count = 0;
        for(List<Integer> row : seats){
            for(int seat : row) {
                if( seat == 0) count++;
            }
        }

        return count;
    }

    public boolean bookSeat(int row, int col) {
        if(isValidSeat(row, col) && seats.get(row).get(col) == 0) {
            seats.get(row).set(col, 1);
            return true;
        }
        return false;
    }

    public boolean releaseSeat(int row, int col) {
        if(isValidSeat(row, col) && seats.get(row).get(col) == 1) {
            seats.get(row).set(col, 0);
            return true;
        }
        return false;
    }

    private boolean isValidSeat(int row, int col) {
        return row >= 0 && row < seats.size() && col >= 0 && col < seats.get(row).size();
    }

    @Override
    public String toString() {
        return String.format("Train{id = '%s',  name = '%s', stations = %d, seats = %dx%d}", trainId, trainName, stations.size(), seats.size(), seats.isEmpty() ? 0 : seats.getFirst().size());
    }
}
