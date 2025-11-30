package gui.swing;

import dao.CustomerDao;
import dao.ReservationDao;
import dao.RoomDao;
import models.Room;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class CustomerReservationFrame extends JFrame {

    private final CustomerDao customerDao = new CustomerDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final RoomDao roomDao = new RoomDao();

    // Inputs
    private final JTextField firstName = new JTextField(16);
    private final JTextField lastName  = new JTextField(16);
    private final JTextField phone     = new JTextField(16);
    private final JTextField email     = new JTextField(20);

    private final JComboBox<String> roomType = new JComboBox<>(new String[]{"Standard","Deluxe","Suite"});
    private final JTextField checkIn  = new JTextField(10);  // YYYY-MM-DD
    private final JTextField checkOut = new JTextField(10);  // YYYY-MM-DD

    private final DefaultListModel<Room> roomsModel = new DefaultListModel<>();
    private final JList<Room> roomsList = new JList<>(roomsModel);

    private final JLabel status = new JLabel(" ");

    public CustomerReservationFrame() {
        super("The Cortez Hotel — Online Reservation");

        // 🔹 Load Cortez Hotel icon from gui/swing/icons (relative to this class)
        try {
            java.net.URL iconUrl = CustomerReservationFrame.class.getResource("icons/cortez_castle_32px.png");
            System.out.println("DEBUG CustomerReservationFrame icon: " + iconUrl);
            if (iconUrl != null) {
                setIconImage(new ImageIcon(iconUrl).getImage());
            } else {
                System.out.println("WARNING: CustomerReservationFrame icon not found at gui/swing/icons/cortez_castle_32px.png");
            }
        } catch (Exception ex) {
            System.out.println("Icon load error in CustomerReservationFrame: " + ex.getMessage());
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 520);
        setLocationRelativeTo(null);

        HotelTheme.styleMainFrame(this); // window background / base theme

        // --- form layout ---
        var form = new JPanel(new GridBagLayout());
        HotelTheme.stylePanel(form); // 🔵 make form navy

        var gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,8,6,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        addRow(form, gbc, r++, "First Name:", firstName);
        addRow(form, gbc, r++, "Last Name:", lastName);
        addRow(form, gbc, r++, "Phone:", phone);
        addRow(form, gbc, r++, "Email:", email);
        addRow(form, gbc, r++, "Room Type:", roomType);
        addRow(form, gbc, r++, "Check-in (YYYY-MM-DD):", checkIn);
        addRow(form, gbc, r++, "Check-out (YYYY-MM-DD):", checkOut);

        var btnFind = HotelTheme.primaryButton("Find Available Rooms");
        btnFind.addActionListener(e -> onFindRooms());
        var btnReserve = HotelTheme.primaryButton("Reserve Selected Room");
        btnReserve.addActionListener(e -> onReserve());

        var buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        HotelTheme.stylePanel(buttons); // 🔵 navy buttons panel
        buttons.add(btnFind);
        buttons.add(btnReserve);

        // put form + list side by side
        var left = new JPanel(new BorderLayout());
        HotelTheme.stylePanel(left); // 🔵 navy left side
        left.add(form, BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);

        var roomsScroll = new JScrollPane(roomsList);
        HotelTheme.styleScrollPane(roomsScroll);

        roomsScroll.getViewport().setBackground(HotelTheme.NAVY_DARK); // 🔵 scroll background
        roomsScroll.setBorder(null);

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, roomsScroll);
        split.setResizeWeight(0.6);
        split.setBackground(HotelTheme.NAVY_DARK);
        split.setBorder(null);

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        HotelTheme.styleDarkPanel(header);
        JLabel title = new JLabel("The Cortez Hotel — Reservation");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        HotelTheme.styleLabel(title);
        title.setBorder(new javax.swing.border.EmptyBorder(10, 16, 10, 16));
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Luxury stay • Odessa, TX");
        HotelTheme.styleMutedLabel(subtitle);
        subtitle.setBorder(new javax.swing.border.EmptyBorder(10, 0, 10, 16));
        header.add(subtitle, BorderLayout.EAST);

        // Main content panel
        var panel = new JPanel(new BorderLayout());
        HotelTheme.stylePanel(panel); // 🔵 main background
        panel.add(header, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);

        status.setForeground(HotelTheme.SOFT_YELLOW);
        status.setBackground(HotelTheme.NAVY_DARK);
        status.setOpaque(true);
        status.setBorder(new javax.swing.border.EmptyBorder(4, 8, 6, 8));
        panel.add(status, BorderLayout.SOUTH);

        setContentPane(panel);

        // minor UX: limit length
        limitLength(firstName, 40);
        limitLength(lastName, 40);
        limitLength(phone, 20);
        limitLength(email, 100);

        roomsList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lbl = new JLabel(String.format("#%s | %s | $%.2f",
                    value.getRoomNumber(), value.getRoomType(), value.getPricePerNight()));
            lbl.setOpaque(true);
            if (isSelected) {
                lbl.setBackground(new Color(30, 50, 90));
                lbl.setForeground(HotelTheme.SOFT_YELLOW);
            } else {
                lbl.setBackground(HotelTheme.NAVY_DARK);
                lbl.setForeground(HotelTheme.TEXT_PRIMARY);
            }
            return lbl;
        });
        HotelTheme.styleList(roomsList);
    }

    private void onFindRooms() {
        status.setText(" ");
        String f = firstName.getText().trim();
        String l = lastName.getText().trim();
        String ph = phone.getText().trim();
        String em = email.getText().trim();

        if (!validName(f) || !validName(l)) { status.setText("Enter a valid first/last name."); return; }
        if (!validPhone(ph)) { status.setText("Enter a valid phone."); return; }
        if (!validEmail(em)) { status.setText("Enter a valid email."); return; }

        LocalDate in, out;
        try {
            in  = LocalDate.parse(checkIn.getText().trim());
            out = LocalDate.parse(checkOut.getText().trim());
        } catch (DateTimeParseException ex) {
            status.setText("Dates must be YYYY-MM-DD.");
            return;
        }
        if (!out.isAfter(in)) {
            status.setText("Check-out must be after check-in.");
            return;
        }

        String type = (String) roomType.getSelectedItem();
        List<Room> available = roomDao.getAvailableByTypeAndDates(type, in.toString(), out.toString());
        roomsModel.clear();
        available.forEach(roomsModel::addElement);
        if (available.isEmpty()) status.setText("No rooms available for those dates/type.");
    }

    private void onReserve() {
        status.setText(" ");
        Room selected = roomsList.getSelectedValue();
        if (selected == null) { status.setText("Select a room from the list."); return; }

        String f = firstName.getText().trim();
        String l = lastName.getText().trim();
        String ph = phone.getText().trim();
        String em = email.getText().trim();

        if (!validName(f) || !validName(l) || !validPhone(ph) || !validEmail(em)) {
            status.setText("Please correct your contact details first.");
            return;
        }

        LocalDate in, out;
        try {
            in  = LocalDate.parse(checkIn.getText().trim());
            out = LocalDate.parse(checkOut.getText().trim());
        } catch (DateTimeParseException ex) {
            status.setText("Dates must be YYYY-MM-DD.");
            return;
        }
        if (!out.isAfter(in)) {
            status.setText("Check-out must be after check-in.");
            return;
        }

        int customerId = customerDao.findOrCreateCustomer(f, l, ph, em);
        if (customerId == -1) { status.setText("Could not create/find customer."); return; }

        int reservationId = reservationDao.createReservationByCustomer(
                customerId, selected.getRoomId(), in.toString(), out.toString()
        );
        if (reservationId == -1) {
            status.setText("Failed to create reservation.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Reservation created!\nID: " + reservationId +
                            "\nRoom #" + selected.getRoomNumber() +
                            "\nDates: " + in + " → " + out,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }

    // ----- layout & validation helpers -----

    private void addRow(JPanel p, GridBagConstraints gbc, int r, String label, JComponent comp) {
        JLabel lbl = new JLabel(label);
        HotelTheme.styleLabel(lbl);
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0;
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.gridy = r; gbc.weightx = 1;
        p.add(comp, gbc);
    }

    private void limitLength(JTextField tf, int max) {
        tf.setDocument(new javax.swing.text.PlainDocument() {
            @Override public void insertString(int offs, String str, javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                if (str == null) return;
                if (getLength() + str.length() <= max) super.insertString(offs, str, a);
            }
        });
    }

    private boolean validName(String s) { return s.matches("[A-Za-zÀ-ÿ'\\- ]{1,40}"); }
    private boolean validPhone(String s) { return s.matches("[0-9+()\\- ]{7,20}"); }
    private boolean validEmail(String s) {
        return s.length() <= 100 && s.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }
}
