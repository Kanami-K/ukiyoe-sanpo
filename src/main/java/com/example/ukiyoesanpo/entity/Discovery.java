package com.example.ukiyoesanpo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * わたしの発見（discovery テーブルの1行）。
 * まち歩きで見つけた史跡（看板や石碑など）を、使う人が自分で登録する。
 */
@Entity
@Table(name = "discovery")
public class Discovery {

    /** 自動で振られる番号 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 史跡の名前 */
    private String name;

    /** 緯度 */
    private Double latitude;

    /** 経度 */
    private Double longitude;

    /** 保存した写真のファイル名（あとの手順で使う。無いときは null） */
    private String photoFile;

    /** 看板の内容（無いときは null） */
    private String signText;

    /** わたしのメモ（無いときは null） */
    private String memo;

    /** 発見日（無いときは null） */
    private LocalDate foundOn;

    /** 登録した日時 */
    private LocalDateTime createdAt;

    /** 最後に保存した日時 */
    private LocalDateTime updatedAt;

    /** JPA が使う、引数なしのコンストラクタ */
    protected Discovery() {
    }

    /**
     * 新しく登録するときに使うコンストラクタ。
     */
    public Discovery(String name, Double latitude, Double longitude,
                     String signText, String memo, LocalDate foundOn) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.signText = signText;
        this.memo = memo;
        this.foundOn = foundOn;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    // ===== getter =====

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getPhotoFile() { return photoFile; }
    public String getSignText() { return signText; }
    public String getMemo() { return memo; }
    public LocalDate getFoundOn() { return foundOn; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}