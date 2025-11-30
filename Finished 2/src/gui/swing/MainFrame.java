package gui.swing;

import dao.*;
import dao.SecurityEventDao;
import models.Reservation;
import models.Room;
import models.Service;
import models.User;
import models.SecurityEvent;          // ✅ ADD THIS IMPORT
import utils.BillingUtil;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;

public class MainFrame extends JFrame {

    // DAOs
    private final RoomDao roomDao = new RoomDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final ServiceDao serviceDao = new ServiceDao();
    private final ReservationServiceDao rsDao = new ReservationServiceDao();
    private final SecurityEventDao securityEventDao = new SecurityEventDao(); // ✅ already here

    private final User currentUser;

    // UI
    private final RoomsTableModel roomsModel = new RoomsTableModel();
    private final JTable roomsTable = new JTable(roomsModel);
    private final JTextArea console = new JTextArea(7, 80);

    public MainFrame(User user) {
        super("Hotel Management — " + user.getUsername() + " (" + user.getRole() + ")");
        this.currentUser = user;

        // ✅ KEEP ICON ONLY
        try {
            java.net.URL iconUrl = MainFrame.class.getResource("icons/cortez_castle_32px.png");
            System.out.println("DEBUG MainFrame icon: " + iconUrl);
            if (iconUrl != null) {
                setIconImage(new ImageIcon(iconUrl).getImage());
            } else {
                System.out.println("WARNING: MainFrame icon not found at gui/swing/icons/cortez_castle_32px.png");
            }
        } catch (Exception ex) {
            System.out.println("Icon load error in MainFrame: " + ex.getMessage());
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        var tabs = new JTabbedPane();
        tabs.addTab("Rooms", buildRoomsPanel());
        tabs.addTab("Reservations", buildReservationsPanel());

        // ✅ ADMIN ONLY TAB
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            tabs.addTab("Security Events", buildSecurityEventsPanel());
        }

        setContentPane(tabs);

        refreshRooms();
    }

    // ===== Rooms Tab =====
    private JPanel buildRoomsPanel() {
        var p = new JPanel(new BorderLayout(8,8));

        var toolbar = new JToolBar();
        toolbar.setFloatable(false);

        var btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshRooms());
        toolbar.add(btnRefresh);

        var btnSetAvailable = new JButton("Set Available");
        btnSetAvailable.addActionListener(e -> updateSelectedRoomStatus("Available"));
        toolbar.add(btnSetAvailable);

        var btnSetOccupied = new JButton("Set Occupied");
        btnSetOccupied.addActionListener(e -> updateSelectedRoomStatus("Occupied"));
        toolbar.add(btnSetOccupied);

        var btnSetMaint = new JButton("Set Maintenance");
        btnSetMaint.addActionListener(e -> updateSelectedRoomStatus("Maintenance"));
        toolbar.add(btnSetMaint);

        p.add(toolbar, BorderLayout.NORTH);
        p.add(new JScrollPane(roomsTable), BorderLayout.CENTER);

