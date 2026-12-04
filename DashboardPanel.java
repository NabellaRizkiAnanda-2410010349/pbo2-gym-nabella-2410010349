package gymfitness;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPanel extends JPanel implements Refreshable {

    private final JLabel lblMember = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblPaket = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblTrainer = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblPendapatan = new JLabel("-", SwingConstants.CENTER);

    public DashboardPanel(String username) {
        setLayout(new BorderLayout(10, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel sambutan = new JLabel("Selamat datang, " + username + "!");
        sambutan.setFont(sambutan.getFont().deriveFont(Font.BOLD, 22f));

        JPanel kartu = new JPanel(new GridLayout(2, 2, 20, 20));
        kartu.add(buatKartu("Total Member", lblMember, new Color(40, 167, 69)));
        kartu.add(buatKartu("Total Paket", lblPaket, new Color(0, 123, 255)));
        kartu.add(buatKartu("Total Trainer", lblTrainer, new Color(255, 140, 0)));
        kartu.add(buatKartu("Total Pembayaran Masuk", lblPendapatan, new Color(111, 66, 193)));

        add(sambutan, BorderLayout.NORTH);
        add(kartu, BorderLayout.CENTER);
        refresh();
    }

    private JPanel buatKartu(String judul, JLabel nilai, Color warna) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(warna);
        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 16f));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        nilai.setForeground(Color.WHITE);
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 30f));
        p.add(lblJudul, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private static String teks(Object o) {
        return o == null ? "-" : o.toString();
    }

    @Override
    public void refresh() {
        lblMember.setText(teks(Util.nilai("SELECT COUNT(*) FROM member")));
        lblPaket.setText(teks(Util.nilai("SELECT COUNT(*) FROM paket")));
        lblTrainer.setText(teks(Util.nilai("SELECT COUNT(*) FROM trainer")));
        Object total = Util.nilai("SELECT IFNULL(SUM(jumlah),0) FROM pembayaran");
        lblPendapatan.setText(total == null ? "-" : Util.rupiah(total));
    }
}
