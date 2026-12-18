-- =========================================================
-- V9：わたしの発見（まち歩きで見つけた史跡）の表を作る
-- ・使う人が自分で登録する
-- ・写真のファイル名（photo_file）は、あとの手順で使う
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

CREATE TABLE discovery (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- 史跡の名前（例：〇〇の渡し跡）
    name        VARCHAR(50)   NOT NULL,
    -- 場所（緯度・経度）
    latitude    DOUBLE        NOT NULL,
    longitude   DOUBLE        NOT NULL,
    -- 保存した写真のファイル名（無いときは空）
    photo_file  VARCHAR(100),
    -- 看板の内容（1000文字まで）
    sign_text   VARCHAR(1000),
    -- わたしのメモ（1000文字まで）
    memo        VARCHAR(1000),
    -- 発見日（無くてもよい）
    found_on    DATE,
    -- 登録した日時、最後に保存した日時
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NOT NULL
);