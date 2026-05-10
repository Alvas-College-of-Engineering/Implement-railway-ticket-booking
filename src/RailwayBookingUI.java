import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RailwayBookingUI extends JFrame
        implements ActionListener {

    JLabel titleLabel;

    JLabel nameLabel;
    JLabel sourceLabel;
    JLabel destinationLabel;
    JLabel trainLabel;
    JLabel dateLabel;
    JLabel seatLabel;

    JTextField nameField;
    JTextField sourceField;
    JTextField destinationField;
    JTextField dateField;

    JComboBox<String> trainBox;
    JComboBox<String> seatBox;

    JButton bookButton;
    JButton displayButton;

    JTextArea outputArea;

    RailwayBookingUI() {

        setTitle("Railway Ticket Booking System");

        setSize(750, 700);

        setLayout(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // TITLE
        titleLabel = new JLabel(
                "RAILWAY TICKET BOOKING SYSTEM"
        );

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        titleLabel.setBounds(150, 20, 500, 40);

        // PASSENGER NAME
        nameLabel = new JLabel("Passenger Name:");

        nameLabel.setBounds(70, 100, 150, 30);

        nameField = new JTextField();

        nameField.setBounds(250, 100, 220, 30);

        // SOURCE
        sourceLabel = new JLabel("Source:");

        sourceLabel.setBounds(70, 150, 150, 30);

        sourceField = new JTextField();

        sourceField.setBounds(250, 150, 220, 30);

        // DESTINATION
        destinationLabel = new JLabel("Destination:");

        destinationLabel.setBounds(70, 200, 150, 30);

        destinationField = new JTextField();

        destinationField.setBounds(250, 200, 220, 30);

        // TRAIN NUMBER
        trainLabel = new JLabel("Train Number:");

        trainLabel.setBounds(70, 250, 150, 30);

        String[] trains = {
                "201",
                "202",
                "203"
        };

        trainBox = new JComboBox<>(trains);

        trainBox.setBounds(250, 250, 220, 30);

        // JOURNEY DATE
        dateLabel = new JLabel("Journey Date:");

        dateLabel.setBounds(70, 300, 150, 30);

        dateField = new JTextField();

        dateField.setBounds(250, 300, 220, 30);

        // SEAT
        seatLabel = new JLabel("Seat:");

        seatLabel.setBounds(70, 350, 150, 30);

        String[] seats = {
                "A1","A2","A3","A4","A5",
                "B1","B2","B3","B4","B5",
                "C1","C2","C3","C4","C5"
        };

        seatBox = new JComboBox<>(seats);

        seatBox.setBounds(250, 350, 220, 30);

        // BOOK BUTTON
        bookButton = new JButton("Book Ticket");

        bookButton.setBounds(120, 430, 170, 45);

        bookButton.addActionListener(this);

        // DISPLAY BUTTON
        displayButton = new JButton("Display Bookings");

        displayButton.setBounds(330, 430, 190, 45);

        displayButton.addActionListener(this);


        outputArea = new JTextArea();

        outputArea.setEditable(false);

        outputArea.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

// Line Wrap
        outputArea.setLineWrap(true);

        outputArea.setWrapStyleWord(true);

// Scroll Pane
        JScrollPane scrollPane =
                new JScrollPane(outputArea);

        scrollPane.setBounds(70, 520, 600, 100);

// Scroll Bars
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS
        );

        // ADD COMPONENTS
        add(titleLabel);

        add(nameLabel);
        add(nameField);

        add(sourceLabel);
        add(sourceField);

        add(destinationLabel);
        add(destinationField);

        add(trainLabel);
        add(trainBox);

        add(dateLabel);
        add(dateField);

        add(seatLabel);
        add(seatBox);

        add(bookButton);
        add(displayButton);

        add(scrollPane);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // BOOK TICKET
        if(e.getSource() == bookButton) {

            String passengerName =
                    nameField.getText();

            String source =
                    sourceField.getText();

            String destination =
                    destinationField.getText();

            int trainNumber =
                    Integer.parseInt(
                            trainBox.getSelectedItem().toString()
                    );

            String journeyDate =
                    dateField.getText();

            String seat =
                    seatBox.getSelectedItem().toString();

            try {

                Connection con =
                        DBConnection.getConnection();

                // CHECK SEAT ALREADY BOOKED
                String checkQuery =
                        "SELECT * FROM bookings " +
                                "WHERE train_number=? " +
                                "AND seat_number=?";

                PreparedStatement checkPst =
                        con.prepareStatement(checkQuery);

                checkPst.setInt(1, trainNumber);

                checkPst.setString(2, seat);

                ResultSet rs =
                        checkPst.executeQuery();

                if(rs.next()) {

                    outputArea.setText(
                            "Seat Already Booked!"
                    );

                    return;
                }

                // INSERT BOOKING
                String query =
                        "INSERT INTO bookings " +
                                "(passenger_name," +
                                "source," +
                                "destination," +
                                "train_number," +
                                "journey_date," +
                                "seat_number) " +
                                "VALUES(?,?,?,?,?,?)";

                PreparedStatement pst =
                        con.prepareStatement(query);

                pst.setString(1, passengerName);

                pst.setString(2, source);

                pst.setString(3, destination);

                pst.setInt(4, trainNumber);

                pst.setString(5, journeyDate);

                pst.setString(6, seat);

                pst.executeUpdate();

                outputArea.setText(
                        "TICKET BOOKED SUCCESSFULLY!\n\n"
                );

                outputArea.append(
                        "Passenger Name: " +
                                passengerName + "\n"
                );

                outputArea.append(
                        "Source: " +
                                source + "\n"
                );

                outputArea.append(
                        "Destination: " +
                                destination + "\n"
                );

                outputArea.append(
                        "Train Number: " +
                                trainNumber + "\n"
                );

                outputArea.append(
                        "Seat: " +
                                seat + "\n"
                );

                outputArea.append(
                        "Journey Date: " +
                                journeyDate
                );

                con.close();
            }

            catch(Exception ex) {
                ex.printStackTrace();
            }
        }

        // DISPLAY BOOKINGS
        if(e.getSource() == displayButton) {

            try {

                Connection con =
                        DBConnection.getConnection();

                String query =
                        "SELECT * FROM bookings";

                Statement st =
                        con.createStatement();

                ResultSet rs =
                        st.executeQuery(query);

                outputArea.setText(
                        "ALL BOOKINGS\n\n"
                );

                while(rs.next()) {

                    outputArea.append(
                            "Passenger: " +
                                    rs.getString("passenger_name") +

                                    " | From: " +
                                    rs.getString("source") +

                                    " | To: " +
                                    rs.getString("destination") +

                                    " | Train: " +
                                    rs.getInt("train_number") +

                                    " | Seat: " +
                                    rs.getString("seat_number") +

                                    " | Date: " +
                                    rs.getString("journey_date") +

                                    "\n"
                    );
                }

                con.close();
            }

            catch(Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {

        new RailwayBookingUI();

    }
}