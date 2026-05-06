package finals;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class Admin extends JFrame {

    public static void main(String[] args) {
        new Admin();
    }

    // Declaration ng mga label and table model na gagamitin sa baba
    private DefaultTableModel flightsModel;
    private JLabel total;
    private JLabel active;
    private JLabel cancelled;
    private JLabel totalbookedFlights;

    // Declaration ng array para sa gagamiting drop down component para sa pag add ng flights
    String[] provincesPH = {
        "Abra", "Agusan del Norte", "Agusan del Sur", "Aklan", "Albay", "Antique", "Apayao", "Aurora",
        "Basilan", "Bataan", "Batanes", "Batangas", "Benguet", "Biliran", "Bohol", "Bukidnon", "Bulacan",
        "Cagayan", "Camarines Norte", "Camarines Sur", "Camiguin", "Capiz", "Catanduanes", "Cavite", "Cebu",
        "Cotabato", "Davao de Oro", "Davao del Norte", "Davao del Sur", "Davao Occidental", "Davao Oriental",
        "Dinagat Islands", "Eastern Samar", "Guimaras", "Ifugao", "Ilocos Norte", "Ilocos Sur", "Iloilo",
        "Isabela", "Kalinga", "La Union", "Laguna", "Lanao del Norte", "Lanao del Sur", "Leyte", "Maguindanao",
        "Marinduque", "Masbate", "Misamis Occidental", "Misamis Oriental", "Mountain Province",
        "Negros Occidental", "Negros Oriental", "Northern Samar", "Nueva Ecija", "Nueva Vizcaya",
        "Occidental Mindoro", "Oriental Mindoro", "Palawan", "Pampanga", "Pangasinan", "Quezon",
        "Quirino", "Rizal", "Romblon", "Samar", "Sarangani", "Siquijor", "Sorsogon", "South Cotabato",
        "Southern Leyte", "Sultan Kudarat", "Sulu", "Surigao del Norte", "Surigao del Sur", "Tarlac",
        "Tawi-Tawi", "Zambales", "Zamboanga del Norte", "Zamboanga del Sur", "Zamboanga Sibugay",
        "Metro Manila"
    };

    public Admin() {

        // Title ng frame
        setTitle("Aero Pacifica Airlines - Admin");
        // Size ng frame/window
        setSize(1000, 700);
        // Cecenter yung window/frame
        setLocationRelativeTo(null);
        // Closes application when window is closed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();
        // Font na gagamitin
        tabbedPane.setFont(new Font("SF UI Display", Font.PLAIN, 18));
        // Headers para sa column sa table 
        String[] flightColumns = {
            "Status", "Flight Code", "Departure", "Return", "From", "To", "Time Departure", "Time Arrival", "Price"
        };
        // Mag iinitialize ng table na gagamitin with columns
        flightsModel = new DefaultTableModel(flightColumns, 0);
        // Iloload yung flights data galing sa database then papunta sa table
        loadFlightsFromDatabase();
        // Gagawa ng panel for each tab
        JPanel dashboardTab = Dashboard();
        JPanel flightsTab = Flights();
        JPanel bookingTab = Booking();
        JPanel paymentsTab = Payments();
        JPanel accountsTab = Accounts();
        // Updates dashboard values based on flight data
        updateDashboardCounts();
        // Listens for changes in flight table to update dashboard automatically
        flightsModel.addTableModelListener(e -> updateDashboardCounts());
        // Uses absolute positioning for these tabs
        dashboardTab.setLayout(null);
        flightsTab.setLayout(null);
        // Adds tabs to the tabbed pane
        tabbedPane.addTab("Dashboard", dashboardTab);
        tabbedPane.addTab("Flights", flightsTab);
        tabbedPane.addTab("Bookings", bookingTab);
        tabbedPane.addTab("Payments", paymentsTab);
        tabbedPane.addTab("Accounts", accountsTab);

        add(tabbedPane);
        setVisible(true);
    }

    private void loadFlightsFromDatabase() {
        flightsModel.setRowCount(0);

        // Dito kase database na
        try {
            // Database connection
            Connection con = DBConnection.getConnection();
            // Dito yung mga entity or variable na makikita sa database iimport dito
            String sql = "SELECT status, flight_code, departure, return_date, `from`, `to`, time_departure, time_arrival, price FROM flights";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            // Magseset lang ng format para sa date
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy");

            // Reads each record and adds it to the table
            while (rs.next()) {
                flightsModel.addRow(new Object[]{
                    rs.getString("status"),
                    rs.getString("flight_code"),
                    sdf.format(rs.getDate("departure")),
                    sdf.format(rs.getDate("return_date")),
                    rs.getString("from"),
                    rs.getString("to"),
                    rs.getString("time_departure"),
                    rs.getString("time_arrival"),
                    "₱" + rs.getString("price")
                });
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            // Displays error message if loading fails
            JOptionPane.showMessageDialog(this,
                    "Failed to load flights from database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBookingsFromDatabase(DefaultTableModel model) {

        // Ganon lang din dito, database connecttion
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/admin_flightsdb",
                    "root",
                    "082406Sean"
            );
            // Sa database nakaconnect to dapat tugma
            String sql
                    = "SELECT booking_id, trip, departure_city, arrival_city, "
                    + "departure_date, return_date, time_departure, time_arrival, "
                    + "passengers, class, price "
                    + "FROM bookings ORDER BY booking_id ASC";

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("booking_id"),
                    rs.getString("trip"),
                    rs.getString("departure_city"),
                    rs.getString("arrival_city"),
                    rs.getString("departure_date"),
                    rs.getString("return_date"),
                    rs.getString("time_departure"),
                    rs.getString("time_arrival"),
                    rs.getInt("passengers"),
                    rs.getString("class"),
                    rs.getString("price")
                };

                model.addRow(row);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Failed to load bookings from database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPaymentsFromDatabase(DefaultTableModel model) {

        model.setRowCount(0);

        // Same lang dito, database connection, iimport or kukunin yung nasa mysql database papunta sa mga table
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/admin_flightsdb",
                    "root",
                    "082406Sean"
            );

            String sql
                    = "SELECT booking_id, credit_card, cardholder_name, creditcard_number, expiry_date, "
                    + "email, contact_number, address, city, country "
                    + "FROM payments ORDER BY booking_id ASC";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("credit_card"),
                    rs.getString("cardholder_name"),
                    rs.getString("creditcard_number"),
                    rs.getString("expiry_date"),
                    rs.getString("email"),
                    rs.getString("contact_number"),
                    rs.getString("address"),
                    rs.getString("city"),
                    rs.getString("country")
                });
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAccountsFromDatabase(DefaultTableModel model) {
        model.setRowCount(0);

        // Same dito, magdidisplay kasi ng data sa mga table and yung mga data na yon is galing sa database
        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/accountdb",
                    "root",
                    "082406Sean"
            );

            String sql = "SELECT account_number, username, password FROM accounttbl";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("account_number"),
                    rs.getString("username"),
                    rs.getString("password")
                };
                model.addRow(row);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Failed to load accounts from database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDashboardCounts() {

        int totalCount = flightsModel.getRowCount();
        int activeCount = 0;
        int cancelledCount = 0;

        // Binibilang yung active and cancelled flights
        for (int i = 0; i < totalCount; i++) {
            String status = flightsModel.getValueAt(i, 0).toString();

            if (status.equalsIgnoreCase("Active")) {
                activeCount++;
            } else if (status.equalsIgnoreCase("Cancelled")) {
                cancelledCount++;
            }
        }
        // Updates dashboard labels
        total.setText(String.valueOf(totalCount));
        active.setText(String.valueOf(activeCount));
        cancelled.setText(String.valueOf(cancelledCount));
        // Retrieves total booked flights from database
        int bookedCount = getTotalBookedFlights();
        totalbookedFlights.setText(String.valueOf(bookedCount));
    }

    private int getTotalBookedFlights() {

        int count = 0;

        try {
            // Database connection
            Connection con = DBConnection.getConnection();
            // Bilangin yung row na naguupdate sa database table
            String sql = "SELECT COUNT(*) FROM bookings";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                count = rs.getInt(1);
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }

    private void setNumericOnly(JTextField textField) {
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent evt) {
                // Kukunin yung tinype na character ni user and then kapag nadetect ng code na
                // to na nagtype ng letter, hindi lalabas sa fields kundi number lang iaaccept
                char ch = evt.getKeyChar();
                if (!Character.isDigit(ch) && ch != '\b') {
                    evt.consume();
                }
            }
        });
    }

    private JPanel Dashboard() {

        // Declaratioin ng panel and pagset ng bgcolor
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(52, 112, 209));

        // Fonts
        Font tabFont = new Font("SF UI Display", Font.PLAIN, 20);

        JLabel totalFlight = new JLabel("Total Flights");
        total = new JLabel("0");
        JLabel activeFlight = new JLabel("Active Flights");
        active = new JLabel("0");
        JLabel cancelledFlight = new JLabel("Cancelled Flights");
        cancelled = new JLabel("0");
        JLabel bookedFlights = new JLabel("Total Booked Flights");
        totalbookedFlights = new JLabel("0");
        JButton home = new JButton("Home");

        // Pagdisplay ng table and prevents the user na magedit ng cell
        JTable table = new JTable(flightsModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Fonts
        table.setFont(new Font("SF UI Display", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SF UI Display", Font.BOLD, 13));
        table.setRowHeight(22);

        JScrollPane scrollPane = new JScrollPane(table);

        // Set fonts in each component
        totalFlight.setFont(tabFont);
        total.setFont(tabFont);
        activeFlight.setFont(tabFont);
        active.setFont(tabFont);
        cancelledFlight.setFont(tabFont);
        cancelled.setFont(tabFont);
        bookedFlights.setFont(tabFont);
        totalbookedFlights.setFont(tabFont);
        home.setFont(tabFont);

        // Paglipat lipat ng frame
        home.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Home homePage = new Home();
                homePage.setVisible(true);
                Admin.this.dispose();
            }
        });

        // Set font color to white
        totalFlight.setForeground(Color.WHITE);
        total.setForeground(Color.WHITE);
        activeFlight.setForeground(Color.WHITE);
        active.setForeground(Color.WHITE);
        cancelledFlight.setForeground(Color.WHITE);
        cancelled.setForeground(Color.WHITE);
        bookedFlights.setForeground(Color.WHITE);
        totalbookedFlights.setForeground(Color.WHITE);

        totalFlight.setBounds(85, 80, 150, 25);
        total.setBounds(140, 110, 100, 30);

        activeFlight.setBounds(280, 80, 150, 25);
        active.setBounds(340, 110, 100, 30);

        cancelledFlight.setBounds(480, 80, 180, 25);
        cancelled.setBounds(545, 110, 100, 30);

        bookedFlights.setBounds(700, 80, 200, 25);
        totalbookedFlights.setBounds(785, 110, 100, 30);

        home.setBounds(850, 15, 100, 30);
        scrollPane.setBounds(0, 200, 1000, 430);

        panel.add(totalFlight);
        panel.add(total);
        panel.add(activeFlight);
        panel.add(active);
        panel.add(cancelledFlight);
        panel.add(cancelled);
        panel.add(bookedFlights);
        panel.add(totalbookedFlights);
        panel.add(home);
        panel.add(scrollPane);

        return panel;
    }

    private JPanel Flights() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(52, 112, 209));

        Font tabFont = new Font("SF UI Display", Font.PLAIN, 18);

        JLabel Code = new JLabel("Flight Code");
        JLabel Departure = new JLabel("Departure");
        JLabel Return = new JLabel("Return");
        JLabel From = new JLabel("From");
        JLabel To = new JLabel("To");
        JLabel TimeDeparture = new JLabel("Time Departure");
        JLabel TimeArrival = new JLabel("Time Arrival");
        JLabel Price = new JLabel("Price");

        Code.setFont(tabFont);
        Departure.setFont(tabFont);
        Return.setFont(tabFont);
        From.setFont(tabFont);
        To.setFont(tabFont);
        TimeDeparture.setFont(tabFont);
        TimeArrival.setFont(tabFont);
        Price.setFont(tabFont);

        Code.setForeground(Color.WHITE);
        Departure.setForeground(Color.WHITE);
        Return.setForeground(Color.WHITE);
        From.setForeground(Color.WHITE);
        To.setForeground(Color.WHITE);
        TimeDeparture.setForeground(Color.WHITE);
        TimeArrival.setForeground(Color.WHITE);
        Price.setForeground(Color.WHITE);

        JTextField Codefield = new JTextField(generateNextFlightCode());
        Codefield.setFont(tabFont);
        Codefield.setEditable(false);

        JDateChooser DepartureField = new JDateChooser();
        JDateChooser ReturnField = new JDateChooser();
        DepartureField.setFont(tabFont);
        ReturnField.setFont(tabFont);
        // Prevent selection of past dates
        java.util.Date today = new java.util.Date();
        DepartureField.setMinSelectableDate(today);
        ReturnField.setMinSelectableDate(today);

        // Yung provincesPH dyan is kinuha or tinawag nalang galing doon sa itaas, drop down
        JComboBox<String> FromField = new JComboBox<>(provincesPH);
        JComboBox<String> ToField = new JComboBox<>(provincesPH);
        FromField.setFont(tabFont);
        ToField.setFont(tabFont);

        // Declaration ng mga oras para sa drop dowwn na oras
        String[] times = new String[]{
            "Select Time",
            "12:00 AM", "12:30 AM",
            "1:00 AM", "1:30 AM",
            "2:00 AM", "2:30 AM",
            "3:00 AM", "3:30 AM",
            "4:00 AM", "4:30 AM",
            "5:00 AM", "5:30 AM",
            "6:00 AM", "6:30 AM",
            "7:00 AM", "7:30 AM",
            "8:00 AM", "8:30 AM",
            "9:00 AM", "9:30 AM",
            "10:00 AM", "10:30 AM",
            "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM",
            "1:00 PM", "1:30 PM",
            "2:00 PM", "2:30 PM",
            "3:00 PM", "3:30 PM",
            "4:00 PM", "4:30 PM",
            "5:00 PM", "5:30 PM",
            "6:00 PM", "6:30 PM",
            "7:00 PM", "7:30 PM",
            "8:00 PM", "8:30 PM",
            "9:00 PM", "9:30 PM",
            "10:00 PM", "10:30 PM",
            "11:00 PM", "11:30 PM"
        };

        // Tinawag nalang yung sa taas nito instead of coding for the both drop down
        JComboBox<String> DeparturesField = new JComboBox<>(times);
        JComboBox<String> ArrivalField = new JComboBox<>(times);
        DeparturesField.setFont(tabFont);
        ArrivalField.setFont(tabFont);
        DeparturesField.setSelectedIndex(0);
        ArrivalField.setSelectedIndex(0);

        JTextField PriceField = new JTextField();
        PriceField.setFont(tabFont);
        setNumericOnly(PriceField);

        JButton add = new JButton("Add");
        JButton cancel = new JButton("Change");
        JButton delete = new JButton("Delete");
        JButton home = new JButton("Home");

        add.setFont(tabFont);
        cancel.setFont(tabFont);
        delete.setFont(tabFont);
        home.setFont(tabFont);

        // Display table and yun nga preventing editing the cell di maeedit
        JTable table = new JTable(flightsModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setFont(new Font("SF UI Display", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SF UI Display", Font.BOLD, 13));
        table.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(0, 300, 1000, 330);

        // Mag add ng flights papunta sa table at database
        add.addActionListener(e -> {
            // Dito yung logic na dapat may laman yung each
            if (DepartureField.getDate() == null || ReturnField.getDate() == null
                    || FromField.getSelectedItem() == null || ToField.getSelectedItem() == null
                    || DeparturesField.getSelectedIndex() == 0 || ArrivalField.getSelectedIndex() == 0
                    || PriceField.getText().isEmpty()) {

                // Error message
                JOptionPane.showMessageDialog(panel,
                        "Please fill in all fields.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Prevent past date selection
            if (DepartureField.getDate().before(today) || ReturnField.getDate().before(today)) {
                JOptionPane.showMessageDialog(panel,
                        "Cannot select past dates for flights.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Kapag may nakikita kayong try and catch matik sa database to
            try {
                Connection con = DBConnection.getConnection();
                String sql = "INSERT INTO flights "
                        + "(status, flight_code, departure, return_date, `from`, `to`, time_departure, time_arrival, price) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(sql);

                pst.setString(1, "Active");
                pst.setString(2, Codefield.getText());
                pst.setDate(3, new java.sql.Date(DepartureField.getDate().getTime()));
                pst.setDate(4, new java.sql.Date(ReturnField.getDate().getTime()));
                pst.setString(5, FromField.getSelectedItem().toString());
                pst.setString(6, ToField.getSelectedItem().toString());
                pst.setString(7, DeparturesField.getSelectedItem().toString());
                pst.setString(8, ArrivalField.getSelectedItem().toString());
                pst.setString(9, PriceField.getText());

                pst.executeUpdate();
                con.close();

                // Date format
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy");
                // After makuha yung flight details sa taas ngayon ilalagay na lahat ng yon papunta sa table
                flightsModel.addRow(new Object[]{
                    "Active",
                    Codefield.getText(),
                    sdf.format(DepartureField.getDate()),
                    sdf.format(ReturnField.getDate()),
                    FromField.getSelectedItem().toString(),
                    ToField.getSelectedItem().toString(),
                    DeparturesField.getSelectedItem().toString(),
                    ArrivalField.getSelectedItem().toString(),
                    "₱" + PriceField.getText()
                });

                // Reset input fields
                DepartureField.setDate(null);
                ReturnField.setDate(null);
                FromField.setSelectedIndex(0);
                ToField.setSelectedIndex(0);
                DeparturesField.setSelectedIndex(0);
                ArrivalField.setSelectedIndex(0);
                PriceField.setText("");
                Codefield.setText(generateNextFlightCode());

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(panel,
                        "Failed to save flight to database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        delete.addActionListener(e -> {
            // Gets the currently selected row in the flights table
            int selectedRow = table.getSelectedRow();
            // Shows a warning message if the user did not select any flight
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(panel, "Please select a flight to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Asks the user to confirm the deletion of the selected flight
            int confirm = JOptionPane.showConfirmDialog(panel, "Are you sure you want to delete the selected flight?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);

            // Proceeds only if the user confirms the deletion
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    // Retrieves the flight code of the selected flight from the table
                    String flightCode = flightsModel.getValueAt(selectedRow, 1).toString();

                    // Establishes a connection to the database
                    Connection con = DBConnection.getConnection();

                    // SQL query to delete the flight record using the flight code
                    String sql = "DELETE FROM flights WHERE flight_code = ?";

                    // Prepares the SQL statement
                    PreparedStatement pst = con.prepareStatement(sql);

                    // Sets the flight code parameter in the query
                    pst.setString(1, flightCode);

                    // Executes the delete operation in the database
                    pst.executeUpdate();

                    // Closes the database connection
                    con.close();

                } catch (Exception ex) {
                    // Prints the error details if deletion fails
                    ex.printStackTrace();
                }

                // Removes the deleted flight from the table model
                flightsModel.removeRow(selectedRow);

                // Updates the dashboard counters after deletion
                updateDashboardCounts();
            }
        });

        cancel.addActionListener(e -> {
            // Kinukuha kung anong row ang pinili ng user sa table
            int selectedRow = table.getSelectedRow();
            // Check kung wala talagang piniling flight
            if (selectedRow == -1) {
                // Lalabas to kapag walang naka select na row
                JOptionPane.showMessageDialog(
                        panel,
                        "Please select a flight.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            // Kinukuha ang current status ng napiling flight, Active or Cancelled
            String currentStatus = flightsModel.getValueAt(selectedRow, 0).toString();
            // Kapag Cancelled na, ibabalik sa Active, kapag Active naman, gagawing Cancelled
            String newStatus = currentStatus.equalsIgnoreCase("Cancelled") ? "Active" : "Cancelled";
            // Ito yung word na gagamitin sa confirmation message
            String actionMessage = newStatus.equals("Active") ? "reactivate" : "cancel";
            // Confirmation dialog para siguraduhin kung gusto talaga ng user yung action
            int confirm = JOptionPane.showConfirmDialog(
                    panel,
                    "Are you sure you want to " + actionMessage + " the selected flight?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );
            // Kapag hindi nag Yes ang user, hindi na tutuloy
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                // Kinukuha ang flight code ng napiling flight
                String flightCode = flightsModel.getValueAt(selectedRow, 1).toString();
                Connection con = DBConnection.getConnection();
                String sql = "UPDATE flights SET status = ? WHERE flight_code = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, newStatus);
                pst.setString(2, flightCode);
                pst.executeUpdate();
                con.close();
                // Ina update agad ang status sa table para makita ng user
                flightsModel.setValueAt(newStatus, selectedRow, 0);
                // Ina update ang dashboard counters tulad ng Active at Cancelled flights
                updateDashboardCounts();
                // Success message kapag okay ang lahat
                JOptionPane.showMessageDialog(
                        panel,
                        "Flight status updated to " + newStatus + ".",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {
                // Kapag may error sa database, lalabas to
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        panel,
                        "Failed to update flight status.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        home.addActionListener(e -> {
            Home home1 = new Home();
            home1.setVisible(true);
            Admin.this.dispose();
        });

        Code.setBounds(30, 20, 200, 30);
        Departure.setBounds(270, 20, 200, 30);
        Return.setBounds(510, 20, 200, 30);
        From.setBounds(750, 20, 200, 30);
        To.setBounds(30, 110, 200, 30);
        TimeDeparture.setBounds(270, 110, 200, 30);
        TimeArrival.setBounds(510, 110, 200, 30);
        Price.setBounds(750, 110, 200, 30);

        Codefield.setBounds(30, 55, 200, 30);
        DepartureField.setBounds(270, 55, 200, 30);
        ReturnField.setBounds(510, 55, 200, 30);
        FromField.setBounds(750, 55, 200, 30);
        ToField.setBounds(30, 145, 200, 30);
        DeparturesField.setBounds(270, 145, 200, 30);
        ArrivalField.setBounds(510, 145, 200, 30);
        PriceField.setBounds(750, 145, 200, 30);

        add.setBounds(450, 220, 110, 40);
        cancel.setBounds(580, 220, 110, 40);
        delete.setBounds(710, 220, 110, 40);
        home.setBounds(840, 220, 110, 40);

        panel.add(Code);
        panel.add(Departure);
        panel.add(Return);
        panel.add(From);
        panel.add(To);
        panel.add(TimeDeparture);
        panel.add(TimeArrival);
        panel.add(Price);
        panel.add(Codefield);
        panel.add(DepartureField);
        panel.add(ReturnField);
        panel.add(FromField);
        panel.add(ToField);
        panel.add(DeparturesField);
        panel.add(ArrivalField);
        panel.add(PriceField);
        panel.add(add);
        panel.add(cancel);
        panel.add(delete);
        panel.add(home);
        panel.add(scroll);

        return panel;
    }

    private String generateNextFlightCode() {

        // Default na flight code kapag wala pang laman ang database
        String nextCode = "0001";

        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT flight_code FROM flights ORDER BY flight_code DESC LIMIT 1";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            // Kapag may nahanap na existing flight code
            if (rs.next()) {
                // Kinukuha yung last flight code mula sa database
                String lastCode = rs.getString("flight_code");
                // Kino convert yung string code to number
                int codeNum = Integer.parseInt(lastCode);
                // Dinadagdagan ng 1 para sa next flight
                codeNum++;
                // Ginagawang 4 digits ulit, halimbawa 0002, 0010, 0123
                nextCode = String.format("%04d", codeNum);
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nextCode;
    }

    private JPanel Booking() {
        JPanel panel = new JPanel(new BorderLayout());

        // Mga column headers para sa booking table
        String[] columns = {
            "Booking ID", "Trip", "From", "To",
            "Departure", "Return",
            "Time Departure", "Time Arrival",
            "Passengers", "Class", "Price"
        };

        // Table model na bawal i edit ang kahit anong cell
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(model);

        // Design ng table font at row height
        table.setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.setRowHeight(25);

        // Kinukuha lahat ng bookings galing sa database at nilalagay sa table
        loadBookingsFromDatabase(model);
        // Scroll pane para makapag scroll kapag marami nang bookings
        JScrollPane scrollPane = new JScrollPane(table);
        // Idinadagdag ang table sa gitna ng panel
        panel.add(scrollPane, BorderLayout.CENTER);
        // Ibabalik ang completed Booking panel
        return panel;
    }

    private JPanel Payments() {
        // Gumagawa ng main panel na naka BorderLayout
        JPanel panel = new JPanel(new BorderLayout());
        // Mga column headers para sa payments table
        String[] paymentColumns = {
            "Booking ID",
            "Credit Card",
            "Cardholder Name",
            "Credit Card Number",
            "Expiry Date",
            "Email",
            "Contact Number",
            "Address",
            "City",
            "Country"
        };
        // Table model na read only, bawal i edit
        DefaultTableModel model = new DefaultTableModel(paymentColumns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        // Table para ipakita ang payment details
        JTable table = new JTable(model);
        // Design ng table
        table.setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.setRowHeight(25);
        // Scroll pane para sa payments table
        JScrollPane scrollPane = new JScrollPane(table);
        // Idinadagdag ang table sa panel
        panel.add(scrollPane, BorderLayout.CENTER);
        loadPaymentsFromDatabase(model);
        return panel;
    }

    private JPanel Accounts() {
        // Gumagawa ng main panel na naka BorderLayout
        JPanel panel = new JPanel(new BorderLayout());
        // Mga column headers para sa accounts table
        String[] columns = {"Account Number", "Username", "Password"};
        // Table model na hindi pwedeng i edit
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        // Table para ipakita ang account details
        JTable table = new JTable(model);
        // Design ng table
        table.setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SF UI Display", Font.PLAIN, 14));
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        // Kinukuha lahat ng accounts galing sa database
        loadAccountsFromDatabase(model);
        return panel;
    }

}
