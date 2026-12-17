package com.example.ukiyoesanpo.repository;

import com.example.ukiyoesanpo.entity.UkiyoeVisit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * ukiyoe_visit テーブルとやり取りする係。
 *
 * メソッドの名前のルール（findBy + 項目名）に合わせて書くと、
 * Spring Data JPA が SQL を自動で作ってくれる。
 */
public interface UkiyoeVisitRepository extends JpaRepository<UkiyoeVisit, Long> {

    /**
     * 名所の番号から、その名所の写真とメモを探す（無いときは空）。
     * SELECT * FROM ukiyoe_visit WHERE ukiyoe_spot_id = ? と同じ。
     */
    Optional<UkiyoeVisit> findByUkiyoeSpotId(Long ukiyoeSpotId);
}