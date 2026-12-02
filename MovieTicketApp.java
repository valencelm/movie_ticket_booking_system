/*GROUP MEMBERS 
    NABATANZI MELISSA LAUREEN - 26/U/0309
    NAKIDDE GERALDINE - 26/U/03598/PS
    LUGYA VALENCE MUKISA - 26/U/0306
    MWESIGWA JOSHUA - 26/U/03583/PSA
    KATO JACOB - 26/U/02520/PS
*/
import java.awt.*;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

//CINESTAR Movie Ticket Booking GUI.
//Simple Swing window: book tickets, pick seats, view records.

public class MovieTicketApp extends JFrame {

    private final Cinema cinema = new Cinema();
    private final Set<String> selectedSeats = new LinkedHashSet<>();
    private final java.util.Map<String, JButton> seatButtons = new java.util.LinkedHashMap<>();

    private JTextField nameField, searchField;
    private JComboBox<Movie> movieBox;
    private JComboBox<String> sessionBox, typeBox;
    private JSpinner ticketCountSpinner;
    private JLabel priceLabel, selectionLabel, revenueLabel, ticketsLabel;
    private DefaultTableModel tableModel;

    // Background colour and text colour for the app
    private final Color bg = new Color(20, 24, 38);
    private final Color textColor = new Color(245, 247, 250);

