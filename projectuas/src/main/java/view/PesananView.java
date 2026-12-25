package view;

import controller.PesananController;
import model.Pesanan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PesananView extends JFrame {
    private static final String[] OPSI_TOPPING = {"Ceker", "Makaroni", "Bakso", "Sosis", "Kerupuk"};
    private static final String[] OPSI_STATUS = {"DITERIMA", "DIPROSES", "SIAP_DIAMBIL", "DALAM_PENGANTARAN", "SELESAI"};

    private final PesananController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField tfNama = new JTextField(14);
    private final JSpinner spLevel = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"PICKUP", "DELIVERY"});
    private final JCheckBox chkTukarVoucher = new JCheckBox("Tukar 10 Voucher (Wajib Rp15.000)");
    private final JLabel lblSummary = new JLabel("Total Pesanan: 0 | Omzet: Rp0");

    private final List<JCheckBox> toppingCheckboxes = new ArrayList<>();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public PesananView(String backendUrl) {
        this.controller = new PesananController(backendUrl);
        setTitle("Sistem Aplikasi Seblak - Frontend UAS (HttpClient)");
        setSize(1080, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));

        JPanel formBaris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        formBaris1.add(new JLabel("Nama:"));
        formBaris1.add(tfNama);
        formBaris1.add(new JLabel("Level (1-5):"));
        formBaris1.add(spLevel);
        formBaris1.add(new JLabel("Jumlah:"));
        formBaris1.add(spJumlah);
        formBaris1.add(new JLabel("Metode:"));
        formBaris1.add(cbMetode);

        JPanel formBaris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        formBaris2.add(new JLabel("Topping:"));
        for (String opsi : OPSI_TOPPING) {
            JCheckBox cb = new JCheckBox(opsi);
            toppingCheckboxes.add(cb);
            formBaris2.add(cb);
        }
        formBaris2.add(chkTukarVoucher);
        JButton btnCekVoucher = new JButton("Cek Voucher");
        formBaris2.add(btnCekVoucher);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnStatus = new JButton("Ubah Status");
        JButton btnHapus = new JButton("Hapus");
        JButton btnRefresh = new JButton("Refresh");
        actionPanel.add(btnTambah);
        actionPanel.add(btnEdit);
        actionPanel.add(btnStatus);
        actionPanel.add(btnHapus);
        actionPanel.add(btnRefresh);

        topPanel.add(formBaris1);
        topPanel.add(formBaris2);
        topPanel.add(actionPanel);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Level", "Topping", "Jml", "Metode", "Voucher", "Total Harga", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        bottomPanel.add(lblSummary, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnCekVoucher.addActionListener(e -> onCekVoucher());
        btnTambah.addActionListener(e -> onTambah());
        btnEdit.addActionListener(e -> onEdit());
        btnStatus.addActionListener(e -> onUbahStatus());
        btnHapus.addActionListener(e -> onHapus());
        btnRefresh.addActionListener(e -> muatData());

        muatData();
    }

    private String ambilToppingTerpilih(List<JCheckBox> boxes) {
        List<String> terpilih = new ArrayList<>();
        for (JCheckBox cb : boxes) {
            if (cb.isSelected()) {
                terpilih.add(cb.getText());
            }
        }
        return String.join(", ", terpilih);
    }

    private void onCekVoucher() {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi Nama Pelanggan dulu untuk cek voucher.");
            return;
        }
        try {
            int saldo = controller.cekSaldoVoucher(nama);
            String info = saldo >= 10
                    ? " (Memenuhi syarat 10 voucher; tukar hanya berlaku jika total tepat Rp15.000)"
                    : " (Butuh " + (10 - saldo) + " voucher lagi)";
            JOptionPane.showMessageDialog(this, "Saldo voucher " + nama + ": " + saldo + info);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal cek voucher: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onTambah() {
        try {
            String nama = tfNama.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama pelanggan wajib diisi.");
                return;
            }
            int level = (Integer) spLevel.getValue();
            String topping = ambilToppingTerpilih(toppingCheckboxes);
            int jumlah = (Integer) spJumlah.getValue();
            String metode = String.valueOf(cbMetode.getSelectedItem());
            boolean tukar = chkTukarVoucher.isSelected();

            controller.tambahPesanan(nama, level, topping, jumlah, metode, tukar);
            tfNama.setText("");
            spLevel.setValue(1);
            spJumlah.setValue(1);
            cbMetode.setSelectedItem("PICKUP");
            chkTukarVoucher.setSelected(false);
            for (JCheckBox cb : toppingCheckboxes) {
                cb.setSelected(false);
            }
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah pesanan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan yang ingin diedit.");
            return;
        }
        String idPesanan = String.valueOf(tableModel.getValueAt(row, 0)).trim();
        if (idPesanan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID pesanan kosong, tidak bisa diedit.");
            return;
        }
        String namaLama = String.valueOf(tableModel.getValueAt(row, 1));
        String digits = String.valueOf(tableModel.getValueAt(row, 2)).replaceAll("[^0-9]", "");
        int levelLama = digits.isEmpty() ? 1 : Integer.parseInt(digits);
        String toppingLama = String.valueOf(tableModel.getValueAt(row, 3));
        int jumlahLama = Integer.parseInt(tableModel.getValueAt(row, 4).toString());
        String metodeLama = String.valueOf(tableModel.getValueAt(row, 5));
        boolean tukarLama = "TUKAR 10".equals(String.valueOf(tableModel.getValueAt(row, 6)));
        String statusLama = String.valueOf(tableModel.getValueAt(row, 8));

        JTextField fNama = new JTextField(namaLama, 16);
        JSpinner fLevel = new JSpinner(new SpinnerNumberModel(Math.min(5, Math.max(1, levelLama)), 1, 5, 1));
        JSpinner fJumlah = new JSpinner(new SpinnerNumberModel(Math.max(1, jumlahLama), 1, 50, 1));
        JComboBox<String> fMetode = new JComboBox<>(new String[]{"PICKUP", "DELIVERY"});
        fMetode.setSelectedItem(metodeLama.equalsIgnoreCase("Delivery") ? "DELIVERY" : "PICKUP");

        Set<String> setToppingLama = new HashSet<>(Arrays.asList(toppingLama.split("\\s*,\\s*")));
        List<JCheckBox> fToppingBoxes = new ArrayList<>();
        JPanel toppingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (String opsi : OPSI_TOPPING) {
            JCheckBox cb = new JCheckBox(opsi, setToppingLama.contains(opsi));
            fToppingBoxes.add(cb);
            toppingPanel.add(cb);
        }

        JCheckBox fTukar = new JCheckBox("Tukar 10 Voucher (Wajib Rp15.000)", tukarLama);
        JComboBox<String> fStatus = new JComboBox<>(OPSI_STATUS);
        fStatus.setSelectedItem(statusLama);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Nama Pelanggan:")); panel.add(fNama);
        panel.add(new JLabel("Level Pedas (1-5):")); panel.add(fLevel);
        panel.add(new JLabel("Topping:")); panel.add(toppingPanel);
        panel.add(new JLabel("Jumlah:")); panel.add(fJumlah);
        panel.add(new JLabel("Metode:")); panel.add(fMetode);
        panel.add(new JLabel("Voucher:")); panel.add(fTukar);
        panel.add(new JLabel("Status:")); panel.add(fStatus);

        int res = JOptionPane.showConfirmDialog(this, panel, "Edit Pesanan #" + idPesanan, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                String namaBaru = fNama.getText().trim();
                if (namaBaru.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama pelanggan wajib diisi.");
                    return;
                }
                controller.ubahPesanan(
                        idPesanan,
                        namaBaru,
                        (Integer) fLevel.getValue(),
                        ambilToppingTerpilih(fToppingBoxes),
                        (Integer) fJumlah.getValue(),
                        String.valueOf(fMetode.getSelectedItem()),
                        fTukar.isSelected(),
                        String.valueOf(fStatus.getSelectedItem())
                );
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengedit pesanan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onUbahStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan terlebih dahulu.");
            return;
        }
        String idPesanan = String.valueOf(tableModel.getValueAt(row, 0)).trim();
        if (idPesanan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID pesanan kosong.");
            return;
        }
        String statusLama = String.valueOf(tableModel.getValueAt(row, 8));
        String pilihan = (String) JOptionPane.showInputDialog(
                this,
                "Pilih status baru untuk pesanan #" + idPesanan + ":",
                "Ubah Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                OPSI_STATUS,
                statusLama
        );
        if (pilihan != null) {
            try {
                controller.ubahStatus(idPesanan, pilihan);
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan terlebih dahulu.");
            return;
        }
        String idPesanan = String.valueOf(tableModel.getValueAt(row, 0)).trim();
        if (idPesanan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID pesanan kosong.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus pesanan #" + idPesanan + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                controller.hapusPesanan(idPesanan);
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus pesanan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void muatData() {
        try {
            List<Pesanan> list = controller.ambilSemuaPesanan();
            tableModel.setRowCount(0);
            double totalOmzet = 0.0;
            for (Pesanan p : list) {
                totalOmzet += p.getTotalHarga();
                String infoVoucher = p.isTukarVoucher() ? "TUKAR 10" : ("+" + p.getVoucherDidapat());
                tableModel.addRow(new Object[]{
                        p.getIdPesanan(),
                        p.getNamaPelanggan(),
                        p.getLevelPedas(),
                        p.getTopping(),
                        p.getJumlah(),
                        p.getMetodePengambilan(),
                        infoVoucher,
                        rupiahFormat.format(p.getTotalHarga()),
                        p.getStatus()
                });
            }
            lblSummary.setText("Total Pesanan: " + list.size() + " | Omzet: " + rupiahFormat.format(totalOmzet));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari Backend: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}