package controller;

import client.PesananApiClient;
import model.Pesanan;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PesananController {
    private final PesananApiClient apiClient;

    public PesananController(String baseUrl) {
        this.apiClient = new PesananApiClient(baseUrl);
    }

    public List<Pesanan> ambilSemuaPesanan() throws Exception {
        String json = apiClient.getAllPesananJson();
        return parseJsonArray(json);
    }

    public int cekSaldoVoucher(String namaPelanggan) throws Exception {
        String json = apiClient.getSaldoVoucherJson(namaPelanggan);
        return extractInt(json, "saldoVoucher");
    }

    public void tambahPesanan(
            String namaPelanggan,
            int levelPedas,
            String topping,
            int jumlah,
            String metodePengambilan,
            boolean tukarVoucher
    ) throws Exception {
        String body = String.format(
                "{\"namaPelanggan\":\"%s\",\"levelPedas\":\"%d\",\"topping\":\"%s\",\"jumlah\":%d,\"metodePengambilan\":\"%s\",\"tukarVoucher\":%s}",
                escapeJson(namaPelanggan), levelPedas, escapeJson(topping), jumlah, escapeJson(metodePengambilan), tukarVoucher
        );
        apiClient.createPesananJson(body);
    }

    public void ubahPesanan(
            String idPesanan,
            String namaPelanggan,
            int levelPedas,
            String topping,
            int jumlah,
            String metodePengambilan,
            boolean tukarVoucher,
            String status
    ) throws Exception {
        String body = String.format(
                "{\"namaPelanggan\":\"%s\",\"levelPedas\":\"%d\",\"topping\":\"%s\",\"jumlah\":%d,\"metodePengambilan\":\"%s\",\"tukarVoucher\":%s,\"status\":\"%s\"}",
                escapeJson(namaPelanggan), levelPedas, escapeJson(topping), jumlah, escapeJson(metodePengambilan), tukarVoucher, escapeJson(status)
        );
        apiClient.updatePesananJson(idPesanan, body);
    }

    public void ubahStatus(String idPesanan, String status) throws Exception {
        apiClient.updateStatusJson(idPesanan, status);
    }

    public void hapusPesanan(String idPesanan) throws Exception {
        apiClient.deletePesanan(idPesanan);
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private List<Pesanan> parseJsonArray(String json) {
        List<Pesanan> list = new ArrayList<>();
        Matcher objMatcher = Pattern.compile("\\{[^{}]*\\}").matcher(json);
        while (objMatcher.find()) {
            String obj = objMatcher.group();
            Pesanan p = new Pesanan();
            String idVal = extractStringOrNumber(obj, "idPesanan");
            if (idVal.isEmpty()) {
                idVal = extractStringOrNumber(obj, "id");
            }
            p.setIdPesanan(idVal);
            p.setNamaPelanggan(extractString(obj, "namaPelanggan"));
            String lvl = extractStringOrNumber(obj, "levelPedas");
            p.setLevelPedas(lvl.isEmpty() ? "1" : lvl);
            p.setTopping(extractString(obj, "topping"));
            p.setJumlah(Math.max(1, extractInt(obj, "jumlah")));
            p.setMetodePengambilan(extractString(obj, "metodePengambilan"));
            p.setTotalHarga(extractDouble(obj, "totalHarga"));
            p.setVoucherDidapat(extractInt(obj, "voucherDidapat"));
            p.setTukarVoucher(extractBoolean(obj, "tukarVoucher"));
            p.setStatus(extractString(obj, "status"));
            list.add(p);
        }
        return list;
    }

    private String extractString(String obj, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(obj);
        return m.find() ? m.group(1) : "";
    }

    private String extractStringOrNumber(String obj, String key) {
        Matcher strM = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(obj);
        if (strM.find()) return strM.group(1);
        Matcher numM = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9]+)").matcher(obj);
        return numM.find() ? numM.group(1) : "";
    }

    private int extractInt(String obj, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(obj);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private double extractDouble(String obj, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9.]+)").matcher(obj);
        return m.find() ? Double.parseDouble(m.group(1)) : 0.0;
    }

    private boolean extractBoolean(String obj, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(true|false)").matcher(obj);
        return m.find() && Boolean.parseBoolean(m.group(1));
    }
}