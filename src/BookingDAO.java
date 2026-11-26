import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // CREATE + Transaction
    public void insertBooking(String namaKlien, String paketMakeup, String tanggalAcara, int harga) throws SQLException {
        String sql = "INSERT INTO bookings (nama_klien, paket_makeup, tanggal_acara, harga) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConfig.getConnection();
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, namaKlien);
            ps.setString(2, paketMakeup);
            ps.setString(3, tanggalAcara);
            ps.setInt(4, harga);
            ps.executeUpdate();
            conn.commit();
            ps.close();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }

    // READ + ResultSet
    public List<Booking> getAllBookings() throws SQLException {
        String sql = "SELECT id, nama_klien, paket_makeup, tanggal_acara, harga FROM bookings";
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Booking(
                    rs.getInt("id"),
                    rs.getString("nama_klien"),
                    rs.getString("paket_makeup"),
                    rs.getString("tanggal_acara"),
                    rs.getInt("harga")
                ));
            }
        }
        return list;
    }
}