package com.example.ukiyoesanpo.repository;

import com.example.ukiyoesanpo.entity.Discovery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * discovery テーブルとやり取りする係。
 */
public interface DiscoveryRepository extends JpaRepository<Discovery, Long> {

    /**
     * 新しく登録した順に全部取ってくる（あとの手順で、地図のピンに使う）。
     * SELECT * FROM discovery ORDER BY created_at DESC と同じ。
     */
    List<Discovery> findAllByOrderByCreatedAtDesc();
}