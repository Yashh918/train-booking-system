package ticket.booking.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrainRepository {
    private static final String TRAINS_PATH = "app/src/main/java/ticket/booking/localDb/trains.json";
    private final ObjectMapper objectMapper;

    public TrainRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    public List<Train> loadTrains() throws IOException {
        File trainsFile = new File(TRAINS_PATH);
        if(!trainsFile.exists()){
            return new ArrayList<>();
        }
        return objectMapper.readValue(trainsFile, new TypeReference<List<Train>>() {});
    }

    public void saveTrains(List<Train> trains) throws IOException {
        File trainsFile = new File(TRAINS_PATH);
        trainsFile.getParentFile().mkdirs();
        objectMapper.writeValue(trainsFile, trains);
    }

    public Optional<Train> findTrainById(String trainId) throws IOException{
        List<Train> trains = loadTrains();
        return trains.stream()
                .filter(train -> train.getTrainId().equals(trainId))
                .findFirst();
    }

    public Optional<Train> findTrainByName(String name) throws IOException {
        List<Train> trains = loadTrains();
        return trains.stream()
                .filter(train -> train.getTrainName().equals(name))
                .findFirst();
    }

    public List<Train> findTrainsByStation(String station) throws IOException {
        List<Train> trains = loadTrains();
        return trains.stream()
                .filter(train -> train.getStations().contains(station))
                .collect(Collectors.toList());
    }
}