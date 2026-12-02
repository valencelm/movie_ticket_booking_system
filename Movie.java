/*GROUP MEMBERS 
    NABATANZI MELISSA LAUREEN - 26/U/0309
    NAKIDDE GERALDINE - 26/U/03598/PS
    LUGYA VALENCE MUKISA - 26/U/0306
    MWESIGWA JOSHUA - 26/U/03583/PSA
    KATO JACOB - 26/U/02520/PS
*/
// This code represents a single movie that can be shown in the cinema.
// It stores the movie title and its regular ticket price.

public class Movie {

    private String title;
    private double ticketPrice;

    // Constructor – creates a Movie with a title and price
    public Movie(String title, double ticketPrice) {
        this.title = title;
        this.ticketPrice = ticketPrice;
    }

    // Returns the movie title
    public String getTitle() {
        return title;
    }

    // Returns the regular ticket price
    public double getTicketPrice() {
        return ticketPrice;
    }

    // Updates the ticket price (only if the new price is positive)
    public void setTicketPrice(double ticketPrice) {
        if (ticketPrice > 0) {
            this.ticketPrice = ticketPrice;
        }
    }

    // Used by the JComboBox so only the title is shown in the dropdown
    @Override
    public String toString() {
        return title;
    }
}