package com.example.ukiyoesanpo.form;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 「史跡の登録」画面の入力欄の値を入れるクラス。
 * Flask-WTF のフォームクラスにあたる。
 */
public class DiscoveryForm {

    /** 史跡の名前（必須、50文字まで） */
    @NotBlank(message = "名前を入力してください。")
    @Size(max = 50, message = "名前は50文字以内で入力してください。")
    private String name;

    /** 緯度（必須。地図をクリックすると入る） */
    @NotNull(message = "地図をクリックして、場所を選んでください。")
    @DecimalMin(value = "-90.0", message = "緯度は-90から90の間で入力してください。")
    @DecimalMax(value = "90.0", message = "緯度は-90から90の間で入力してください。")
    private Double latitude;

    /** 経度（必須。地図をクリックすると入る） */
    @NotNull(message = "地図をクリックして、場所を選んでください。")
    @DecimalMin(value = "-180.0", message = "経度は-180から180の間で入力してください。")
    @DecimalMax(value = "180.0", message = "経度は-180から180の間で入力してください。")
    private Double longitude;

    /** 看板の内容（1000文字まで。空でもよい） */
    @Size(max = 1000, message = "看板の内容は1000文字以内で入力してください。")
    private String signText;

    /** わたしのメモ（1000文字まで。空でもよい） */
    @Size(max = 1000, message = "メモは1000文字以内で入力してください。")
    private String memo;

    /** 発見日（今日まで。空でもよい） */
    @PastOrPresent(message = "発見日は今日までの日付を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate foundOn;

    // ===== 画面とのやり取りに使う getter と setter =====

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getSignText() { return signText; }
    public void setSignText(String signText) { this.signText = signText; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public LocalDate getFoundOn() { return foundOn; }
    public void setFoundOn(LocalDate foundOn) { this.foundOn = foundOn; }
}