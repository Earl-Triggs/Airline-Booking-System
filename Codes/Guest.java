package finals;

import com.toedter.calendar.JDateChooser;
import java.util.Date;
import java.util.Calendar;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Guest extends JFrame {

    public static void main(String[] args) {
        new Guest();
    }

    // Declaration ng table model at mga textfields na gagamitin sa baba
    private DefaultTableModel flightTableModel;
    private JTextField tripField, fromField, toField, classesField, departuresField, arriveField, passengerField;
    private JTextField creditField, cnameField, expField, secCodeField, emailField, cnumberField, creditnumberField, callingCodeField, addressField, zipCodeField, cityField, countryField, paymentField;
    private JTextField departureField, arrivalField;

    private void refreshFlightTable(JTable flightTable, String fromLocation, String toLocation) {
        flightTableModel.setRowCount(0);

        // Database connection and yung pagimport ng data sa database
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM flights WHERE status = 'Active' AND `from` = ? AND `to` = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, fromLocation);
            pst.setString(2, toLocation);

            ResultSet rs = pst.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy");

            while (rs.next()) {
                flightTableModel.addRow(new Object[]{
                    rs.getString("status"),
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
            JOptionPane.showMessageDialog(this, "Failed to load flights", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Guest() {
        setTitle("Aero Pacifica Airlines - Guest");
        setSize(750, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel bookTab = BookTab();
        JPanel paymentTab = PaymentTab();
        JPanel detailsTab = DetailsTab();
        JPanel aboutTab = AboutTab();
        aboutTab.setLayout(new FlowLayout());

        // Pag add ng tabbed pane sa frame
        tabbedPane.addTab("Book", bookTab);
        tabbedPane.addTab("Payment", paymentTab);
        tabbedPane.addTab("Details", detailsTab);
        tabbedPane.addTab("About", aboutTab);

        // Background color
        bookTab.setBackground(new Color(52, 112, 209));
        paymentTab.setBackground(new Color(52, 112, 209));
        detailsTab.setBackground(new Color(52, 112, 209));
        aboutTab.setBackground(new Color(52, 112, 209));

        tabbedPane.setFont(new Font("SF UI Display", Font.PLAIN, 18));

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel BookTab() {
        JPanel panel = new JPanel(null);

        // Load ng logo image at pag-scale nito sa tamang size
        ImageIcon logoIcon = new ImageIcon(
                getClass().getResource("/images/logo.png")
        );

        Image logoImage = logoIcon.getImage().getScaledInstance(
                150,
                150,
                Image.SCALE_SMOOTH
        );

        // Logo setBounds
        JLabel logoLabel = new JLabel(new ImageIcon(logoImage));
        logoLabel.setBounds(20, 0, 150, 150);

        JLabel brandText = new JLabel("Aero Pacifica Airlines");
        brandText.setFont(new Font("SF UI Display", Font.BOLD, 40));
        brandText.setForeground(Color.WHITE);
        brandText.setBounds(150, 50, 4000, 30);

        // Etong mga string na to is yung options or mga choices sa drop down component na gagamitin
        String passengerOptions[] = {"1", "2", "3", "4", "5", "6"};
        String classOptions[] = {"Economy", "Premium", "Business", "First Class"};
        String fromOptions[] = {"Abra", "Agusan del Norte", "Agusan del Sur", "Aklan", "Albay", "Antique", "Apayao", "Aurora",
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
            "Metro Manila"};
        String toOptions[] = {"Abra", "Agusan del Norte", "Agusan del Sur", "Aklan", "Albay", "Antique", "Apayao", "Aurora",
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
            "Metro Manila"};

        String flightColumnNames[] = {
            "Status", "Departure", "Return", "From", "To",
            "Time Departure", "Time Arrival", "Price"
        };
        // Table model at table para ipakita ang available flights
        flightTableModel = new DefaultTableModel(flightColumnNames, 0);
        JTable flightTable = new JTable(flightTableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // gawing read-only ang lahat ng cells
            }
        };

        JScrollPane flightScroll = new JScrollPane(flightTable);

        // Fonts na gagamitin
        Font tabFont = new Font("SF UI Display", Font.PLAIN, 18);
        Font tableFont = new Font("SF UI Display", Font.PLAIN, 15);

        JButton home = new JButton("Home");
        JButton search = new JButton("Search");
        JButton add = new JButton("Add");
        JRadioButton oneWay = new JRadioButton("One Way Trip");
        JRadioButton roundTrip = new JRadioButton("Round Trip");
        JLabel from = new JLabel("From");
        JLabel to = new JLabel("To");
        JLabel passengers = new JLabel("Passengers");
        JLabel classes = new JLabel("Class");

        // Radio button
        ButtonGroup tripTypeGroup = new ButtonGroup();
        tripTypeGroup.add(oneWay);
        tripTypeGroup.add(roundTrip);

        // Drop dowwn component
        JComboBox<String> fromComboBox = new JComboBox<>(fromOptions);
        JComboBox<String> toComboBox = new JComboBox<>(toOptions);
        JComboBox<String> passengersComboBox = new JComboBox<>(passengerOptions);
        JComboBox<String> classComboBox = new JComboBox<>(classOptions);

        // Set fonts
        home.setFont(tabFont);
        search.setFont(tabFont);
        oneWay.setFont(tabFont);
        roundTrip.setFont(tabFont);
        from.setFont(tabFont);
        to.setFont(tabFont);
        passengers.setFont(tabFont);
        classes.setFont(tabFont);
        fromComboBox.setFont(tabFont);
        toComboBox.setFont(tabFont);
        passengersComboBox.setFont(tabFont);
        classComboBox.setFont(tabFont);
        flightTable.setFont(tableFont);
        add.setFont(tabFont);
        flightTable.getTableHeader().setFont(tableFont);

        home.addActionListener((ActionEvent e) -> {
            Home home1 = new Home();
            home1.setVisible(true);
            Guest.this.dispose();
        });

        search.addActionListener((ActionEvent e) -> {
            // Kukunin yung item na nakaselect don sa drop down then titignan if may magmatch na flights
            String fromLocation = (String) fromComboBox.getSelectedItem();
            String toLocation = (String) toComboBox.getSelectedItem();

            refreshFlightTable(flightTable, fromLocation, toLocation);
            // Show message kung walang available flights
            if (flightTable.getRowCount() == 0) {
                JOptionPane.showMessageDialog(panel, "No flights available.", "No Results", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        add.addActionListener((ActionEvent e) -> {

            // Check kung hindi pa napili ng trip type
            if (!oneWay.isSelected() && !roundTrip.isSelected()) {
                JOptionPane.showMessageDialog(
                        panel,
                        "Please select a trip type.",
                        "Trip Type Required",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Check kung may selected flight na
            int selectedRow = flightTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(
                        panel,
                        "Please select a flight first.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Set trip type sa booking field sa detaiils tab makikita
            if (oneWay.isSelected()) {
                tripField.setText("One Way");
            } else {
                tripField.setText("Round Trip");
            }

            // Kukuha ang details ng flight at ilalagay sa details tab
            fromField.setText(flightTable.getValueAt(selectedRow, 3).toString());
            toField.setText(flightTable.getValueAt(selectedRow, 4).toString());
            classesField.setText(classComboBox.getSelectedItem().toString());
            departuresField.setText(flightTable.getValueAt(selectedRow, 1).toString());
            arriveField.setText(flightTable.getValueAt(selectedRow, 2).toString());
            passengerField.setText(passengersComboBox.getSelectedItem().toString());
            departureField.setText(flightTable.getValueAt(selectedRow, 5).toString());
            arrivalField.setText(flightTable.getValueAt(selectedRow, 6).toString());
            paymentField.setText(flightTable.getValueAt(selectedRow, 7).toString());

            // Success message
            JOptionPane.showMessageDialog(
                    panel,
                    "Flight added successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Yung foreground is font color and yung background is bgcolor
        oneWay.setOpaque(true);
        oneWay.setBackground(new Color(52, 112, 209));
        oneWay.setForeground(Color.WHITE);
        roundTrip.setOpaque(true);
        roundTrip.setBackground(new Color(52, 112, 209));
        roundTrip.setForeground(Color.WHITE);

        from.setForeground(Color.WHITE);
        to.setForeground(Color.WHITE);
        passengers.setForeground(Color.WHITE);
        classes.setForeground(Color.WHITE);

        oneWay.setBounds(80, 120, 200, 30);
        roundTrip.setBounds(380, 120, 120, 30);

        from.setBounds(80, 165, 120, 30);
        to.setBounds(380, 165, 120, 30);

        fromComboBox.setBounds(80, 200, 250, 30);
        toComboBox.setBounds(380, 200, 250, 30);

        passengers.setBounds(80, 255, 120, 30);
        classes.setBounds(380, 255, 120, 30);

        passengersComboBox.setBounds(80, 290, 250, 30);
        classComboBox.setBounds(380, 290, 250, 30);

        search.setBounds(80, 350, 250, 30);
        add.setBounds(380, 350, 250, 30);

        home.setBounds(600, 20, 100, 30);

        flightScroll.setBounds(0, 400, 730, 230);

        panel.add(logoLabel);
        panel.add(brandText);
        panel.add(home);
        panel.add(search);
        panel.add(oneWay);
        panel.add(roundTrip);
        panel.add(from);
        panel.add(to);
        panel.add(fromComboBox);
        panel.add(toComboBox);
        panel.add(passengersComboBox);
        panel.add(classComboBox);
        panel.add(passengers);
        panel.add(classes);
        panel.add(flightScroll);
        panel.add(add);

        return panel;
    }

    private boolean isValidComEmail(String email) {
        // Chine-check gamit ang regular expression (regex) kung ang email:
        // 1. Nagsisimula sa letters, numbers, dots, underscores, percent, plus, o minus
        // 2. May "@" symbol
        // 3. Sumusunod ang domain name na may letters, numbers, dots o hyphens
        // 4. Nagtatapos sa ".com"
        return email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$");
    }

    private void setNumericOnly(JTextField textField) {
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent evt) {
                // Same lang to sa kanina na dapat numbers lang yung itatype and di magaccept ng letters
                char ch = evt.getKeyChar();
                if (!Character.isDigit(ch) && ch != '\b') {
                    evt.consume();
                }
            }
        });
    }

    private JPanel PaymentTab() {

        JPanel payment = new JPanel(null);
        // Fonts declaration
        Font tabFont = new Font("SF UI Display", Font.PLAIN, 18);
        Font tabFonts = new Font("SF UI Display", Font.PLAIN, 20);

        JLabel creditCard = new JLabel("Credit Card");
        JLabel cardNumber = new JLabel("Credit Card Number");
        JLabel cardholder = new JLabel("Cardholder's Name");
        JLabel expiryDate = new JLabel("Expiry Date");
        JLabel securityCode = new JLabel("Security Code");
        JLabel cCallingCode = new JLabel("Country Calling Code");
        JLabel cardHolderInfo = new JLabel("Card Holder's Information");
        JLabel email = new JLabel("Email");
        JLabel contactNumber = new JLabel("Contact Number");
        JLabel billingAddress = new JLabel("Billing Address");
        JLabel address = new JLabel("Address");
        JLabel zipCode = new JLabel("Zip Code");
        JLabel city = new JLabel("City");
        JLabel country = new JLabel("Country");

        // Option para sa drop down components
        JComboBox<String> creditCardComboBox = new JComboBox<>(
                new String[]{"Visa", "Gcash", "Mastercard"}
        );

        JComboBox<String> countryComboBox = new JComboBox<>(
                new String[]{
                    "Select Country",
                    "Philippines",
                    "United States",
                    "Canada",
                    "United Kingdom",
                    "Australia",
                    "Japan",
                    "South Korea",
                    "Singapore"
                }
        );

        JTextField cnameInput = new JTextField();
        JTextField cnumbersInput = new JTextField();
        JTextField secCodeInput = new JTextField();
        JTextField emailInput = new JTextField();
        JTextField cnumberInput = new JTextField();
        JTextField callingCodeInput = new JTextField();
        JTextField addressInput = new JTextField();
        JTextField zipCodeInput = new JTextField();
        JTextField cityInput = new JTextField();

        JButton home = new JButton("Home");
        JButton pay = new JButton("Pay");
        JButton reset = new JButton("Reset");

        JDateChooser expiryDateChooser = new JDateChooser();
        // Format para sa datechoose na component
        expiryDateChooser.setDateFormatString("MM yy");
        expiryDateChooser.setMinSelectableDate(new Date());

        creditCard.setFont(tabFont);
        cardholder.setFont(tabFont);
        cardNumber.setFont(tabFont);
        cnumbersInput.setFont(tabFont);
        expiryDate.setFont(tabFont);
        expiryDateChooser.setFont(tabFont);
        securityCode.setFont(tabFont);
        cCallingCode.setFont(tabFont);
        cardHolderInfo.setFont(tabFonts);
        email.setFont(tabFont);
        contactNumber.setFont(tabFont);
        billingAddress.setFont(tabFonts);
        address.setFont(tabFont);
        zipCode.setFont(tabFont);
        city.setFont(tabFont);
        country.setFont(tabFont);

        creditCardComboBox.setFont(tabFont);
        countryComboBox.setFont(tabFont);
        cnameInput.setFont(tabFont);
        secCodeInput.setFont(tabFont);
        emailInput.setFont(tabFont);
        cnumberInput.setFont(tabFont);
        callingCodeInput.setFont(tabFont);
        addressInput.setFont(tabFont);
        zipCodeInput.setFont(tabFont);
        cityInput.setFont(tabFont);

        home.setFont(tabFont);
        pay.setFont(tabFont);
        reset.setFont(tabFont);

        pay.addActionListener(e -> {

            // Check kung valid ba yung email na pinasok ng user at nagtatapos sa.com
            if (!isValidComEmail(emailInput.getText())) {
                // Kung hindi valid, magpopopup ng warning message sa user
                JOptionPane.showMessageDialog(
                        payment,
                        "Please enter a valid email address ending with .com",
                        "Invalid Email",
                        JOptionPane.WARNING_MESSAGE
                );
                emailInput.requestFocus();
                return;
            }

            // Dito ichecheck if empty yung mga cell
            if (creditCardComboBox.getSelectedItem() == null
                    || cnameInput.getText().isEmpty()
                    || expiryDateChooser.getDate() == null
                    || secCodeInput.getText().isEmpty()
                    || emailInput.getText().isEmpty()
                    || cnumberInput.getText().isEmpty()
                    || callingCodeInput.getText().isEmpty()
                    || addressInput.getText().isEmpty()
                    || zipCodeInput.getText().isEmpty()
                    || cityInput.getText().isEmpty()
                    || countryComboBox.getSelectedIndex() == 0) {

                JOptionPane.showMessageDialog(
                        payment,
                        "Please fill all fields.",
                        "Incomplete Information",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Kinukuha yung date na pinili ng user sa expiry date picker
            Calendar selectedCal = Calendar.getInstance();
            selectedCal.setTime(expiryDateChooser.getDate());
            // Sine-set yung date sa last day ng selected month para siguradong whole month valid
            selectedCal.set(Calendar.DAY_OF_MONTH,
                    selectedCal.getActualMaximum(Calendar.DAY_OF_MONTH));

            // Kinukuha yung current date para icompare
            Calendar currentCal = Calendar.getInstance();

            // Ichecheck kung expired na yung card
            if (selectedCal.before(currentCal)) {
                JOptionPane.showMessageDialog(
                        payment,
                        "The card expiry date is already expired.",
                        "Invalid Expiry Date",
                        JOptionPane.WARNING_MESSAGE
                );
                expiryDateChooser.requestFocus();
                return;
            }
            // Kapag nakuha na yung mga details, iseset text yung mga yon sa mga fields na andyan sa baba sa may details tab
            creditField.setText(creditCardComboBox.getSelectedItem().toString());
            cnameField.setText(cnameInput.getText());
            expField.setText(new SimpleDateFormat("MM yy").format(expiryDateChooser.getDate()));
            secCodeField.setText(secCodeInput.getText());
            emailField.setText(emailInput.getText());
            cnumberField.setText(cnumberInput.getText());
            creditnumberField.setText(cnumbersInput.getText());
            callingCodeField.setText(callingCodeInput.getText());
            addressField.setText(addressInput.getText());
            zipCodeField.setText(zipCodeInput.getText());
            cityField.setText(cityInput.getText());
            countryField.setText(countryComboBox.getSelectedItem().toString());

            JOptionPane.showMessageDialog(
                    payment,
                    "Payment successful!",
                    "Payment Status",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        home.addActionListener((ActionEvent e) -> {
            Home home1 = new Home();
            home1.setVisible(true);
            Guest.this.dispose();
        });

        reset.addActionListener(e -> {
            // Reset logic
            creditCardComboBox.setSelectedIndex(0);
            countryComboBox.setSelectedIndex(0);
            cnameInput.setText("");
            secCodeInput.setText("");
            emailInput.setText("");
            cnumberInput.setText("");
            cnumbersInput.setText("");
            callingCodeInput.setText("");
            addressInput.setText("");
            zipCodeInput.setText("");
            cityInput.setText("");
            expiryDateChooser.setDate(null);
        });

        // Dito tinawag yung mga fields kanina na dapat numbers lang yungitatype
        setNumericOnly(cnumberInput);
        setNumericOnly(secCodeInput);
        setNumericOnly(callingCodeInput);
        setNumericOnly(zipCodeInput);
        setNumericOnly(cnumbersInput);

        creditCard.setForeground(Color.WHITE);
        cardNumber.setForeground(Color.WHITE);
        cardholder.setForeground(Color.WHITE);
        expiryDate.setForeground(Color.WHITE);
        securityCode.setForeground(Color.WHITE);
        cCallingCode.setForeground(Color.WHITE);
        cardHolderInfo.setForeground(Color.WHITE);
        email.setForeground(Color.WHITE);
        contactNumber.setForeground(Color.WHITE);
        billingAddress.setForeground(Color.WHITE);
        address.setForeground(Color.WHITE);
        zipCode.setForeground(Color.WHITE);
        city.setForeground(Color.WHITE);
        country.setForeground(Color.WHITE);

        creditCard.setBounds(20, 34, 150, 25);
        cardholder.setBounds(320, 34, 200, 25);
        creditCardComboBox.setBounds(20, 65, 250, 30);
        cnameInput.setBounds(320, 65, 250, 30);

        expiryDate.setBounds(20, 105, 150, 25);
        securityCode.setBounds(400, 105, 200, 25);
        expiryDateChooser.setBounds(20, 135, 125, 30);
        secCodeInput.setBounds(400, 135, 170, 30);
        cardNumber.setBounds(173, 105, 200, 25);
        cnumbersInput.setBounds(173, 135, 200, 30);

        cardHolderInfo.setBounds(20, 200, 300, 30);
        email.setBounds(20, 235, 100, 25);
        emailInput.setBounds(20, 265, 550, 30);

        contactNumber.setBounds(20, 305, 200, 25);
        cCallingCode.setBounds(320, 305, 200, 25);
        cnumberInput.setBounds(20, 335, 250, 30);
        callingCodeInput.setBounds(320, 335, 250, 30);

        billingAddress.setBounds(20, 390, 200, 30);
        address.setBounds(20, 425, 150, 25);
        zipCode.setBounds(320, 425, 150, 25);
        addressInput.setBounds(20, 455, 250, 30);
        zipCodeInput.setBounds(320, 455, 250, 30);

        city.setBounds(20, 495, 150, 25);
        country.setBounds(320, 495, 150, 25);
        cityInput.setBounds(20, 525, 250, 30);
        countryComboBox.setBounds(320, 525, 250, 30);

        home.setBounds(600, 20, 100, 30);
        pay.setBounds(490, 570, 95, 35);
        reset.setBounds(600, 570, 95, 35);

        payment.add(creditCard);
        payment.add(creditCardComboBox);
        payment.add(cardholder);
        payment.add(cardNumber);
        payment.add(cnumbersInput);
        payment.add(expiryDate);
        payment.add(expiryDateChooser);
        payment.add(securityCode);
        payment.add(cardHolderInfo);
        payment.add(email);
        payment.add(contactNumber);
        payment.add(cCallingCode);
        payment.add(billingAddress);
        payment.add(address);
        payment.add(zipCode);
        payment.add(city);
        payment.add(country);
        payment.add(cnameInput);
        payment.add(secCodeInput);
        payment.add(emailInput);
        payment.add(cnumberInput);
        payment.add(callingCodeInput);
        payment.add(addressInput);
        payment.add(zipCodeInput);
        payment.add(cityInput);
        payment.add(countryComboBox);
        payment.add(home);
        payment.add(pay);
        payment.add(reset);

        return payment;
    }

    private JPanel DetailsTab() {
        JPanel details = new JPanel();
        details.setLayout(null);

        // Fonts
        Font tabFont = new Font("SF UI Display", Font.PLAIN, 18);

        JLabel trip = new JLabel("Trip");
        JLabel from = new JLabel("From");
        JLabel to = new JLabel("To");
        JLabel classes = new JLabel("Class");
        JLabel departure = new JLabel("Departure");
        JLabel arrive = new JLabel("Arrival");
        JLabel passenger = new JLabel("Passengers");
        JLabel credit = new JLabel("Credit Card");
        JLabel creditcardNumber = new JLabel("Credit Card Number");
        JLabel cname = new JLabel("Cardholder's Name");
        JLabel exp = new JLabel("Expiry Date");
        JLabel secCode = new JLabel("Security Code");
        JLabel callingCode = new JLabel("Country Calling Code");
        JLabel email = new JLabel("Email");
        JLabel cnumber = new JLabel("Contact Number");
        JLabel address = new JLabel("Address");
        JLabel zip = new JLabel("Zip Code");
        JLabel city = new JLabel("City");
        JLabel country = new JLabel("Country");
        JLabel payment = new JLabel("Price");
        JLabel timeDeparture = new JLabel("Departure");
        JLabel timeArrival = new JLabel("Arrival");
        JButton home = new JButton("Home");
        JButton book = new JButton("Book");

        // Dito na tinawag mula sa taas yung mga fields kasi gagamitin sa ibat ibang part ng system
        tripField = new JTextField();
        fromField = new JTextField();
        toField = new JTextField();
        classesField = new JTextField();
        departuresField = new JTextField();
        arriveField = new JTextField();
        passengerField = new JTextField();
        creditField = new JTextField();
        cnameField = new JTextField();
        creditnumberField = new JTextField();
        expField = new JTextField();
        secCodeField = new JTextField();
        emailField = new JTextField();
        cnumberField = new JTextField();
        callingCodeField = new JTextField();
        addressField = new JTextField();
        zipCodeField = new JTextField();
        cityField = new JTextField();
        countryField = new JTextField();
        paymentField = new JTextField();
        departureField = new JTextField();
        arrivalField = new JTextField();

        trip.setFont(tabFont);
        from.setFont(tabFont);
        to.setFont(tabFont);
        classes.setFont(tabFont);
        departure.setFont(tabFont);
        arrive.setFont(tabFont);
        passenger.setFont(tabFont);
        credit.setFont(tabFont);
        cname.setFont(tabFont);
        creditcardNumber.setFont(tabFont);
        exp.setFont(tabFont);
        secCode.setFont(tabFont);
        email.setFont(tabFont);
        cnumber.setFont(tabFont);
        callingCode.setFont(tabFont);
        address.setFont(tabFont);
        zip.setFont(tabFont);
        city.setFont(tabFont);
        country.setFont(tabFont);
        payment.setFont(tabFont);
        timeDeparture.setFont(tabFont);
        timeArrival.setFont(tabFont);
        departureField.setFont(tabFont);
        arrivalField.setFont(tabFont);

        tripField.setFont(tabFont);
        fromField.setFont(tabFont);
        toField.setFont(tabFont);
        classesField.setFont(tabFont);
        departuresField.setFont(tabFont);
        arriveField.setFont(tabFont);
        passengerField.setFont(tabFont);
        creditField.setFont(tabFont);
        cnameField.setFont(tabFont);
        creditnumberField.setFont(tabFont);
        expField.setFont(tabFont);
        secCodeField.setFont(tabFont);
        emailField.setFont(tabFont);
        cnumberField.setFont(tabFont);
        callingCodeField.setFont(tabFont);
        addressField.setFont(tabFont);
        zipCodeField.setFont(tabFont);
        cityField.setFont(tabFont);
        countryField.setFont(tabFont);
        paymentField.setFont(tabFont);
        home.setFont(tabFont);
        book.setFont(tabFont);

        tripField.setEditable(false);
        fromField.setEditable(false);
        toField.setEditable(false);
        classesField.setEditable(false);
        departuresField.setEditable(false);
        arriveField.setEditable(false);
        passengerField.setEditable(false);

        creditField.setEditable(false);
        expField.setEditable(false);
        creditnumberField.setEditable(false);

        cnameField.setEditable(false);
        secCodeField.setEditable(false);
        emailField.setEditable(false);
        cnumberField.setEditable(false);
        callingCodeField.setEditable(false);
        addressField.setEditable(false);
        zipCodeField.setEditable(false);
        cityField.setEditable(false);
        countryField.setEditable(false);
        paymentField.setEditable(false);
        departureField.setEditable(false);
        arrivalField.setEditable(false);

        home.addActionListener((ActionEvent e) -> {
            Home home1 = new Home();
            home1.setVisible(true);
            Guest.this.dispose();
        });

        book.addActionListener(e -> {
            // Ichecheck if empty yung mga fields
            if (tripField.getText().isEmpty() || fromField.getText().isEmpty() || toField.getText().isEmpty()
                    || classesField.getText().isEmpty() || departuresField.getText().isEmpty() || arriveField.getText().isEmpty()
                    || passengerField.getText().isEmpty() || creditField.getText().isEmpty() || cnameField.getText().isEmpty()
                    || expField.getText().isEmpty() || secCodeField.getText().isEmpty() || emailField.getText().isEmpty()
                    || cnumberField.getText().isEmpty() || creditnumberField.getText().isEmpty() || callingCodeField.getText().isEmpty() || addressField.getText().isEmpty()
                    || zipCodeField.getText().isEmpty() || cityField.getText().isEmpty() || countryField.getText().isEmpty()
                    || paymentField.getText().isEmpty() || departureField.getText().isEmpty() || arrivalField.getText().isEmpty()) {

                // Magpapakita ng warning message kung may kulang
                JOptionPane.showMessageDialog(details, "Please fill all fields.", "Incomplete Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // Database connection once again, dapat dito tugma e 
                Connection con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/admin_flightsdb",
                        "root",
                        "082406Sean"
                );
                // I-parse yung departure at return date sa tamang format
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy");
                java.util.Date depDate = sdf.parse(departuresField.getText());
                java.util.Date retDate = sdf.parse(arriveField.getText());

                // SQL query para i-insert yung booking info sa bookings table
                String bookingSQL
                        = "INSERT INTO bookings (trip, departure_city, arrival_city, departure_date, return_date, "
                        + "time_departure, time_arrival, passengers, class, price) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement bookingStmt
                        = con.prepareStatement(bookingSQL, Statement.RETURN_GENERATED_KEYS);

                // Set values sa prepared statement galing sa input fields, kukunin yung mga info na nilagay ni user
                bookingStmt.setString(1, tripField.getText());
                bookingStmt.setString(2, fromField.getText());
                bookingStmt.setString(3, toField.getText());
                bookingStmt.setDate(4, new java.sql.Date(depDate.getTime()));
                bookingStmt.setDate(5, new java.sql.Date(retDate.getTime()));
                bookingStmt.setString(6, departureField.getText());
                bookingStmt.setString(7, arrivalField.getText());
                bookingStmt.setInt(8, Integer.parseInt(passengerField.getText()));
                bookingStmt.setString(9, classesField.getText());
                bookingStmt.setString(10, paymentField.getText());

                // I-execute yung booking insert
                bookingStmt.executeUpdate();

                // Kunin yung auto-generated booking ID para gamitin sa payments table
                ResultSet rs = bookingStmt.getGeneratedKeys();
                int bookingId = 0;
                if (rs.next()) {
                    bookingId = rs.getInt(1);
                }

                // Format expiry date
                SimpleDateFormat expSdf = new SimpleDateFormat("MM yy");
                java.util.Date expiry = expSdf.parse(expField.getText());

                // SQL Query kasi magiinsert ng data don sa table at database
                String paymentSQL
                        = "INSERT INTO payments (booking_id, credit_card, cardholder_name, creditcard_number, expiry_date, "
                        + "security_code, email, contact_number, calling_code,  address, zip_code, city, country) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement paymentStmt = con.prepareStatement(paymentSQL);

                // Set values sa prepared statement galing sa input fields, kukunin yung mga info na nilagay ni user sa mga fields na to
                paymentStmt.setInt(1, bookingId);
                paymentStmt.setString(2, creditField.getText());
                paymentStmt.setString(3, cnameField.getText());
                paymentStmt.setString(4, creditnumberField.getText());
                paymentStmt.setDate(5, new java.sql.Date(expiry.getTime()));
                paymentStmt.setString(6, secCodeField.getText());
                paymentStmt.setString(7, emailField.getText());
                paymentStmt.setString(8, cnumberField.getText());
                paymentStmt.setString(9, callingCodeField.getText());
                paymentStmt.setString(10, addressField.getText());
                paymentStmt.setString(11, zipCodeField.getText());
                paymentStmt.setString(12, cityField.getText());
                paymentStmt.setString(13, countryField.getText());

                paymentStmt.executeUpdate();

                // Pag successful, ipapakita success message
                JOptionPane.showMessageDialog(details,
                        "Booking completed successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                con.close();

            } catch (Exception ex) {
                // Error message
                JOptionPane.showMessageDialog(details,
                        "Booking failed. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        trip.setForeground(Color.WHITE);
        from.setForeground(Color.WHITE);
        to.setForeground(Color.WHITE);
        classes.setForeground(Color.WHITE);
        departure.setForeground(Color.WHITE);
        arrive.setForeground(Color.WHITE);
        passenger.setForeground(Color.WHITE);
        credit.setForeground(Color.WHITE);
        cname.setForeground(Color.WHITE);
        creditcardNumber.setForeground(Color.WHITE);
        exp.setForeground(Color.WHITE);
        secCode.setForeground(Color.WHITE);
        callingCode.setForeground(Color.WHITE);
        email.setForeground(Color.WHITE);
        cnumber.setForeground(Color.WHITE);
        address.setForeground(Color.WHITE);
        zip.setForeground(Color.WHITE);
        city.setForeground(Color.WHITE);
        country.setForeground(Color.WHITE);
        payment.setForeground(Color.WHITE);
        timeDeparture.setForeground(Color.WHITE);
        timeArrival.setForeground(Color.WHITE);

        home.setBounds(600, 20, 100, 30);
        book.setBounds(600, 580, 100, 30);

        trip.setBounds(25, 35, 200, 25);
        from.setBounds(258, 35, 200, 25);
        to.setBounds(490, 35, 200, 25);
        tripField.setBounds(25, 65, 210, 30);
        fromField.setBounds(258, 65, 210, 30);
        toField.setBounds(490, 65, 210, 30);

        classes.setBounds(25, 120, 200, 25);
        departure.setBounds(258, 120, 200, 25);
        arrive.setBounds(490, 120, 200, 25);
        classesField.setBounds(25, 150, 210, 30);
        departuresField.setBounds(258, 150, 210, 30);
        arriveField.setBounds(490, 150, 210, 30);

        credit.setBounds(25, 210, 250, 25);
        creditcardNumber.setBounds(145, 210, 300, 25);
        cname.setBounds(365, 210, 200, 25);
        passenger.setBounds(550, 210, 200, 25);
        creditField.setBounds(25, 240, 100, 30);
        cnameField.setBounds(365, 240, 165, 30);
        passengerField.setBounds(550, 240, 155, 30);
        creditnumberField.setBounds(145, 240, 200, 30);

        exp.setBounds(25, 300, 200, 25);
        secCode.setBounds(258, 300, 200, 25);
        callingCode.setBounds(490, 300, 300, 25);
        expField.setBounds(25, 330, 210, 30);
        secCodeField.setBounds(258, 330, 210, 30);
        callingCodeField.setBounds(490, 330, 210, 30);

        email.setBounds(25, 390, 200, 25);
        cnumber.setBounds(258, 390, 300, 25);
        address.setBounds(490, 390, 200, 25);
        emailField.setBounds(25, 420, 210, 30);
        cnumberField.setBounds(258, 420, 210, 30);
        addressField.setBounds(490, 420, 210, 30);

        zip.setBounds(25, 470, 200, 25);
        city.setBounds(258, 470, 210, 25);
        country.setBounds(490, 470, 200, 25);
        zipCodeField.setBounds(25, 500, 210, 30);
        cityField.setBounds(258, 500, 210, 30);
        countryField.setBounds(490, 500, 210, 30);

        payment.setBounds(25, 550, 200, 25);
        timeDeparture.setBounds(258, 550, 200, 25);
        timeArrival.setBounds(490, 550, 200, 25);
        paymentField.setBounds(25, 580, 170, 30);
        departureField.setBounds(215, 580, 170, 30);
        arrivalField.setBounds(405, 580, 170, 30);

        details.add(trip);
        details.add(tripField);
        details.add(from);
        details.add(fromField);
        details.add(to);
        details.add(toField);
        details.add(classes);
        details.add(classesField);
        details.add(departure);
        details.add(departureField);
        details.add(arrive);
        details.add(arriveField);
        details.add(passenger);
        details.add(passengerField);
        details.add(credit);
        details.add(creditField);
        details.add(cname);
        details.add(cnameField);
        details.add(creditcardNumber);
        details.add(creditnumberField);
        details.add(exp);
        details.add(expField);
        details.add(secCode);
        details.add(secCodeField);
        details.add(email);
        details.add(emailField);
        details.add(cnumber);
        details.add(cnumberField);
        details.add(callingCode);
        details.add(callingCodeField);
        details.add(address);
        details.add(addressField);
        details.add(zip);
        details.add(zipCodeField);
        details.add(city);
        details.add(cityField);
        details.add(country);
        details.add(countryField);
        details.add(payment);
        details.add(paymentField);
        details.add(timeDeparture);
        details.add(departuresField);
        details.add(timeArrival);
        details.add(arrivalField);
        details.add(home);
        details.add(book);

        return details;
    }

    private JPanel AboutTab() {

        JPanel panel = new JPanel(null);

        // Load ng logo image at ilalagay sa panel
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/images/logos.png"));
        JLabel logo = new JLabel(logoIcon);
        logo.setBounds(275, 150, logoIcon.getIconWidth(), logoIcon.getIconHeight());
        panel.add(logo);

        // Title ng airline sa ilalim ng logo
        JLabel title = new JLabel("Aero Pacifica Airlines");
        title.setFont(new Font("SF UI Display", Font.BOLD, 50));
        title.setBounds(200, 450, 500, 45);

        // About text, naka-html para ma-center at maayos yung formatting
        JLabel about = new JLabel(
                "<html>"
                + "<div style='width:520px; text-align:center;'>"
                + "Aero Pacifica Airlines is an emerging Philippine carrier committed to providing "
                + "reliable service, efficient operations, and comfortable travel experience. "
                + "That focuses on connecting local destinations with dependable schedules, "
                + "modern aircraft, and customer centered support."
                + "</div>"
                + "</html>"
        );

        // Fonts at colors para sa title at about text
        about.setFont(new Font("SF UI Display", Font.PLAIN, 18));
        title.setForeground(Color.WHITE);
        about.setForeground(Color.WHITE);

        about.setBounds(160, 280, 520, 160);

        panel.add(title);
        panel.add(about);

        return panel;
    }

}
