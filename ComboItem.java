package gymfitness;

import javax.swing.JComboBox;

/** Item ComboBox yang menyimpan id dan teks tampilan. */
public class ComboItem {

    private final int id;
    private final String teks;

    public ComboItem(int id, String teks) {
        this.id = id;
        this.teks = teks;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return teks;
    }

    public static int idDipilih(JComboBox<ComboItem> cmb) {
        ComboItem item = (ComboItem) cmb.getSelectedItem();
        return item == null ? 0 : item.getId();
    }

    public static void pilih(JComboBox<ComboItem> cmb, int id) {
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).getId() == id) {
                cmb.setSelectedIndex(i);
                return;
            }
        }
        if (cmb.getItemCount() > 0) {
            cmb.setSelectedIndex(0);
        }
    }
}
