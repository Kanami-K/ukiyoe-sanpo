-- =========================================================
-- V3：浮世絵の画像を入れるための準備
-- ・シカゴ美術館（Art Institute of Chicago、略して AIC）の作品番号の列を足す
-- ・名所江戸百景の19枚に、AIC の作品番号を入れる
--   （番号は、所蔵先をまとめたページで調べたもの。
--     アプリの起動時に AIC の API で画像を取り、取れなかったものはあとで直す）
-- ・千住の大はし（103）は AIC に無いので、国立国会図書館の画像を直接入れる
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

-- AIC の作品番号を入れる列を足す（無いときは空でよい）
ALTER TABLE ukiyoe_spot ADD COLUMN aic_artwork_id BIGINT;

-- シリーズの番号（series_no）ごとに、AIC の作品番号を入れる
UPDATE ukiyoe_spot SET aic_artwork_id = 13199 WHERE series = 'EDO100' AND series_no = 1;
UPDATE ukiyoe_spot SET aic_artwork_id = 34009 WHERE series = 'EDO100' AND series_no = 10;
UPDATE ukiyoe_spot SET aic_artwork_id = 88454 WHERE series = 'EDO100' AND series_no = 11;
UPDATE ukiyoe_spot SET aic_artwork_id = 34234 WHERE series = 'EDO100' AND series_no = 28;
UPDATE ukiyoe_spot SET aic_artwork_id = 26577 WHERE series = 'EDO100' AND series_no = 30;
UPDATE ukiyoe_spot SET aic_artwork_id = 34255 WHERE series = 'EDO100' AND series_no = 47;
UPDATE ukiyoe_spot SET aic_artwork_id = 34252 WHERE series = 'EDO100' AND series_no = 48;
UPDATE ukiyoe_spot SET aic_artwork_id = 26545 WHERE series = 'EDO100' AND series_no = 58;
UPDATE ukiyoe_spot SET aic_artwork_id = 26550 WHERE series = 'EDO100' AND series_no = 62;
UPDATE ukiyoe_spot SET aic_artwork_id = 34100 WHERE series = 'EDO100' AND series_no = 64;
UPDATE ukiyoe_spot SET aic_artwork_id = 34103 WHERE series = 'EDO100' AND series_no = 65;
UPDATE ukiyoe_spot SET aic_artwork_id = 34311 WHERE series = 'EDO100' AND series_no = 79;
UPDATE ukiyoe_spot SET aic_artwork_id = 34321 WHERE series = 'EDO100' AND series_no = 86;
UPDATE ukiyoe_spot SET aic_artwork_id = 26522 WHERE series = 'EDO100' AND series_no = 98;
UPDATE ukiyoe_spot SET aic_artwork_id = 34096 WHERE series = 'EDO100' AND series_no = 99;
UPDATE ukiyoe_spot SET aic_artwork_id = 26615 WHERE series = 'EDO100' AND series_no = 111;
UPDATE ukiyoe_spot SET aic_artwork_id = 34183 WHERE series = 'EDO100' AND series_no = 115;
UPDATE ukiyoe_spot SET aic_artwork_id = 13171 WHERE series = 'EDO100' AND series_no = 117;
UPDATE ukiyoe_spot SET aic_artwork_id = 13183 WHERE series = 'EDO100' AND series_no = 118;

-- 千住の大はし（103）：国立国会図書館デジタルコレクションの画像（IIIF 形式、幅600px）
UPDATE ukiyoe_spot
SET image_url    = 'https://dl.ndl.go.jp/api/iiif/1312339/R0000001/full/600,/0/default.jpg',
    image_credit = '国立国会図書館デジタルコレクション'
WHERE series = 'EDO100' AND series_no = 103;