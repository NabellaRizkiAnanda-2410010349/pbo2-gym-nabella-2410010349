package gymfitness;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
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

public class TrainerPanel extends JPanel implements Refreshable {

    private final JLabel lblId = new JLabel("(otomatis)");
    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtSpesialisasi = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JTable tbl = new JTable();
    private int idTerpilih = -1;

    public TrainerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Trainer"));
        Util.tambahBaris(form, 0, "ID Trainer", lblId);
        Util.tambahBaris(form, 1, "Nama", txtNama);
        Util.tambahBaris(form, 2, "Spesialisasi", txtSpesialisasi);
        Util.tambahBaris(form, 3, "No HP", txtHp);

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
            "SELECT id_trainer, nama, spesialisasi, no_hp FROM trainer ORDER BY id_trainer",
            new String[]{"ID", "Nama", "Spesialisasi", "No HP"});
    }

    private Object[] ambilData() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            Util.pesan(this, "Nama trainer wajib diisi.");
            return null;
        }
        String hp = txtHp.getText().trim();
        if (!hp.isEmpty() && !hp.matches("[0-9+]{6,20}")) {
            Util.pesan(this, "No HP hanya boleh berisi angka (6-20 digit).");
            return null;
        }
        String spes = txtSpesialisasi.getText().trim();
        return new Object[]{nama, spes.isEmpty() ? null : spes, hp.isEmpty() ? null : hp};
    }

    private void tambah() {
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "INSERT INTO trainer (nama, spesialisasi, no_hp) VALUES (?,?,?)", data)) {
            refresh();
            reset();
            Util.pesan(this, "Trainer berhasil ditambahkan.");
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu trainer di tabel yang mau diubah.");
            return;
        }
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "UPDATE trainer SET nama=?, spesialisasi=?, no_hp=? WHERE id_trainer=?",
            Util.tambahDiAkhir(data, idTerpilih))) {
            refresh();
            reset();
            Util.pesan(this, "Trainer berhasil diubah.");
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu trainer di tabel yang mau dihapus.");
            return;
        }
        if (!Util.konfirmasi(this, "Yakin hapus trainer ini?")) {
            return;
        }
        if (Util.jalankan(this, "DELETE FROM trainer WHERE id_trainer=?", idTerpilih)) {
            refresh();
            reset();
            Util.pesan(this, "Trainer berhasil dihapus.");
        }
    }

    private void reset() {
        idTerpilih = -1;
        lblId.setText("(otomatis)");
        txtNama.setText("");
        txtSpesialisasi.setText("");
        txtHp.setText("");
        tbl.clearSelection();
    }

    private void isiForm() {
        int baris = tbl.getSelectedRow();
        if (baris < 0) {
            return;
        }
        idTerpilih = ((Number) tbl.getValueAt(baris, 0)).intValue();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM trainer WHERE id_trainer=?")) {
            ps.setInt(1, idTerpilih);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblId.setText(String.valueOf(idTerpilih));
                    txtNama.setText(rs.getString("nama"));
                    txtSpesialisasi.setText(Util.teks(rs.getString("spesialisasi")));
                    txtHp.setText(Util.teks(rs.getString("no_hp")));
                }
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        }
    }
}
