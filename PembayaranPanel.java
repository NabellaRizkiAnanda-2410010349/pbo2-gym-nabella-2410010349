package gymfitness;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PembayaranPanel extends JPanel implements Refreshable {

    private final JLabel lblId = new JLabel("(otomatis)");
    private final JComboBox<ComboItem> cmbMember = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());
    private final JTextField txtJumlah = new JTextField();
    private final JComboBox<String> cmbMetode =
        new JComboBox<>(new String[]{"Cash", "Transfer", "QRIS", "E-Wallet"});
    private final JTextField txtKeterangan = new JTextField();
    private final JLabel lblTotal = new JLabel("Total pembayaran: -");
    private final JTable tbl = new JTable();
    private int idTerpilih = -1;
    private boolean sedangMuat = false;
    private boolean mengisiForm = false;

    public PembayaranPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Pembayaran"));
        Util.tambahBaris(form, 0, "ID Pembayaran", lblId);
        Util.tambahBaris(form, 1, "Member", cmbMember);
        Util.tambahBaris(form, 2, "Tanggal Bayar", txtTanggal);
        Util.tambahBaris(form, 3, "Jumlah (Rp)", txtJumlah);
        Util.tambahBaris(form, 4, "Metode", cmbMetode);
        Util.tambahBaris(form, 5, "Keterangan", txtKeterangan);

        cmbMember.addActionListener(e -> {
            if (!sedangMuat && !mengisiForm && idTerpilih < 0) {
                isiJumlahOtomatis();
            }
        });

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

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(lblTotal);

        add(kiri, BorderLayout.WEST);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        muatMember();
        muatTabel();
    }

    private void muatMember() {
        int sebelumnya = ComboItem.idDipilih(cmbMember);
        sedangMuat = true;
        cmbMember.removeAllItems();
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_member, nama FROM member ORDER BY nama")) {
            while (rs.next()) {
                cmbMember.addItem(new ComboItem(rs.getInt(1), rs.getInt(1) + " - " + rs.getString(2)));
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        }
        ComboItem.pilih(cmbMember, sebelumnya);
        sedangMuat = false;
    }

    private void muatTabel() {
        Util.isiTabel(tbl,
            "SELECT b.id_pembayaran, m.nama, b.tanggal_bayar, b.jumlah, b.metode, b.keterangan "
            + "FROM pembayaran b JOIN member m ON b.id_member = m.id_member "
            + "ORDER BY b.tanggal_bayar DESC, b.id_pembayaran DESC",
            new String[]{"ID", "Member", "Tanggal Bayar", "Jumlah", "Metode", "Keterangan"});
        Object total = Util.nilai("SELECT IFNULL(SUM(jumlah),0) FROM pembayaran");
        lblTotal.setText("Total pembayaran: " + (total == null ? "-" : Util.rupiah(total)));
    }

    private void isiJumlahOtomatis() {
        int id = ComboItem.idDipilih(cmbMember);
        if (id == 0) {
            return;
        }
        Object harga = Util.nilai(
            "SELECT p.harga FROM member m JOIN paket p ON m.id_paket = p.id_paket WHERE m.id_member = ?", id);
        txtJumlah.setText(harga == null ? "" : harga.toString());
    }

    private Object[] ambilData() {
        int idMember = ComboItem.idDipilih(cmbMember);
        if (idMember == 0) {
            Util.pesan(this, "Pilih member dulu. Kalau daftar kosong, tambahkan member di tab Member.");
            return null;
        }
        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException e) {
            Util.pesan(this, "Format tanggal harus yyyy-MM-dd, contoh 2026-12-04.");
            return null;
        }
        BigDecimal jumlah;
        try {
            jumlah = new BigDecimal(txtJumlah.getText().trim());
            if (jumlah.signum() <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Util.pesan(this, "Jumlah harus berupa angka lebih dari 0, contoh 100000.");
            return null;
        }
        String ket = txtKeterangan.getText().trim();
        return new Object[]{
            idMember, tanggal, jumlah, (String) cmbMetode.getSelectedItem(),
            ket.isEmpty() ? null : ket
        };
    }

    private void tambah() {
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "INSERT INTO pembayaran (id_member, tanggal_bayar, jumlah, metode, keterangan) VALUES (?,?,?,?,?)",
            data)) {
            muatTabel();
            reset();
            Util.pesan(this, "Pembayaran berhasil disimpan.");
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu pembayaran di tabel yang mau diubah.");
            return;
        }
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "UPDATE pembayaran SET id_member=?, tanggal_bayar=?, jumlah=?, metode=?, keterangan=? WHERE id_pembayaran=?",
            Util.tambahDiAkhir(data, idTerpilih))) {
            muatTabel();
            reset();
            Util.pesan(this, "Pembayaran berhasil diubah.");
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu pembayaran di tabel yang mau dihapus.");
            return;
        }
        if (!Util.konfirmasi(this, "Yakin hapus data pembayaran ini?")) {
            return;
        }
        if (Util.jalankan(this, "DELETE FROM pembayaran WHERE id_pembayaran=?", idTerpilih)) {
            muatTabel();
            reset();
            Util.pesan(this, "Pembayaran berhasil dihapus.");
        }
    }

    private void reset() {
        idTerpilih = -1;
        lblId.setText("(otomatis)");
        if (cmbMember.getItemCount() > 0) {
            cmbMember.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        cmbMetode.setSelectedIndex(0);
        txtKeterangan.setText("");
        tbl.clearSelection();
    }

    private void isiForm() {
        int baris = tbl.getSelectedRow();
        if (baris < 0) {
            return;
        }
        idTerpilih = ((Number) tbl.getValueAt(baris, 0)).intValue();
        mengisiForm = true;
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pembayaran WHERE id_pembayaran=?")) {
            ps.setInt(1, idTerpilih);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblId.setText(String.valueOf(idTerpilih));
                    ComboItem.pilih(cmbMember, rs.getInt("id_member"));
                    txtTanggal.setText(rs.getDate("tanggal_bayar").toString());
                    txtJumlah.setText(rs.getBigDecimal("jumlah").toPlainString());
                    cmbMetode.setSelectedItem(rs.getString("metode"));
                    txtKeterangan.setText(Util.teks(rs.getString("keterangan")));
                }
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        } finally {
            mengisiForm = false;
        }
    }
}
