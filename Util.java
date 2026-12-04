package gymfitness;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Fungsi bantu yang dipakai bersama oleh semua form. */
public class Util {

    private static void isiParam(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            if (params[i] == null) {
                ps.setNull(i + 1, Types.VARCHAR);
            } else {
                ps.setObject(i + 1, params[i]);
            }
        }
    }

    /** Menjalankan SELECT lalu menampilkan hasilnya ke JTable. */
    public static void isiTabel(JTable table, String sql, String[] kolom, Object... params) {
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParam(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] baris = new Object[n];
                    for (int i = 0; i < n; i++) {
                        baris[i] = rs.getObject(i + 1);
                    }
                    model.addRow(baris);
                }
            }
        } catch (SQLException e) {
            tampilkanError(table, e);
        }
        table.setModel(model);
    }

    /** Menjalankan INSERT / UPDATE / DELETE. Mengembalikan true kalau berhasil. */
    public static boolean jalankan(Component parent, String sql, Object... params) {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParam(ps, params);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            tampilkanError(parent, e);
            return false;
        }
    }

    /** Mengambil satu nilai (kolom pertama baris pertama), atau null. */
    public static Object nilai(String sql, Object... params) {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParam(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getObject(1);
                }
            }
        } catch (SQLException e) {
            // dikembalikan null, pemanggil menampilkan "-"
        }
        return null;
    }

    public static void tampilkanError(Component parent, SQLException e) {
        String pesan;
        if (e.getErrorCode() == 1451) {
            pesan = "Data tidak bisa dihapus karena masih dipakai data lain\n(misalnya member ini sudah punya pembayaran).";
        } else if (e.getErrorCode() == 1062) {
            pesan = "Data sudah ada (duplikat).";
        } else {
            pesan = "Terjadi kesalahan database:\n" + e.getMessage();
        }
        JOptionPane.showMessageDialog(parent, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void pesan(Component parent, String teks) {
        JOptionPane.showMessageDialog(parent, teks, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String teks) {
        return JOptionPane.showConfirmDialog(parent, teks, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Menambahkan satu nilai di akhir array (untuk parameter WHERE id = ?). */
    public static Object[] tambahDiAkhir(Object[] data, Object extra) {
        Object[] hasil = Arrays.copyOf(data, data.length + 1);
        hasil[data.length] = extra;
        return hasil;
    }

    public static String rupiah(Object angka) {
        double d = angka == null ? 0 : ((Number) angka).doubleValue();
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(d);
    }

    public static String teks(String s) {
        return s == null ? "" : s;
    }

    public static void tambahBaris(JPanel panel, int baris, String label, JComponent komponen) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = baris;
        panel.add(new JLabel(label), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        panel.add(komponen, g);
    }

    public static JPanel panelTombol(JButton... tombol) {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        for (JButton b : tombol) {
            p.add(b);
        }
        return p;
    }

    public static void gayaTabel(JTable t) {
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.setFillsViewportHeight(true);
    }
}