    public MovieTicketApp() {
        setTitle("CINESTAR - Movie Ticket Booking");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(bg);
        setLayout(new BorderLayout(6, 6));

        // Title
        JLabel title = new JLabel("CINESTAR - Movie Ticket Booking System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setOpaque(true);
        title.setBackground(bg);
        title.setForeground(textColor);
        add(title, BorderLayout.NORTH);

        add(createBookingPanel(), BorderLayout.WEST);
        add(createRecordsPanel(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
        refreshDashboard();
    }

    // Left panel: form + seat grid
    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        panel.setPreferredSize(new Dimension(380, 600));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 2, 3, 2);
        c.gridx = 0;
        c.weightx = 1;

        int row = 0;

        // Customer name (fixed height so it stays small)
        c.gridy = row++;
        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setForeground(textColor);
        panel.add(nameLabel, c);
        c.gridy = row++;
        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(200, 28));
        panel.add(nameField, c);

        // Movie
        c.gridy = row++;
        JLabel movieLabel = new JLabel("Movie:");
        movieLabel.setForeground(textColor);
        panel.add(movieLabel, c);
        c.gridy = row++;
        movieBox = new JComboBox<>(cinema.getMovies());
        movieBox.setPreferredSize(new Dimension(200, 28));
        panel.add(movieBox, c);

        // Session
        c.gridy = row++;
        JLabel sessionLabel = new JLabel("Session:");
        sessionLabel.setForeground(textColor);
        panel.add(sessionLabel, c);
        c.gridy = row++;
        sessionBox = new JComboBox<>(new String[]{
                "Morning - 10:00 AM", "Afternoon - 2:00 PM", "Evening - 6:00 PM"});
        sessionBox.setPreferredSize(new Dimension(200, 28));
        panel.add(sessionBox, c);

        // Ticket type
        c.gridy = row++;
        JLabel typeLabel = new JLabel("Ticket Type:");
        typeLabel.setForeground(textColor);
        panel.add(typeLabel, c);
        c.gridy = row++;
        typeBox = new JComboBox<>(new String[]{"Regular", "VIP"});
        typeBox.setPreferredSize(new Dimension(200, 28));
        panel.add(typeBox, c);

        // Number of tickets
        c.gridy = row++;
        JLabel quantityLabel = new JLabel("Number of Tickets:");
        quantityLabel.setForeground(textColor);
        panel.add(quantityLabel, c);
        c.gridy = row++;
        ticketCountSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 40, 1));
        ticketCountSpinner.setPreferredSize(new Dimension(200, 28));
        panel.add(ticketCountSpinner, c);

        // Price display
        c.gridy = row++;
        priceLabel = new JLabel();
        priceLabel.setForeground(textColor);
        panel.add(priceLabel, c);

        // Seat grid
        c.gridy = row++;
        JLabel seatsLabel = new JLabel("Select Seats:");
        seatsLabel.setForeground(textColor);
        panel.add(seatsLabel, c);
        c.gridy = row++;
        JPanel seatGrid = new JPanel(new GridLayout(5, 8, 2, 2));
        seatGrid.setBackground(bg);
        for (String seat : cinema.getSeats()) {
            JButton btn = new JButton(seat);
            btn.setForeground(textColor);
            btn.setMargin(new Insets(1, 1, 1, 1));
            btn.addActionListener(e -> toggleSeat(seat));
            seatButtons.put(seat, btn);
            seatGrid.add(btn);
        }
        panel.add(seatGrid, c);

        // Selection count
        c.gridy = row++;
        selectionLabel = new JLabel("Selected: 0 / 1");
        selectionLabel.setForeground(textColor);
        panel.add(selectionLabel, c);

        // Confirm / Clear buttons
        c.gridy = row++;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setBackground(bg);
        JButton confirmBtn = new JButton("Confirm");
        JButton clearBtn = new JButton("Clear");
        confirmBtn.addActionListener(e -> bookTicket());
        clearBtn.addActionListener(e -> clearForm());
        buttons.add(confirmBtn);
        buttons.add(clearBtn);
        panel.add(buttons, c);

        movieBox.addActionListener(e -> updateMovieInfo());
        typeBox.addActionListener(e -> updateMovieInfo());
        ticketCountSpinner.addChangeListener(e -> updateSelectionLabel());
        refreshSeatButtons();
        updateMovieInfo();
        return panel;
    }

    // Right panel: booking table + search
    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel heading = new JLabel("Booking Records");
        heading.setOpaque(true);
        heading.setBackground(bg);
        heading.setForeground(textColor);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"ID", "Customer", "Movie", "Session", "Type", "Qty", "Seats", "Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setForeground(textColor);
        table.setBackground(new Color(35,42,60));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] w = {45, 95, 95, 115, 55, 35, 105, 85};
        for (int i = 0; i < w.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setBackground(bg);
        JLabel searchLabel = new JLabel("ID:");
        searchLabel.setForeground(textColor);
        searchBar.add(searchLabel);
        searchField = new JTextField(6);
        searchField.setForeground(textColor);
        searchField.setBackground(new Color(35, 42, 60));
        searchBar.add(searchField);
        JButton searchBtn = new JButton("Search");
        JButton allBtn = new JButton("Show All");
        searchBtn.addActionListener(e -> searchBooking());
        allBtn.addActionListener(e -> showAllBookings());
        searchBar.add(searchBtn);
        searchBar.add(allBtn);
        panel.add(searchBar, BorderLayout.SOUTH);
        return panel;
    }

    // Footer: revenue summary
    private JPanel createFooter() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(bg);
        revenueLabel = new JLabel();
        revenueLabel.setForeground(textColor);
        ticketsLabel = new JLabel();
        ticketsLabel.setForeground(textColor);
        JButton btn = new JButton("View Revenue");
        btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Revenue: UGX " + String.format("%,.0f", cinema.calculateRevenue())
                        + "\nTickets sold: " + cinema.countTicketsSold()));
        panel.add(revenueLabel);
        panel.add(ticketsLabel);
        panel.add(btn);
        return panel;
    }

    // Update price text when movie or type changes
    private void updateMovieInfo() {
        Movie m = (Movie) movieBox.getSelectedItem();
        if (m != null) {
            priceLabel.setText("Regular: UGX " + String.format("%,.0f", m.getTicketPrice())
                    + " | VIP: UGX " + String.format("%,.0f", m.getTicketPrice() + 10000));
        }
        updateSelectionLabel();
    }

    // Click a seat to select or deselect it
    private void toggleSeat(String seat) {
        if (cinema.isSeatBooked(seat)) {
            JOptionPane.showMessageDialog(this, "Seat " + seat + " is already booked.");
            return;
        }
        int required = (Integer) ticketCountSpinner.getValue();
        if (selectedSeats.contains(seat)) {
            selectedSeats.remove(seat);
        } else if (selectedSeats.size() >= required) {
            JOptionPane.showMessageDialog(this, "You can only select " + required + " seat(s).");
            return;
        } else {
            selectedSeats.add(seat);
        }
        refreshSeatButtons();
        updateSelectionLabel();
    }

    // Refresh seat button colours
    private void refreshSeatButtons() {
        for (String seat : cinema.getSeats()) {
            JButton btn = seatButtons.get(seat);
            if (cinema.isSeatBooked(seat)) {
                btn.setText("X");
                btn.setEnabled(false);
                btn.setBackground(Color.LIGHT_GRAY);
            } else if (selectedSeats.contains(seat)) {
                btn.setText(seat);
                btn.setEnabled(true);
                btn.setBackground(Color.CYAN);
            } else {
                btn.setText(seat);
                btn.setEnabled(true);
                btn.setBackground(null);
            }
        }
    }

    private void updateSelectionLabel() {
        int required = (Integer) ticketCountSpinner.getValue();
        selectionLabel.setText("Selected: " + selectedSeats.size() + " / " + required
                + " | Available: " + cinema.countAvailableSeats() + "/40");
    }

    // Create booking and add it to the table
    private void bookTicket() {
        try {
            String name = nameField.getText().trim();
            int required = (Integer) ticketCountSpinner.getValue();
            if (name.isEmpty()) throw new IllegalArgumentException("Enter customer name.");
            if (selectedSeats.size() != required)
                throw new IllegalArgumentException("Select exactly " + required + " seat(s).");

            Booking b = cinema.createBooking(name, (Movie) movieBox.getSelectedItem(),
                    (String) sessionBox.getSelectedItem(), (String) typeBox.getSelectedItem(),
                    selectedSeats.toArray(new String[0]));

            tableModel.addRow(new Object[]{b.getBookingId(), b.getCustomerName(),
                    b.getMovie().getTitle(), b.getSession(), b.getTicketType(),
                    b.getQuantity(), String.join(", ", b.getSeatNumbers()),
                    String.format("%,.0f", b.getTotalCost())});

            JOptionPane.showMessageDialog(this, b.toString(), "Booking Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshSeatButtons();
            refreshDashboard();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        nameField.setText("");
        selectedSeats.clear();
        ticketCountSpinner.setValue(1);
        refreshSeatButtons();
        updateSelectionLabel();
    }

    private void searchBooking() {
        try {
            Booking b = cinema.findBooking(Integer.parseInt(searchField.getText().trim()));
            if (b != null)
                JOptionPane.showMessageDialog(this, b.toString(), "Found", JOptionPane.INFORMATION_MESSAGE);
            else
                JOptionPane.showMessageDialog(this, "No booking found.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID.");
        }
    }

    private void showAllBookings() {
        tableModel.setRowCount(0);
        for (Booking b : cinema.getBookings()) {
            tableModel.addRow(new Object[]{b.getBookingId(), b.getCustomerName(),
                    b.getMovie().getTitle(), b.getSession(), b.getTicketType(),
                    b.getQuantity(), String.join(", ", b.getSeatNumbers()),
                    String.format("%,.0f", b.getTotalCost())});
        }
    }

    private void refreshDashboard() {
        revenueLabel.setText("Revenue: UGX " + String.format("%,.0f", cinema.calculateRevenue()) + "  ");
        ticketsLabel.setText("Tickets: " + cinema.countTicketsSold() + "  ");
    }

    // Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieTicketApp().setVisible(true));
    }
}