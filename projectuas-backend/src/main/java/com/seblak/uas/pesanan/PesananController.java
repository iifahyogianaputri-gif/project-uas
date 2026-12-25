package com.seblak.uas.pesanan;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pesanan")
@CrossOrigin(origins = "*")
public class PesananController {
    private final PesananService service;

    public PesananController(PesananService service) {
        this.service = service;
    }

    @GetMapping
    public List<PesananEntity> getAll() {
        return service.findAll();
    }

    @GetMapping("/voucher/{nama}")
    public Map<String, Object> cekVoucher(@PathVariable String nama) {
        int saldo = service.hitungSaldoVoucher(nama, null);
        return Map.of("namaPelanggan", nama, "saldoVoucher", saldo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PesananEntity create(@RequestBody PesananEntity pesanan) {
        return service.create(pesanan);
    }

    @PutMapping("/{id}")
    public PesananEntity update(@PathVariable String id, @RequestBody PesananEntity pesanan) {
        return service.update(id, pesanan);
    }

    @PatchMapping("/{id}/status")
    public PesananEntity updateStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        return service.updateStatus(id, body.getOrDefault("status", "DIPROSES"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}