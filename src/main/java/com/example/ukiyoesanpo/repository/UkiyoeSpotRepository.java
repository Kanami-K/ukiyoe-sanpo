package com.example.ukiyoesanpo.repository;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 浮世絵の名所を、データベースから取ってくる係。
 *
 * JpaRepository を継承するだけで、findAll（全部取る）や findById（番号で1件取る）が
 * 自動で使えるようになる。SQL を自分で書かなくてよい。
 */
public interface UkiyoeSpotRepository extends JpaRepository<UkiyoeSpot, Long> {

    /**
     * シリーズ順 → シリーズの中の番号順に並べて、全部取ってくる。
     * メソッド名を決まった書き方にすると、Spring が中身（SQL）を自動で作ってくれる。
     */
    List<UkiyoeSpot> findAllByOrderBySeriesAscSeriesNoAsc();
}