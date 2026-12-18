package com.example.ukiyoesanpo.form;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * 「写真とメモの登録」画面の入力欄の値を入れるクラス。
 * Flask-WTF のフォームクラスにあたる。
 *
 * ・@Size や @PastOrPresent が入力チェックのルール。
 * ・コントローラーで @Valid を付けると、保存する前にチェックされる。
 * ・写真が JPEG・PNG かどうかは、保存するとき（PhotoStorage）にチェックする。
 */
public class VisitForm {

    /** わたしのメモ（1000文字まで。空でもよい） */
    @Size(max = 1000, message = "メモは1000文字以内で入力してください。")
    private String memo;

    /**
     * 訪問日（今日まで。空でもよい）
     * @DateTimeFormat で、入力欄の「2026-12-17」の形の文字を日付に変える
     */
    @PastOrPresent(message = "訪問日は今日までの日付を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate visitedOn;

    /** 新しく選んだ写真（選ばなかったときは、中身が空） */
    private MultipartFile photo;

    /** 「この写真を削除する」にチェックを入れたか */
    private boolean deletePhoto;

    // ===== 画面とのやり取りに使う getter と setter =====

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public LocalDate getVisitedOn() { return visitedOn; }
    public void setVisitedOn(LocalDate visitedOn) { this.visitedOn = visitedOn; }

    public MultipartFile getPhoto() { return photo; }
    public void setPhoto(MultipartFile photo) { this.photo = photo; }

    public boolean isDeletePhoto() { return deletePhoto; }
    public void setDeletePhoto(boolean deletePhoto) { this.deletePhoto = deletePhoto; }
}