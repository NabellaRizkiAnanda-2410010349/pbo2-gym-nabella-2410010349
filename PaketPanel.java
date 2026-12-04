package gymfitness;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PaketPanel extends JPanel implements Refreshable {

    private final JLabel lblId = new JLabel("(otomatis)");
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtDurasi = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTable tbl = new JTable();
    private int idTerpilih = -1;

    public PaketPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Paket"));
        Util.tambahBaris(form, 0, "ID Paket", lblId);
        Util.tambahBaris(form, 1, "Nama Paket", txtNama);
        Util.tambahBaris(form, 2, "Durasi (bulan)", txtDurasi);
        Util.tambahBaris(form, 3, "Harga (Rp)", txtHarga);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());

        JPanel bungkusTombol = new JPanel(new BorderLayout());
        bungkusTombol.add(Util.panelTombol(btnTambah, btnUbah, btnHapus, btnReset), BorderLayout.NORTH);
        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.add(form, BorderLayout.NORTH);
        kiri.add(bungkusTombol, BorderLayout.CENTER);

        Util.gayaTabel(tbl);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tbl.getSelectedRow() >= 0) {
                isiForm();
            }
        });

        add(kiri, BorderLayout.WEST);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Util.isiTabel(tbl,
            "SELECT id_paket, nama_paket, durasi_bulan, harga FROM paket ORDER BY id_paket",
            new String[]{"ID", "Nama Paket", "Durasi (bulan)", "Harga"});
    }

    private Object[] ambilData() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            Util.pesan(this, "Nama paket wajib diisi.");
            return null;
        }
        int durasi;
        BigDecimal harga;
        try {
            durasi = Integer.parseInt(txtDurasi.getText().trim());
            if (durasi <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Util.pesan(this, "Durasi harus berupa angka bulat lebih dari 0.");
            return null;
        }
        try {
            harga = new BigDecimal(txtHarga.getText().trim());
            if (harga.signum() < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Util.pesan(this, "Harga harus berupa angka (tanpa titik/koma ribuan), contoh 100000.");
            return null;
        }
        return new Object[]{nama, durasi, harga};
    }

    private void tambah() {
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "INSERT INTO paket (nama_paket, durasi_bulan, harga) VALUES (?,?,?)", data)) {
            refresh();
            reset();
            Util.pesan(this, "Paket berhasil ditambahkan.");
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu paket di tabel yang mau diubah.");
            return;
        }
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "UPDATE paket SET nama_paket=?, durasi_bulan=?, harga=? WHERE id_paket=?",
            Util.tambahDiAkhir(data, idTerpilih))) {
            refresh();
            reset();
            Util.pesan(this, "Paket berhasil diubah.");
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu paket di tabel yang mau dihapus.");
            return;
        }
        if (!Util.konfirmasi(this, "Yakin hapus paket ini?\nMember yang memakai paket ini akan menjadi 'tanpa paket'.")) {
            return;
        }
        if (Util.jalankan(this, "DELETE FROM paket WHERE id_paket=?", idTerpilih)) {
            refresh();
            reset();
            Util.pesan(this, "Paket berhasil dihapus.");
        }
    }

    private void reset() {
        idTerpilih = -1;
        lblId.setText("(otomatis)");
        txtNama.setText("");
        txtDurasi.setText("");
        txtHarga.setText("");
        tbl.clearSelection();
    }

    private void isiForm() {
        int baris = tbl.getSelectedRow();
        if (baris < 0) {
            return;
        }
        idTerpilih = ((Number) tbl.getValueAt(baris, 0)).intValue();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM paket WHERE id_paket=?")) {
            ps.setInt(1, idTerpilih);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblId.setText(String.valueOf(idTerpilih));
                    txtNama.setText(rs.getString("nama_paket"));
                    txtDurasi.setText(String.valueOf(rs.getInt("durasi_bulan")));
                    txtHarga.setText(rs.getBigDecimal("harga").toPlainString());
                }
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        }
    }
}
