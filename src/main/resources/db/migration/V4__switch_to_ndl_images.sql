-- =========================================================
-- V4：浮世絵の画像を、国立国会図書館デジタルコレクションに切りかえる
-- ・V3 でシカゴ美術館の画像を入れたが、訓練校のネットワークから
--   画像サーバーに断られて表示できなかったため
-- ・国会図書館の資料番号（永続的識別子の数字の部分）の列を足して、20枚分を入れる
-- ・画像の URL と出典をいったん空に戻し、起動時に国会図書館の API から取り直す
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

-- 国会図書館の資料番号を入れる列を足す
ALTER TABLE ukiyoe_spot ADD COLUMN ndl_pid BIGINT;

-- シリーズの番号（series_no）ごとに、国会図書館の資料番号を入れる
UPDATE ukiyoe_spot SET ndl_pid = 1312237 WHERE series = 'EDO100' AND series_no = 1;
UPDATE ukiyoe_spot SET ndl_pid = 1312246 WHERE series = 'EDO100' AND series_no = 10;
UPDATE ukiyoe_spot SET ndl_pid = 1312247 WHERE series = 'EDO100' AND series_no = 11;
UPDATE ukiyoe_spot SET ndl_pid = 1312264 WHERE series = 'EDO100' AND series_no = 28;
UPDATE ukiyoe_spot SET ndl_pid = 1312266 WHERE series = 'EDO100' AND series_no = 30;
UPDATE ukiyoe_spot SET ndl_pid = 1312282 WHERE series = 'EDO100' AND series_no = 47;
UPDATE ukiyoe_spot SET ndl_pid = 1312283 WHERE series = 'EDO100' AND series_no = 48;
UPDATE ukiyoe_spot SET ndl_pid = 1312294 WHERE series = 'EDO100' AND series_no = 58;
UPDATE ukiyoe_spot SET ndl_pid = 1312298 WHERE series = 'EDO100' AND series_no = 62;
UPDATE ukiyoe_spot SET ndl_pid = 1312300 WHERE series = 'EDO100' AND series_no = 64;
UPDATE ukiyoe_spot SET ndl_pid = 1312301 WHERE series = 'EDO100' AND series_no = 65;
UPDATE ukiyoe_spot SET ndl_pid = 1312315 WHERE series = 'EDO100' AND series_no = 79;
UPDATE ukiyoe_spot SET ndl_pid = 1312322 WHERE series = 'EDO100' AND series_no = 86;
UPDATE ukiyoe_spot SET ndl_pid = 1312334 WHERE series = 'EDO100' AND series_no = 98;
UPDATE ukiyoe_spot SET ndl_pid = 1312335 WHERE series = 'EDO100' AND series_no = 99;
UPDATE ukiyoe_spot SET ndl_pid = 1312339 WHERE series = 'EDO100' AND series_no = 103;
UPDATE ukiyoe_spot SET ndl_pid = 1312347 WHERE series = 'EDO100' AND series_no = 111;
UPDATE ukiyoe_spot SET ndl_pid = 1312351 WHERE series = 'EDO100' AND series_no = 115;
UPDATE ukiyoe_spot SET ndl_pid = 1312353 WHERE series = 'EDO100' AND series_no = 117;
UPDATE ukiyoe_spot SET ndl_pid = 1312354 WHERE series = 'EDO100' AND series_no = 118;

-- 画像の URL と出典を空に戻す（起動時に国会図書館の API から取り直す）
UPDATE ukiyoe_spot SET image_url = NULL, image_credit = NULL WHERE ndl_pid IS NOT NULL;