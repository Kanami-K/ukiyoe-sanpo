-- =========================================================
-- V1：浮世絵の名所（ukiyoe_spot）の表を作る
-- ※ 一度動かしたら、このファイルは書き換えない。
--   変えたいときは V2、V3 … と新しいファイルを作る。
-- =========================================================
CREATE TABLE ukiyoe_spot (
    -- 自動で振られる番号（1, 2, 3 …）
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- シリーズ（例：EDO100 = 名所江戸百景、TOKAIDO53 = 東海道五十三次）
    series        VARCHAR(30)  NOT NULL,
    -- シリーズの中の番号（並べる順番に使う）
    series_no     INT          NOT NULL,
    -- 名所の名前（例：両国花火）
    name          VARCHAR(50)  NOT NULL,
    -- 浮世絵の題名（例：名所江戸百景 両国花火）
    print_title   VARCHAR(100) NOT NULL,
    -- 絵師（例：歌川広重）
    artist        VARCHAR(50)  NOT NULL,
    -- 今の場所（例：両国橋付近（東京都墨田区））
    place_name    VARCHAR(100) NOT NULL,
    -- 緯度・経度（地図のピンの位置）
    latitude      DOUBLE       NOT NULL,
    longitude     DOUBLE       NOT NULL,
    -- 浮世絵の画像のURLと、その出典（まだ無いときは空でよい）
    image_url     VARCHAR(500),
    image_credit  VARCHAR(200),
    -- The Met の作品番号（API で画像を取るときに使う。無ければ空）
    met_object_id BIGINT,
    -- 同じシリーズの同じ番号が2回入らないようにする
    CONSTRAINT uq_ukiyoe_spot_series_no UNIQUE (series, series_no)
);