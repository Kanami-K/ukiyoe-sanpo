-- =========================================================
-- V6：浮世絵の名所に登録する「わたしの写真とメモ」の表を作る
-- ・1つの名所に1件だけ（ukiyoe_spot_id に UNIQUE を付ける）
-- ・写真のファイル名（photo_file）は、次の手順で使う
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

CREATE TABLE ukiyoe_visit (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- どの名所か（ukiyoe_spot の id）
    ukiyoe_spot_id BIGINT        NOT NULL,
    -- 保存した写真のファイル名（無いときは空）
    photo_file     VARCHAR(100),
    -- わたしのメモ（1000文字まで）
    memo           VARCHAR(1000),
    -- 訪問日（無くてもよい）
    visited_on     DATE,
    -- 最後に保存した日時
    updated_at     TIMESTAMP     NOT NULL,
    -- 1つの名所に1件だけ
    CONSTRAINT uk_ukiyoe_visit_spot UNIQUE (ukiyoe_spot_id),
    -- ukiyoe_spot に無い番号は入れられないようにする
    CONSTRAINT fk_ukiyoe_visit_spot FOREIGN KEY (ukiyoe_spot_id) REFERENCES ukiyoe_spot (id)
);