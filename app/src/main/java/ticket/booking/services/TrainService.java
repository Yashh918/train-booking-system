package ticket.booking.services;

import ticket.booking.data.TrainRepository;
import ticket.booking.entities.Train;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TrainService {
    private final TrainRepository trainRepository;

    public TrainService() {
        trainRepository = new TrainRepository();
    }

    public List<Train> getAllTrains() throws IOException {
        return trainRepository.loadTrains();
    }

    public Train getTrainById(String trainId) throws IOException {
        return trainRepository.findTrainById(trainId)
                .orElseThrow(() -> new IllegalArgumentException("Train not found with ID: " + trainId));
    }

    public List<Train> searchTrains(String source, String destination) throws IOException {
        List<Train> allTrains = trainRepository.loadTrains();

        return allTrains.stream()
                .filter(train -> {
                    List<String> stations = train.getStations();
                    int sourceIndex = stations.indexOf(source);
                    int destinationIndex = stations.indexOf(destination);

                    return sourceIndex != -1 &&
                            destinationIndex != -1 &&
                            sourceIndex < destinationIndex;
                })
                .collect(Collectors.toList());
    }

    public List<Train> getTrainsByStation(String station) throws IOException {
        return trainRepository.findTrainsByStation(station);
    }

    public int getAvailableSeatCount(String trainId) throws IOException {
        Train train = getTrainById(trainId);
        return train.getAvailableSeats();
    }
}
