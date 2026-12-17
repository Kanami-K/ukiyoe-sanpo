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
 * ・画像の URL と年代だけは、起動時に国立国会図書館の API から取ってきて保存するので、
 *   それ専用のメソッド updateFromNdl を用意している。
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

    /** 名前の読み仮名（例：りょうごくはなび）（V5 で追加） */
    private String nameKana;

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

    /** 絵の説明（V5 で追加。無いときは null） */
    private String description;

    /** 季節：SPRING / SUMMER / AUTUMN / WINTER（V5 で追加） */
    private String season;

    /** 和暦の年代（例：安政４）。起動時に API から入れる */
    private String publishedEra;

    /** 西暦の年（例：1857）。起動時に API から入れる */
    private Integer publishedYear;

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
     * 国会図書館の API から取ってきた情報を保存する。
     * あとで repository.save(...) を呼ぶと、データベースに書き込まれる。
     */
    public void updateFromNdl(String imageUrl, String imageCredit, String publishedEra, Integer publishedYear) {
        this.imageUrl = imageUrl;
        this.imageCredit = imageCredit;
        this.publishedEra = publishedEra;
        this.publishedYear = publishedYear;
    }

    // ===== 画面から値を読むための getter =====

    public Long getId() { return id; }
    public String getSeries() { return series; }
    public Integer getSeriesNo() { return seriesNo; }
    public String getName() { return name; }
    public String getNameKana() { return nameKana; }
    public String getPrintTitle() { return printTitle; }
    public String getArtist() { return artist; }
    public String getPlaceName() { return placeName; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getDescription() { return description; }
    public String getSeason() { return season; }
    public String getPublishedEra() { return publishedEra; }
    public Integer getPublishedYear() { return publishedYear; }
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

    /**
     * 季節の日本語名を返す（例：SPRING → 春）。季節が無いときは null。
     * ※ switch に null を渡すとエラーになるので、先に null かどうかを調べる
     */
    public String getSeasonLabel() {
        if (season == null) {
            return null;
        }
        return switch (season) {
            case "SPRING" -> "春";
            case "SUMMER" -> "夏";
            case "AUTUMN" -> "秋";
            case "WINTER" -> "冬";
            default -> season;
        };
    }

    /**
     * 年代の表示用の文を返す（例：1857年（安政４））。年が無いときは null。
     */
    public String getPublishedLabel() {
        if (publishedYear == null) {
            return null;
        }
        if (publishedEra == null) {
            return publishedYear + "年";
        }
        return publishedYear + "年（" + publishedEra + "）";
    }
}