        console.setEditable(false);
        p.add(new JScrollPane(console), BorderLayout.SOUTH);
        return p;
    }

    private void refreshRooms() {
        roomsModel.setData(roomDao.getAllRooms());
    }

    private void updateSelectedRoomStatus(String status) {
        int row = roomsTable.getSelectedRow();
        if (row < 0) { toast("Select a room first."); return; }
        Room room = roomsModel.getAt(row);
        boolean ok = roomDao.updateRoomStatus(room.getRoomId(), status);
        toast(ok ? "Room " + room.getRoomNumber() + " → " + status : "Failed to update room");
        refreshRooms();
    }

    // ===== Reservations Tab =====
    private JPanel buildReservationsPanel() {
        var p = new JPanel(new BorderLayout(8,8));

        var toolbar = new JToolBar();
        toolbar.setFloatable(false);

        var statusCombo = new JComboBox<>(new String[]{"All", "Booked", "Checked-In", "Checked-Out"});
        toolbar.add(new JLabel(" Status: "));
        toolbar.add(statusCombo);

        var btnRefresh = new JButton("Refresh");
        toolbar.add(btnRefresh);

        toolbar.addSeparator();

        var btnCreate = new JButton("Create");
        var btnCheckIn = new JButton("Check-In");
        var btnAddService = new JButton("Add Service");
        var btnCheckout = new JButton("Check-Out");
        var btnCustomerReservation = new JButton("Customer Reservation");

        toolbar.add(btnCreate);
        toolbar.add(btnCheckIn);
        toolbar.add(btnAddService);
        toolbar.add(btnCheckout);
        toolbar.add(btnCustomerReservation);

        p.add(toolbar, BorderLayout.NORTH);

        // Table
        var resModel = new ReservationsTableModel();
        var resTable = new JTable(resModel);
        p.add(new JScrollPane(resTable), BorderLayout.CENTER);

        console.setEditable(false);
        p.add(new JScrollPane(console), BorderLayout.SOUTH);

        // Data loader
        Runnable doRefresh = () -> {
            String status = (String) statusCombo.getSelectedItem();
            var data = reservationDao.getReservationsByStatus(status);
            resModel.setData(data);
        };

        // Wire actions
        btnRefresh.addActionListener(e -> doRefresh.run());
        statusCombo.addActionListener(e -> doRefresh.run());

        btnCreate.addActionListener(e -> onCreateReservation());

        btnCheckIn.addActionListener(e -> {
            int row = resTable.getSelectedRow();
            if (row < 0) { toast("Select a reservation first."); return; }
            var r = resModel.getAt(row);
            if (!"Booked".equalsIgnoreCase(r.getStatus())) {
                toast("Only 'Booked' can be checked in. Current: " + r.getStatus()); return;
            }
            boolean ok = reservationDao.updateStatus(r.getReservationId(), "Checked-In");
            if (ok) roomDao.updateRoomStatus(r.getRoomId(), "Occupied");
            toast(ok ? "Checked-In OK." : "Check-In failed.");
            doRefresh.run();
        });

        btnAddService.addActionListener(e -> {
            int row = resTable.getSelectedRow();
            if (row < 0) { toast("Select a reservation first."); return; }
            var r = resModel.getAt(row);
            onAddServiceTo(r.getReservationId());
            doRefresh.run();
        });

        btnCheckout.addActionListener(e -> {
            int row = resTable.getSelectedRow();
            if (row < 0) { toast("Select a reservation first."); return; }
            var r = resModel.getAt(row);
            if (!"Checked-In".equalsIgnoreCase(r.getStatus())) {
                toast("Only 'Checked-In' can be checked out. Current: " + r.getStatus()); return;
            }
            onCheckoutReservation(r.getReservationId());
            doRefresh.run();
        });

        btnCustomerReservation.addActionListener(e -> {
            CustomerReservationFrame f = new CustomerReservationFrame();
            f.setVisible(true);
        });

        // initial load
        doRefresh.run();
        return p;
    }

    // ===== Security Events Tab (ADMIN) =====
    private JPanel buildSecurityEventsPanel() {
        var p = new JPanel(new BorderLayout(8,8));

        var toolbar = new JToolBar();
        toolbar.setFloatable(false);

        var btnRefresh = new JButton("Refresh");
        toolbar.add(btnRefresh);

        p.add(toolbar, BorderLayout.NORTH);

        var secModel = new SecurityEventsTableModel();
        var secTable = new JTable(secModel);
        p.add(new JScrollPane(secTable), BorderLayout.CENTER);

        Runnable doRefresh = () -> secModel.setData(securityEventDao.getAllEvents());
        btnRefresh.addActionListener(e -> doRefresh.run());

        doRefresh.run();
        return p;
    }

    // ===== Receipt Printing =====
    private void printReceipt(Reservation res,
                              BillingUtil.Breakdown bill,
                              double chargedAmount,
                              int paymentId,
                              String method) {

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Reservation Receipt #" + res.getReservationId());

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));

            int x = 20;
            int y = 20;

            g2.drawString("=== The Cortez Hotel ===", x, y); y += 15;
            g2.drawString("Reservation Receipt", x, y); y += 15;
            g2.drawLine(x, y, x + 260, y); y += 15;

            g2.drawString("Reservation ID: " + res.getReservationId(), x, y); y += 15;
            g2.drawString("Customer ID   : " + res.getCustomerId(), x, y); y += 15;
            g2.drawString("Room ID       : " + res.getRoomId(), x, y); y += 15;
            g2.drawString("Check-In      : " + res.getCheckInDate(), x, y); y += 15;
            g2.drawString("Check-Out     : " + res.getCheckOutDate(), x, y); y += 15;
            g2.drawString("Payment ID    : " + paymentId, x, y); y += 15;
            g2.drawString("Method        : " + method, x, y); y += 20;

            g2.drawString(String.format("Nights        : %d", bill.nights), x, y); y += 15;
            g2.drawString(String.format("Room rate     : $%.2f", bill.roomRate), x, y); y += 15;
            g2.drawString(String.format("Room subtotal : $%.2f", bill.roomSubtotal), x, y); y += 15;
            g2.drawString(String.format("Services      : $%.2f", bill.servicesTotal), x, y); y += 15;

            g2.drawLine(x, y, x + 260, y); y += 15;
            g2.drawString(String.format("Total charged : $%.2f", chargedAmount), x, y); y += 20;

            g2.drawString("Thank you for choosing The Cortez Hotel!", x, y);

            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                toast("Print failed: " + ex.getMessage());
            }
        }
    }

    // ==== Actions ====
    private void onCreateReservation() {
        try {
            String first = input("Customer First Name:");
            if (first == null) return;
            String last  = input("Customer Last Name:");
            if (last == null) return;
            String phone = input("Customer Phone:");
            if (phone == null) return;
            String email = input("Customer Email:");
            if (email == null) return;

            int customerId = new CustomerDao().createCustomer(first, last, phone, email);
            if (customerId == -1) { toast("Failed to create customer."); return; }

            var avail = roomDao.getAvailableRooms();
            if (avail.isEmpty()) { toast("No available rooms."); return; }
            StringBuilder sb = new StringBuilder("Available Rooms:\n");
            for (Room r : avail)
                sb.append(String.format("ID=%d | #%s | %s | $%.2f\n",
                        r.getRoomId(), r.getRoomNumber(), r.getRoomType(), r.getPricePerNight()));
            textBox("Pick a Room ID", sb.toString());

            int roomId = parseInt(input("Enter Room ID from list:"));
            String in  = input("Check-in Date (YYYY-MM-DD):");
            String out = input("Check-out Date (YYYY-MM-DD):");

            reservationDao.createReservationByStaff(customerId, roomId, in, out, currentUser.getUserId());
            toast("Reservation created.");
        } catch (Exception ex) {
            toast("Error: " + ex.getMessage());
        }
    }

    private void onAddServiceTo(int reservationId) {
        var services = serviceDao.getAllServices();
        if (services.isEmpty()) { toast("No services configured."); return; }

        String[] choices = services.stream()
                .map(s -> s.getServiceId() + " - " + s.getName() + " ($" + s.getPrice() + ")")
                .toArray(String[]::new);

        String picked = (String) JOptionPane.showInputDialog(this, "Select a service", "Services",
                JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (picked == null) return;

        int serviceId = Integer.parseInt(picked.split(" - ")[0]);

        int qty = parseInt(input("Quantity (default 1):", "1"));
        if (qty <= 0) qty = 1;

        Service svc = serviceDao.findById(serviceId);
        if (svc == null) { toast("Service not found."); return; }

        boolean ok = rsDao.addServiceToReservation(reservationId, serviceId, qty, svc.getPrice());
        toast(ok ? "Service added." : "Failed adding service.");
    }

    private void onCheckoutReservation(int reservationId) {
        Reservation res = reservationDao.findById(reservationId);
        if (res == null) { toast("Reservation not found."); return; }
        if (!"Checked-In".equalsIgnoreCase(res.getStatus())) {
            toast("Only 'Checked-In' can be checked out."); return;
        }

        BillingUtil.Breakdown bill = BillingUtil.computeTotal(reservationId, reservationDao, roomDao, rsDao);
        if (bill == null) { toast("Cannot compute total."); return; }

        String summary = String.format("""
                Nights: %d × Rate: $%.2f = Room: $%.2f
                Services: $%.2f
                ---------------------------
                Suggested Total: $%.2f
                """, bill.nights, bill.roomRate, bill.roomSubtotal, bill.servicesTotal, bill.grandTotal);

        String amtStr = input("Charge amount (ENTER for suggested):\n\n" + summary,
                String.format("%.2f", bill.grandTotal));
        double amount = parseDouble(amtStr, bill.grandTotal);

        String method = input("Payment method (Cash/Card):", "Card");
        int paymentId = paymentDao.createPayment(reservationId, amount, method, "Paid");
        if (paymentId == -1) { toast("Payment failed."); return; }

        if (reservationDao.updateStatus(reservationId, "Checked-Out")) {
            roomDao.updateRoomStatus(res.getRoomId(), "Available");
            toast("Checkout complete. Payment ID: " + paymentId);

            printReceipt(res, bill, amount, paymentId, method);
        } else {
            toast("Failed to update reservation status.");
        }
    }

    // ===== Helpers =====
    private void toast(String msg) {
        console.append(msg + "\n");
        console.setCaretPosition(console.getDocument().getLength());
        JOptionPane.showMessageDialog(this, msg);
    }

    private void textBox(String title, String body) {
        JTextArea area = new JTextArea(body, 15, 50);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }

    private String input(String prompt) { return JOptionPane.showInputDialog(this, prompt); }

    private String input(String prompt, String def) {
        return (String) JOptionPane.showInputDialog(this, prompt, "Input",
                JOptionPane.PLAIN_MESSAGE, null, null, def);
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return -1; }
    }

    private double parseDouble(String s, double fallback) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return fallback; }
    }

    // ===== Table Model for Rooms =====
    static class RoomsTableModel extends AbstractTableModel {
        private List<Room> data = java.util.Collections.emptyList();
        private final String[] cols = {"ID", "Number", "Type", "Price/Night", "Status"};

        public void setData(List<Room> rooms) { this.data = rooms; fireTableDataChanged(); }
        public Room getAt(int row) { return data.get(row); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int r, int c) {
            Room x = data.get(r);
            return switch (c) {
                case 0 -> x.getRoomId();
                case 1 -> x.getRoomNumber();
                case 2 -> x.getRoomType();
                case 3 -> x.getPricePerNight();
                case 4 -> x.getStatus();
                default -> "";
            };
        }

        @Override public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0 -> Integer.class;
                case 3 -> Double.class;
                default -> String.class;
            };
        }
    }

    // ===== Table Model for Reservations =====
    static class ReservationsTableModel extends AbstractTableModel {
        private List<Reservation> data = java.util.Collections.emptyList();
        private final String[] cols = {"ID", "Customer", "Room", "Check-In", "Check-Out", "Status", "CreatedBy"};

        public void setData(List<Reservation> rows) { this.data = rows; fireTableDataChanged(); }
        public Reservation getAt(int row) { return data.get(row); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int r, int c) {
            Reservation x = data.get(r);
            return switch (c) {
                case 0 -> x.getReservationId();
                case 1 -> x.getCustomerId();
                case 2 -> x.getRoomId();
                case 3 -> x.getCheckInDate();
                case 4 -> x.getCheckOutDate();
                case 5 -> x.getStatus();
                case 6 -> x.getCreatedBy();
                default -> "";
            };
        }

        @Override public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0,1,2,6 -> Integer.class;
                default -> String.class;
            };
        }
    }

    // ===== Table Model for Security Events =====
    static class SecurityEventsTableModel extends AbstractTableModel {
        private List<SecurityEvent> data = java.util.Collections.emptyList();
        private final String[] cols = {"Event ID", "User ID", "Username", "Type", "Time", "Details"};

        public void setData(List<SecurityEvent> rows) {
            this.data = rows;
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Object getValueAt(int r, int c) {
            SecurityEvent e = data.get(r);
            return switch (c) {
                case 0 -> e.getEventId();
                case 1 -> e.getUserId();
                case 2 -> e.getUsername();
                case 3 -> e.getEventType();
                case 4 -> e.getEventTime();
                case 5 -> e.getDetails();
                default -> "";
            };
        }

        @Override public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0,1 -> Integer.class;
                default -> String.class;
            };
        }
    }
}
