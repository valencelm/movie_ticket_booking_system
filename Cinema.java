/*GROUP MEMBERS 
    NABATANZI MELISSA LAUREEN - 26/U/0309
    NAKIDDE GERALDINE - 26/U/03598/PS
    LUGYA VALENCE MUKISA - 26/U/0306
    MWESIGWA JOSHUA - 26/U/03583/PSA
    KATO JACOB - 26/U/02520/PS
*/
// This code manages the cinema: list of movies, seats, and all bookings.
// It handles seat availability checks, seat reservation, and booking creation.

public class Cinema {

    private Movie[] movies;          // fixed list of 3 movies
    private Booking[] bookings;      // stores up to 100 bookings
    private String[] seats;          // seat labels e.g. "A1", "B3"
    private boolean[] seatBooked;    // true = already taken

    private int bookingCount;        // how many bookings currently exist
    private int nextBookingId = 1001; // starting ID for new bookings

    // Constructor – sets up the 3 movies and the 40 seats (A1–E8)
    public Cinema() {
        movies = new Movie[3];
        bookings = new Booking[100];

        movies[0] = new Movie("Avengers", 15000);
        movies[1] = new Movie("The Lion King", 12000);
        movies[2] = new Movie("Spider-Man", 14000);

        // Create 40 seats: A1–A8, B1–B8, … E1–E8
        seats = new String[40];
        seatBooked = new boolean[40];

        int index = 0;
        for (char row = 'A'; row <= 'E'; row++) {
            for (int number = 1; number <= 8; number++) {
                seats[index] = row + String.valueOf(number);
                seatBooked[index] = false;
                index++;
            }
        }
    }

    // Returns a copy of the movies array (so that the original cannot be changed)
    public Movie[] getMovies() {
        return movies.clone();
    }

    // Returns a copy of the seat labels
    public String[] getSeats() {
        return seats.clone();
    }

    // Checks whether a given seat is already booked
    public boolean isSeatBooked(String seatNumber) {
        for (int i = 0; i < seats.length; i++) {
            if (seats[i].equalsIgnoreCase(seatNumber)) {
                return seatBooked[i];
            }
        }
        return true; // unknown seat is treated as unavailable
    }

    // Returns true only if every selected seat exists, is free, and is unique
    public boolean canBookSeats(String[] selectedSeats) {
        if (selectedSeats == null || selectedSeats.length == 0) {
            return false;
        }

        for (int i = 0; i < selectedSeats.length; i++) {
            String seat = selectedSeats[i];
            boolean exists = false;

            // Check that the seat label exists in the cinema
            for (int j = 0; j < seats.length; j++) {
                if (seats[j].equalsIgnoreCase(seat)) {
                    exists = true;
                    break;
                }
            }

            if (!exists || isSeatBooked(seat)) {
                return false;
            }

            // Reject duplicate seats inside the same selection
            for (int j = 0; j < i; j++) {
                if (selectedSeats[i].equalsIgnoreCase(selectedSeats[j])) {
                    return false;
                }
            }
        }
        return true;
    }

    // Marks the given seats as booked (throws if any seat is unavailable)
    public void reserveSeats(String[] selectedSeats) {
        if (!canBookSeats(selectedSeats)) {
            throw new IllegalArgumentException(
                    "One or more selected seats are unavailable. Please choose again.");
        }

        for (String selectedSeat : selectedSeats) {
            for (int i = 0; i < seats.length; i++) {
                if (seats[i].equalsIgnoreCase(selectedSeat)) {
                    seatBooked[i] = true;
                    break;
                }
            }
        }
    }

    // Counts how many seats are still free
    public int countAvailableSeats() {
        int available = 0;
        for (int i = 0; i < seatBooked.length; i++) {
            if (!seatBooked[i]) {
                available++;
            }
        }
        return available;
    }

    // Creates a new booking after validating all input data
    public Booking createBooking(String customerName, Movie movie,
                                 String session, String ticketType,
                                 String[] selectedSeats) {

        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the customer's name.");
        }
        if (movie == null) {
            throw new IllegalArgumentException("Please select a movie.");
        }
        if (session == null || session.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a session.");
        }
        if (!"Regular".equals(ticketType) && !"VIP".equals(ticketType)) {
            throw new IllegalArgumentException("Please select a valid ticket type.");
        }
        if (!canBookSeats(selectedSeats)) {
            throw new IllegalArgumentException(
                    "Select at least one valid seat that is still available.");
        }
        if (bookingCount >= bookings.length) {
            throw new IllegalStateException("The booking system is full.");
        }

        Booking booking = new Booking(
                generateBookingId(), customerName.trim(), movie,
                session, ticketType, selectedSeats);

        // Reserve seats only after all checks have passed
        reserveSeats(selectedSeats);
        bookings[bookingCount] = booking;
        bookingCount++;

        return booking;
    }

    // Generates the next unique booking ID
    public int generateBookingId() {
        boolean found;

        do {
            found = false;
            for (int i = 0; i < bookingCount; i++) {
                if (bookings[i].getBookingId() == nextBookingId) {
                    found = true;
                    nextBookingId++;
                    break;
                }
            }
        } while (found);

        return nextBookingId++;
    }

    // Returns only the bookings that actually exist 
    public Booking[] getBookings() {
        Booking[] result = new Booking[bookingCount];
        for (int i = 0; i < bookingCount; i++) {
            result[i] = bookings[i];
        }
        return result;
    }

    // Searches for a booking by its ID (returns null if not found)
    public Booking findBooking(int id) {
        int i = 0;
        while (i < bookingCount) {
            if (bookings[i].getBookingId() == id) {
                return bookings[i];
            }
            i++;
        }
        return null;
    }

    // Sums the total cost of every booking
    public double calculateRevenue() {
        double revenue = 0;
        for (int i = 0; i < bookingCount; i++) {
            revenue += bookings[i].getTotalCost();
        }
        return revenue;
    }

    // Counts the total number of tickets sold across all bookings
    public int countTicketsSold() {
        int total = 0;
        for (int i = 0; i < bookingCount; i++) {
            total += bookings[i].getQuantity();
        }
        return total;
    }
}