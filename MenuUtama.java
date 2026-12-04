package gymfitness;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;

public class MenuUtama extends JFrame {

    public MenuUtama(String username) {
        super("Sistem Informasi Gym Fitness");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);

        JLabel header = new JLabel("  Sistem Informasi Gym Fitness   |   Login sebagai: " + username);
        header.setOpaque(true);
        header.setBackground(new Color(40, 167, 69));
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 15f));
        header.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Beranda", new DashboardPanel(username));
        tabs.addTab("Member", new MemberPanel());
        tabs.addTab("Paket", new PaketPanel());
        tabs.addTab("Trainer", new TrainerPanel());
        tabs.addTab("Pembayaran", new PembayaranPanel());
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        });

        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> {
            if (Util.konfirmasi(this, "Yakin ingin logout?")) {
                dispose();
                new Login().setVisible(true);
            }
        });
        JMenuItem miKeluar = new JMenuItem("Keluar");
        miKeluar.addActionListener(e -> {
            if (Util.konfirmasi(this, "Yakin ingin keluar dari aplikasi?")) {
                System.exit(0);
            }
        });
        JMenu menuAkun = new JMenu("Akun");
        menuAkun.add(miLogout);
        menuAkun.add(miKeluar);
        JMenuBar bar = new JMenuBar();
        bar.add(menuAkun);
        setJMenuBar(bar);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
