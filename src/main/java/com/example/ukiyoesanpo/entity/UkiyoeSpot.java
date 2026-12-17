package com.example.ukiyoesanpo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 浮世絵の名所（ukiyoe_spot テーブルの1行）を表すクラス。
 *
 * ・名所のデータはアプリ側で用意する（マイグレーションで入れる）。
 * ・画像の URL だけは、起動時に国立国会図書館の API から取ってきて保存するので、
 *   それ専用のメソッド updateImage を用意している。
 * ・フィールド名 seriesNo は、自動で列名 series_no に対応づけられる
 *   （キャメルケース → スネークケース）。
 * ・表には aic_artwork_id 列（V3 で追加、今は使っていない）もあるが、
 *   Java 側で使わない列があっても問題ない。
 */
@Entity
@Table(name = "ukiyoe_spot")
public class UkiyoeSpot {

    /** 自動で振られる番号 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** シリーズ（例：EDO100） */
    private String series;

    /** シリーズの中の番号 */
    private Integer seriesNo;

    /** 名所の名前（例：両国花火） */
    private String name;

    /** 浮世絵の題名（例：名所江戸百景 両国花火） */
    private String printTitle;

    /** 絵師（例：歌川広重） */
    private String artist;

    /** 今の場所（例：両国橋（東京都中央区・墨田区）） */
    private String placeName;

    /** 緯度 */
    private Double latitude;

    /** 経度 */
    private Double longitude;

    /** 浮世絵の画像の URL（まだ無いときは null） */
    private String imageUrl;

    /** 画像の出典（まだ無いときは null） */
    private String imageCredit;

    /** The Met の作品番号（今は使っていない。無いときは null） */
    private Long metObjectId;

    /** 国立国会図書館デジタルコレクションの資料番号（V4 で追加。無いときは null） */
    private Long ndlPid;

    /** JPA（データベースとのやり取りの仕組み）が使う、引数なしのコンストラクタ */
    protected UkiyoeSpot() {
    }

    /**
     * 画像の URL と出典を保存する（起動時に API から取ってきたときに使う）。
     * あとで repository.save(...) を呼ぶと、データベースに書き込まれる。
     */
    public void updateImage(String imageUrl, String imageCredit) {
        this.imageUrl = imageUrl;
        this.imageCredit = imageCredit;
    }

    // ===== 画面から値を読むための getter =====

    public Long getId() { return id; }
    public String getSeries() { return series; }
    public Integer getSeriesNo() { return seriesNo; }
    public String getName() { return name; }
    public String getPrintTitle() { return printTitle; }
    public String getArtist() { return artist; }
    public String getPlaceName() { return placeName; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public Long getMetObjectId() { return metObjectId; }
    public Long getNdlPid() { return ndlPid; }

    /**
     * シリーズの日本語名を返す（画面に表示する用）。
     * データベースには EDO100 のような短い記号で入れているので、ここで読みかえる。
     */
    public String getSeriesLabel() {
        return switch (series) {
            case "EDO100" -> "名所江戸百景";
            case "TOKAIDO53" -> "東海道五十三次";
            default -> series;
        };
    }
}