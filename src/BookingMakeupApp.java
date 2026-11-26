import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingMakeupApp extends JFrame {
    private static final Color BG_SOFT = new Color(255, 248, 250);
    private static final Color PANEL_PINK = new Color(255, 235, 241);
    private static final Color ACCENT_ROSE = new Color(216, 106, 140);
    private static final Color BORDER_ROSE = new Color(235, 185, 200);
    private static final Color TEXT_DARK = new Color(68, 42, 52);

    private final JTextField txtNamaKlien = new JTextField(16);
    private final JComboBox<String> cmbPaket = new JComboBox<>(new String[]{
        "Wisuda / Graduation",
        "Engagement / Lamaran",
        "Bridesmaid / Party",
        "Payas Agung / Wedding"
    });
    private final JTextField txtTanggal = new JTextField(12);
    private final JTextField txtHarga = new JTextField(10);

    private final JButton btnSave = new JButton("Save Booking");
    private final JLabel lblStatus = new JLabel("Idle");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[]{"ID", "Nama Klien", "Paket Makeup", "Tanggal Acara", "Harga (Rp)"}, 0
    );
    private final JTable table = new JTable(tableModel);

    private final BookingDAO bookingDAO = new BookingDAO();
    private final ExecutorService dbPool = Executors.newSingleThreadExecutor();

    public BookingMakeupApp() {
        super("ekadhanda makeup — Booking Notes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 430);
        setLocationRelativeTo(null);

        Font labelFont = new Font("SansSerif", Font.PLAIN, 13);
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BG_SOFT);
        mainPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel lblTitle = new JLabel("ekadhanda makeup • Catatan Booking Klien");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(ACCENT_ROSE);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        formPanel.setBackground(PANEL_PINK);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_ROSE, 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lNama = new JLabel("Nama Klien:");
        JLabel lPaket = new JLabel("Paket Makeup:");
        JLabel lTanggal = new JLabel("Tanggal Acara:");
        JLabel lHarga = new JLabel("Harga (Rp):");

        for (JLabel lbl : new JLabel[]{lNama, lPaket, lTanggal, lHarga}) {
            lbl.setFont(labelFont);
            lbl.setForeground(TEXT_DARK);
        }

        styleInput(txtNamaKlien, labelFont);
        cmbPaket.setFont(labelFont);
        cmbPaket.setBackground(Color.WHITE);
        cmbPaket.setForeground(TEXT_DARK);
        styleInput(txtTanggal, labelFont);
        styleInput(txtHarga, labelFont);

        formPanel.add(lNama);
        formPanel.add(txtNamaKlien);
        formPanel.add(lPaket);
        formPanel.add(cmbPaket);
        formPanel.add(lTanggal);
        formPanel.add(txtTanggal);
        formPanel.add(lHarga);
        formPanel.add(txtHarga);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actionPanel.setBackground(BG_SOFT);

        btnSave.setFont(boldFont);
        btnSave.setBackground(ACCENT_ROSE);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorder(new EmptyBorder(6, 14, 6, 14));

        JLabel lblPrefix = new JLabel("Status:");
        lblPrefix.setFont(labelFont);
        lblPrefix.setForeground(TEXT_DARK);

        lblStatus.setFont(boldFont);
        lblStatus.setForeground(ACCENT_ROSE);

        actionPanel.add(btnSave);
        actionPanel.add(lblPrefix);
        actionPanel.add(lblStatus);

        JPanel topContainer = new JPanel(new BorderLayout(8, 8));
        topContainer.setBackground(BG_SOFT);
        topContainer.add(lblTitle, BorderLayout.NORTH);
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(actionPanel, BorderLayout.SOUTH);

        table.setFont(labelFont);
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(24);
        table.setSelectionBackground(PANEL_PINK);
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_ROSE);

        JTableHeader header = table.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(PANEL_PINK);
        header.setForeground(TEXT_DARK);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(BORDER_ROSE, 1, true));

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        setContentPane(mainPanel);

        btnSave.addActionListener(e -> handleSave());

        loadBookingsAsync();
    }

    private void styleInput(JTextField field, Font font) {
        field.setFont(font);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_ROSE, 1, true),
            new EmptyBorder(4, 6, 4, 6)
        ));
    }

    private void handleSave() {
        String nama = txtNamaKlien.getText().trim();
        String paket = cmbPaket.getSelectedItem().toString();
        String tanggal = txtTanggal.getText().trim();
        String hargaStr = txtHarga.getText().trim();

        if (nama.isEmpty() || tanggal.isEmpty() || hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi Nama Klien, Tanggal, dan Harga!");
            return;
        }

        int harga;
        try {
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!");
            return;
        }

        // 1. Disable button dan tampilkan "Saving…"
        btnSave.setEnabled(false);
        lblStatus.setText("Saving…");

        // 2. Proses DB di background thread
        dbPool.submit(() -> {
            try {
                Thread.sleep(700);
                bookingDAO.insertBooking(nama, paket, tanggal, harga);
                List<Booking> bookings = bookingDAO.getAllBookings();

                // 3. Update UI kembali di EDT lewat invokeLater
                SwingUtilities.invokeLater(() -> {
                    refreshTable(bookings);
                    txtNamaKlien.setText("");
                    cmbPaket.setSelectedIndex(0);
                    txtTanggal.setText("");
                    txtHarga.setText("");
                    btnSave.setEnabled(true);
                    lblStatus.setText("Saved!");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnSave.setEnabled(true);
                    lblStatus.setText("Error");
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
                });
            }
        });
    }

    private void loadBookingsAsync() {
        btnSave.setEnabled(false);
        lblStatus.setText("Loading…");

        dbPool.submit(() -> {
            try {
                List<Booking> bookings = bookingDAO.getAllBookings();
                SwingUtilities.invokeLater(() -> {
                    refreshTable(bookings);
                    btnSave.setEnabled(true);
                    lblStatus.setText("Idle");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnSave.setEnabled(true);
                    lblStatus.setText("DB Error");
                    JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
                });
            }
        });
    }

    private void refreshTable(List<Booking> bookings) {
        tableModel.setRowCount(0);
        for (Booking b : bookings) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getNamaKlien(), b.getPaketMakeup(), b.getTanggalAcara(), b.getHarga()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingMakeupApp().setVisible(true));
    }
}