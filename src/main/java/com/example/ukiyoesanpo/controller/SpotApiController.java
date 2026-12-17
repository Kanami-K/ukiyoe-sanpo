package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 地図のピン用のデータを JSON で返すコントローラー。
 *
 * @RestController を付けると、メソッドが返したものがそのまま JSON になって
 * ブラウザに送られる（Flask でいう jsonify）。
 * 画面（HTML）を返す @Controller とは、ここがちがう。
 */
@RestController
public class SpotApiController {

    private final UkiyoeSpotRepository ukiyoeSpotRepository;

    public SpotApiController(UkiyoeSpotRepository ukiyoeSpotRepository) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
    }

    /**
     * 地図に立てるピン1本ぶんのデータ。
     * record を使うと、項目を並べるだけで「値を入れて読むだけのクラス」が作れる。
     *
     * @param type       ピンの種類（"ukiyoe" = 浮世絵の名所。あとで "discovery" = わたしの発見 を足す）
     * @param name       名前
     * @param nameKana   名前の読み仮名（無いときは null）
     * @param placeName  今の場所
     * @param label      小さく表示する説明（シリーズ名）
     * @param latitude   緯度
     * @param longitude  経度
     * @param url        詳しいページの URL
     */
    public record MapSpot(
            String type,
            String name,
            String nameKana,
            String placeName,
            String label,
            Double latitude,
            Double longitude,
            String url
    ) {
    }

    /**
     * GET /api/spots
     * 浮世絵の名所を全部取ってきて、ピン用のデータに変えて返す。
     */
    @GetMapping("/api/spots")
    public List<MapSpot> spots() {
        List<UkiyoeSpot> ukiyoeSpots = ukiyoeSpotRepository.findAllByOrderBySeriesAscSeriesNoAsc();

        // stream().map(...) で、UkiyoeSpot 1件ずつを MapSpot に作りかえる
        return ukiyoeSpots.stream()
                .map(spot -> new MapSpot(
                        "ukiyoe",
                        spot.getName(),
                        spot.getNameKana(),
                        spot.getPlaceName(),
                        spot.getSeriesLabel(),
                        spot.getLatitude(),
                        spot.getLongitude(),
                        "/ukiyoe/" + spot.getId()
                ))
                .toList();
    }
}