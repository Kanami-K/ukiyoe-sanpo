package com.example.ukiyoesanpo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 浮世絵の名所に登録した「わたしの写真とメモ」（ukiyoe_visit テーブルの1行）。
 *
 * ・1つの名所に1件だけ。
 * ・どの名所のものかは、ukiyoeSpotId（名所の番号）で覚えておく。
 * ・写真はファイル名だけを覚える（写真のファイルそのものは uploads フォルダにある）。
 */
@Entity
@Table(name = "ukiyoe_visit")
public class UkiyoeVisit {

    /** 自動で振られる番号 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** どの名所か（ukiyoe_spot の id） */
    private Long ukiyoeSpotId;

    /** 保存した写真のファイル名（無いときは null） */
    private String photoFile;

    /** わたしのメモ（無いときは null） */
    private String memo;

    /** 訪問日（無いときは null） */
    private LocalDate visitedOn;

    /** 最後に保存した日時 */
    private LocalDateTime updatedAt;

    /** JPA が使う、引数なしのコンストラクタ */
    protected UkiyoeVisit() {
    }

    /**
     * 新しく作るときに使うコンストラクタ。
     *
     * @param ukiyoeSpotId どの名所のものか
     */
    public UkiyoeVisit(Long ukiyoeSpotId) {
        this.ukiyoeSpotId = ukiyoeSpotId;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * メモと訪問日を書きかえる。保存した日時も今の時刻にする。
     */
    public void updateMemo(String memo, LocalDate visitedOn) {
        this.memo = memo;
        this.visitedOn = visitedOn;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 写真のファイル名を書きかえる（null を渡すと「写真なし」になる）。
     */
    public void updatePhoto(String photoFile) {
        this.photoFile = photoFile;
        this.updatedAt = LocalDateTime.now();
    }

    /** メモか訪問日のどちらかが入っているか（「わたしのメモ」の表示に使う） */
    public boolean hasMemoOrDate() {
        return memo != null || visitedOn != null;
    }

    /** 写真・メモ・訪問日のどれか1つでも入っているか（ボタンの文を切りかえるのに使う） */
    public boolean hasAnything() {
        return photoFile != null || hasMemoOrDate();
    }

    // ===== getter =====

    public Long getId() { return id; }
    public Long getUkiyoeSpotId() { return ukiyoeSpotId; }
    public String getPhotoFile() { return photoFile; }
    public String getMemo() { return memo; }
    public LocalDate getVisitedOn() { return visitedOn; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}