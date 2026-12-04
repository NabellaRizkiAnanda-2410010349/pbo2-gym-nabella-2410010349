package gymfitness;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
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

public class MemberPanel extends JPanel implements Refreshable {

    private final JLabel lblId = new JLabel("(otomatis)");
    private final JTextField txtNama = new JTextField(18);
    private final JComboBox<String> cmbJk = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
    private final JTextField txtHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());
    private final JComboBox<ComboItem> cmbPaket = new JComboBox<>();
    private final JTextField txtCari = new JTextField(15);
    private final JTable tbl = new JTable();
    private int idTerpilih = -1;

    public MemberPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Member"));
        Util.tambahBaris(form, 0, "ID Member", lblId);
        Util.tambahBaris(form, 1, "Nama", txtNama);
        Util.tambahBaris(form, 2, "Jenis Kelamin", cmbJk);
        Util.tambahBaris(form, 3, "No HP", txtHp);
        Util.tambahBaris(form, 4, "Alamat", txtAlamat);
        Util.tambahBaris(form, 5, "Tanggal Daftar", txtTanggal);
        Util.tambahBaris(form, 6, "Paket", cmbPaket);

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

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari nama:"));
        cari.add(txtCari);
        cari.add(btnCari);

        Util.gayaTabel(tbl);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tbl.getSelectedRow() >= 0) {
                isiForm();
            }
        });
        JPanel kanan = new JPanel(new BorderLayout(0, 8));
        kanan.add(cari, BorderLayout.NORTH);
        kanan.add(new JScrollPane(tbl), BorderLayout.CENTER);

        add(kiri, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        muatPaket();
        muatTabel();
    }

    private void muatPaket() {
        int sebelumnya = ComboItem.idDipilih(cmbPaket);
        cmbPaket.removeAllItems();
        cmbPaket.addItem(new ComboItem(0, "- Tanpa paket -"));
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_paket, nama_paket FROM paket ORDER BY id_paket")) {
            while (rs.next()) {
                cmbPaket.addItem(new ComboItem(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        }
        ComboItem.pilih(cmbPaket, sebelumnya);
    }

    private void muatTabel() {
        Util.isiTabel(tbl,
            "SELECT m.id_member, m.nama, IF(m.jenis_kelamin='L','Laki-laki','Perempuan'), "
            + "m.no_hp, m.alamat, m.tanggal_daftar, IFNULL(p.nama_paket,'-') "
            + "FROM member m LEFT JOIN paket p ON m.id_paket = p.id_paket "
            + "WHERE m.nama LIKE ? ORDER BY m.id_member",
            new String[]{"ID", "Nama", "Jenis Kelamin", "No HP", "Alamat", "Tanggal Daftar", "Paket"},
            "%" + txtCari.getText().trim() + "%");
    }

    private Object[] ambilData() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            Util.pesan(this, "Nama wajib diisi.");
            txtNama.requestFocus();
            return null;
        }
        String hp = txtHp.getText().trim();
        if (!hp.isEmpty() && !hp.matches("[0-9+]{6,20}")) {
            Util.pesan(this, "No HP hanya boleh berisi angka (6-20 digit).");
            return null;
        }
        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException e) {
            Util.pesan(this, "Format tanggal harus yyyy-MM-dd, contoh 2026-12-04.");
            return null;
        }
        String alamat = txtAlamat.getText().trim();
        String jk = cmbJk.getSelectedIndex() == 0 ? "L" : "P";
        int idPaket = ComboItem.idDipilih(cmbPaket);
        return new Object[]{
            nama, jk,
            hp.isEmpty() ? null : hp,
            alamat.isEmpty() ? null : alamat,
            tanggal,
            idPaket == 0 ? null : (Object) idPaket
        };
    }

    private void tambah() {
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "INSERT INTO member (nama, jenis_kelamin, no_hp, alamat, tanggal_daftar, id_paket) VALUES (?,?,?,?,?,?)",
            data)) {
            muatTabel();
            reset();
            Util.pesan(this, "Member berhasil ditambahkan.");
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu member di tabel yang mau diubah.");
            return;
        }
        Object[] data = ambilData();
        if (data == null) {
            return;
        }
        if (Util.jalankan(this,
            "UPDATE member SET nama=?, jenis_kelamin=?, no_hp=?, alamat=?, tanggal_daftar=?, id_paket=? WHERE id_member=?",
            Util.tambahDiAkhir(data, idTerpilih))) {
            muatTabel();
            reset();
            Util.pesan(this, "Data member berhasil diubah.");
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            Util.pesan(this, "Pilih dulu member di tabel yang mau dihapus.");
            return;
        }
        if (!Util.konfirmasi(this, "Yakin hapus member ini?")) {
            return;
        }
        if (Util.jalankan(this, "DELETE FROM member WHERE id_member=?", idTerpilih)) {
            muatTabel();
            reset();
            Util.pesan(this, "Member berhasil dihapus.");
        }
    }

    private void reset() {
        idTerpilih = -1;
        lblId.setText("(otomatis)");
        txtNama.setText("");
        cmbJk.setSelectedIndex(0);
        txtHp.setText("");
        txtAlamat.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        cmbPaket.setSelectedIndex(0);
        tbl.clearSelection();
    }

    private void isiForm() {
        int baris = tbl.getSelectedRow();
        if (baris < 0) {
            return;
        }
        idTerpilih = ((Number) tbl.getValueAt(baris, 0)).intValue();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM member WHERE id_member=?")) {
            ps.setInt(1, idTerpilih);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblId.setText(String.valueOf(idTerpilih));
                    txtNama.setText(rs.getString("nama"));
                    cmbJk.setSelectedIndex("L".equals(rs.getString("jenis_kelamin")) ? 0 : 1);
                    txtHp.setText(Util.teks(rs.getString("no_hp")));
                    txtAlamat.setText(Util.teks(rs.getString("alamat")));
                    txtTanggal.setText(rs.getDate("tanggal_daftar").toString());
                    ComboItem.pilih(cmbPaket, rs.getInt("id_paket"));
                }
            }
        } catch (SQLException e) {
            Util.tampilkanError(this, e);
        }
    }
}
