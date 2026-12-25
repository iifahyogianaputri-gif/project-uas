package com.seblak.uas.pesanan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PesananRepository extends JpaRepository<PesananEntity, String> {
    List<PesananEntity> findByNamaPelangganIgnoreCase(String namaPelanggan);
}