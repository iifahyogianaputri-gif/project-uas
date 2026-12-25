package com.seblak.uas.pesanan;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class PesananService {
    private static final double HARGA_DASAR = 13000.0;
    private static final double HARGA_PER_TOPPING = 2000.0;
    private static final double ONGKIR_TETAP = 2000.0;
    private static final double BATAS_VOUCHER = 15000.0;
    private static final double SYARAT_TRANSAKSI_TUKAR = 15000.0;
    private static final int VOUCHER_UNTUK_TUKAR = 10;

    private final PesananRepository repository;

    public PesananService(PesananRepository repository) {
        this.repository = repository;
    }

    public List<PesananEntity> findAll() {
        return repository.findAll();
    }

    public int hitungSaldoVoucher(String namaPelanggan, String excludeId) {
        if (namaPelanggan == null || namaPelanggan.isBlank()) {
            return 0;
        }
        List<PesananEntity> riwayat = repository.findByNamaPelangganIgnoreCase(namaPelanggan.trim());
        int saldo = 0;
        for (PesananEntity p : riwayat) {
            if (excludeId != null && excludeId.equals(p.getIdPesanan())) {
                continue;
            }
            saldo += p.getVoucherDidapat();
            if (p.isTukarVoucher()) {
                saldo -= VOUCHER_UNTUK_TUKAR;
            }
        }
        return Math.max(0, saldo);
    }

    public PesananEntity create(PesananEntity input) {
        if (input.getIdPesanan() == null || input.getIdPesanan().isBlank()) {
            input.setIdPesanan("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        hitungDanSetNilai(input, null);
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("DITERIMA");
        }
        return repository.save(input);
    }

    public PesananEntity update(String id, PesananEntity input) {
        PesananEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan: " + id));

        entity.setNamaPelanggan(input.getNamaPelanggan());
        entity.setLevelPedas(input.getLevelPedas());
        entity.setTopping(input.getTopping());
        entity.setMetodePengambilan(input.getMetodePengambilan());
        entity.setTukarVoucher(input.isTukarVoucher());

        hitungDanSetNilai(entity, id);

        if (input.getStatus() != null && !input.getStatus().isBlank()) {
            entity.setStatus(input.getStatus());
        }
        return repository.save(entity);
    }

    public PesananEntity updateStatus(String id, String status) {
        PesananEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan: " + id));
        entity.setStatus(status);
        return repository.save(entity);
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan: " + id);
        }
        repository.deleteById(id);
    }

    private void hitungDanSetNilai(PesananEntity entity, String excludeId) {
        int level = Math.min(5, Math.max(1, parseLevel(entity.getLevelPedas())));
        String metode = entity.getMetodePengambilan() != null && entity.getMetodePengambilan().equalsIgnoreCase("DELIVERY")
                ? "DELIVERY"
                : "PICKUP";

        String toppingBersih = normalisasiTopping(entity.getTopping());
        int jumlahTopping = hitungJumlahTopping(toppingBersih);
        double biayaTopping = HARGA_PER_TOPPING * jumlahTopping;

        double ongkir = metode.equals("DELIVERY") ? ONGKIR_TETAP : 0.0;
        double totalSebelumTukar = HARGA_DASAR + biayaTopping + ongkir;

        boolean pakaiVoucher = entity.isTukarVoucher();
        double totalAkhir = totalSebelumTukar;

        if (pakaiVoucher) {
            int saldo = hitungSaldoVoucher(entity.getNamaPelanggan(), excludeId);
            if (saldo < VOUCHER_UNTUK_TUKAR) {
                throw new IllegalArgumentException(
                        "Penukaran voucher ditolak: saldo voucher " + entity.getNamaPelanggan() + " adalah " + saldo + " (minimal 10)."
                );
            }
            if (Double.compare(totalSebelumTukar, SYARAT_TRANSAKSI_TUKAR) != 0) {
                throw new IllegalArgumentException(
                        "Penukaran voucher ditolak (FR-010): transaksi harus tepat Rp15.000, saat ini Rp" + (int) totalSebelumTukar + "."
                );
            }
            totalAkhir = 0.0;
        }

        int voucherDidapat = (!pakaiVoucher && totalAkhir > BATAS_VOUCHER) ? 1 : 0;

        entity.setLevelPedas(String.valueOf(level));
        entity.setTopping(toppingBersih);
        entity.setMetodePengambilan(metode);
        entity.setTotalHarga(totalAkhir);
        entity.setTukarVoucher(pakaiVoucher);
        entity.setVoucherDidapat(voucherDidapat);
    }

    private String normalisasiTopping(String topping) {
        if (topping == null || topping.isBlank()) {
            return "";
        }
        String[] parts = topping.split("\\s*,\\s*");
        List<String> bersih = new java.util.ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
                bersih.add(t);
            }
        }
        return String.join(", ", bersih);
    }

    private int hitungJumlahTopping(String toppingBersih) {
        if (toppingBersih == null || toppingBersih.isBlank()) {
            return 0;
        }
        return toppingBersih.split("\\s*,\\s*").length;
    }

    private int parseLevel(String levelStr) {
        if (levelStr == null || levelStr.isBlank()) {
            return 1;
        }
        String digits = levelStr.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 1;
        }
        return Integer.parseInt(digits);
    }
}