/*GROUP MEMBERS 
    NABATANZI MELISSA LAUREEN - 26/U/0309
    NAKIDDE GERALDINE - 26/U/03598/PS
    LUGYA VALENCE MUKISA - 26/U/0306
    MWESIGWA JOSHUA - 26/U/03583/PSA
    KATO JACOB - 26/U/02520/PS
*/
// This code represents one customer booking.
/* It holds all details of the booking and calculates the total cost
(including VIP surcharge and group discount).
*/
public class Booking {

    private int bookingId;
    private String customerName;
    private Movie movie;
    private String session;
    private String ticketType;
    private String[] seatNumbers;
    private double totalCost;

    // Constructor – creates a booking and immediately calculates the cost
    public Booking(int bookingId, String customerName, Movie movie,
                   String session, String ticketType, String[] seatNumbers) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.movie = movie;
        this.session = session;
        this.ticketType = ticketType;
        this.seatNumbers = seatNumbers.clone(); // copy so the array cannot be changed outside
        calculateTotal();
    }

    // Calculates total cost based on ticket type and number of seats
    private void calculateTotal() {
        double price;

        // Choose the price according to ticket type
        switch (ticketType) {
            case "Regular":
                price = movie.getTicketPrice();
                break;
            case "VIP":
                price = movie.getTicketPrice() + 10000; // VIP costs 10 000 extra
                break;
            default:
                throw new IllegalArgumentException("Please select Regular or VIP.");
        }

        totalCost = price * seatNumbers.length;

        // 10 % discount when booking 5 or more seats
        if (seatNumbers.length >= 5) {
            totalCost = totalCost * 0.90;
        }
    }

    // Getters
    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Movie getMovie() {
        return movie;
    }

    public String getSession() {
        return session;
    }

    public String getTicketType() {
        return ticketType;
    }

    public String[] getSeatNumbers() {
        return seatNumbers.clone(); // return a copy for safety
    }

    public int getQuantity() {
        return seatNumbers.length;
    }

    public double getTotalCost() {
        return totalCost;
    }

    // Builds a readable receipt string shown after a successful booking
    @Override
    public String toString() {
        return "CINESTAR BOOKING RECEIPT\n"
                + "--------------------------------\n"
                + "Booking ID: " + bookingId + "\n"
                + "Customer: " + customerName + "\n"
                + "Movie: " + movie.getTitle() + "\n"
                + "Session: " + session + "\n"
                + "Ticket type: " + ticketType + "\n"
                + "Tickets: " + getQuantity() + "\n"
                + "Seats: " + String.join(", ", seatNumbers) + "\n"
                + "Total: UGX " + String.format("%,.0f", totalCost);
    }
}