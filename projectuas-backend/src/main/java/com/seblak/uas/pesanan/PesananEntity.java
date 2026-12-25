package com.seblak.uas.pesanan;

import jakarta.persistence.*;

@Entity
@Table(name = "pesanan")
public class PesananEntity {
    @Id
    @Column(name = "id_pesanan", length = 50, nullable = false)
    private String idPesanan;

    @Column(name = "level_pedas", length = 20)
    private String levelPedas;

    @Column(length = 100)
    private String topping;

    @Column(name = "metode_pengambilan", length = 20)
    private String metodePengambilan;

    @Column(name = "total_harga")
    private Double totalHarga;

    @Column(name = "nama_pelanggan", length = 120, nullable = false)
    private String namaPelanggan = "";

    @Column(name = "voucher_didapat", nullable = false)
    private int voucherDidapat = 0;

    @Column(name = "tukar_voucher", nullable = false)
    private boolean tukarVoucher = false;

    @Column(length = 30, nullable = false)
    private String status = "DITERIMA";

    public String getIdPesanan() { return idPesanan; }
    public void setIdPesanan(String idPesanan) { this.idPesanan = idPesanan; }
    public String getLevelPedas() { return levelPedas; }
    public void setLevelPedas(String levelPedas) { this.levelPedas = levelPedas; }
    public String getTopping() { return topping; }
    public void setTopping(String topping) { this.topping = topping; }
    public String getMetodePengambilan() { return metodePengambilan; }
    public void setMetodePengambilan(String metodePengambilan) { this.metodePengambilan = metodePengambilan; }
    public Double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(Double totalHarga) { this.totalHarga = totalHarga; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public int getVoucherDidapat() { return voucherDidapat; }
    public void setVoucherDidapat(int voucherDidapat) { this.voucherDidapat = voucherDidapat; }
    public boolean isTukarVoucher() { return tukarVoucher; }
    public void setTukarVoucher(boolean tukarVoucher) { this.tukarVoucher = tukarVoucher; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}