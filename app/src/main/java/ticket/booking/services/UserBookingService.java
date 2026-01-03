package ticket.booking.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {

    private User user;

    private List<User> userList;

    private ObjectMapper objectMapper=new ObjectMapper();


    private final String USER_PATH="app/src/main/java/ticket/booking/localDb/users.json";

    public UserBookingService(User user1) throws IOException {
        this.user=user1;
        loadUsers();
       }
    public UserBookingService() {
    }
    public void init() throws IOException {
        loadUsers();
    }
    public List<User> loadUsers() throws IOException {

        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("localDb/users.json");

        if (is == null) {
            throw new FileNotFoundException("users.json not found");
        }

        List<User> users = objectMapper.readValue(
                is,
                new TypeReference<List<User>>() {}
        );

        System.out.println("Loaded users: " + users);
        return users;
    }

    public Boolean login(){
        Optional<User> foundUser= userList.stream().filter(user1 ->
        {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashPassword());
        }).findFirst();

        return foundUser.isPresent();
    }

    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch(IOException e){
            return Boolean.FALSE;
        }

    }

    private void saveUserListToFile() throws IOException {
        File userFile= new File(USER_PATH);
        objectMapper.writeValue(userFile,userList);
    }

    //json--> Object(User) --> Deserialize
    //Object(User)-->json --->Serialization

    public void fetchBooking(){
        user.printTickets();
    }
    public List<List<Integer>> fetchSeat(Train train){
        return train.getSeats();
    }

    public Boolean cancleBooking(String ticketId){
        if(ticketId==null || ticketId.isEmpty()){
            System.out.println("Ticket ID cannot be null or empty");
            return Boolean.FALSE;
        }
        boolean removed=user.getTicketsBooked().removeIf(ticket->ticket.getTicketId().equals(ticketId));
        if(removed){
            System.out.println("Ticket with ID "+ ticketId + "has been cancelled");
            return Boolean.TRUE;
        }
        else {
            System.out.println("No ticket found with ID "+ ticketId);
            return  Boolean.FALSE;
        }
    }

    public List<Train> getTrains(String source,String destination){
        try {
            TrainService trainService=new TrainService();
            return trainService.searchTrains(source, destination);
        }
        catch (IOException e){
            return new ArrayList<>();
        }
    }
    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try{
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true; // Booking successful
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        }catch (IOException ex){
            return Boolean.FALSE;
        }
    }
}
