package model;

public class Pesanan {
    private String idPesanan;
    private String namaPelanggan;
    private String levelPedas;
    private String topping;
    private int jumlah;
    private String metodePengambilan;
    private double totalHarga;
    private int voucherDidapat;
    private boolean tukarVoucher;
    private String status;

    public Pesanan() {}

    public String getIdPesanan() { return idPesanan; }
    public void setIdPesanan(String idPesanan) { this.idPesanan = idPesanan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public String getLevelPedas() { return levelPedas; }
    public void setLevelPedas(String levelPedas) { this.levelPedas = levelPedas; }
    public String getTopping() { return topping; }
    public void setTopping(String topping) { this.topping = topping; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getMetodePengambilan() { return metodePengambilan; }
    public void setMetodePengambilan(String metodePengambilan) { this.metodePengambilan = metodePengambilan; }
    public double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(double totalHarga) { this.totalHarga = totalHarga; }
    public int getVoucherDidapat() { return voucherDidapat; }
    public void setVoucherDidapat(int voucherDidapat) { this.voucherDidapat = voucherDidapat; }
    public boolean isTukarVoucher() { return tukarVoucher; }
    public void setTukarVoucher(boolean tukarVoucher) { this.tukarVoucher = tukarVoucher; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}