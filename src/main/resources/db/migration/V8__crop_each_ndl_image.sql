-- =========================================================
-- V8：浮世絵の画像を、1枚ずつ合った範囲で切り取る
-- ・V7 では全部同じ範囲（pct:12,10,79,77）で切り取ったが、
--   撮影したときの絵の位置が1枚ずつ少しずれていて、端が切れる絵があった
-- ・20枚それぞれの紙の端の位置を測って、絵ごとに範囲を決めた
--   pct:左,上,幅,高さ（すべて元の画像に対する %）
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312237/R0000001/pct:14.2,11.1,77.2,76.7/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 1;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312246/R0000001/pct:12.2,10.2,77.2,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 10;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312247/R0000001/pct:12.8,10.9,77.0,76.7/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 11;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312264/R0000001/pct:12.6,9.1,76.8,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 28;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312266/R0000001/pct:11.6,8.7,77.4,76.9/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 30;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312282/R0000001/pct:9.8,8.5,77.2,76.7/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 47;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312283/R0000001/pct:10.6,8.5,76.8,76.9/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 48;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312294/R0000001/pct:13.2,8.7,77.6,76.7/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 58;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312298/R0000001/pct:14.0,10.6,77.0,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 62;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312300/R0000001/pct:12.6,10.5,76.8,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 64;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312301/R0000001/pct:12.2,11.4,77.2,76.4/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 65;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312315/R0000001/pct:11.8,10.2,77.2,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 79;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312322/R0000001/pct:13.8,10.6,77.0,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 86;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312334/R0000001/pct:12.4,10.2,76.6,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 98;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312335/R0000001/pct:12.8,10.3,76.8,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 99;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312339/R0000001/pct:12.8,10.2,76.6,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 103;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312347/R0000001/pct:14.0,10.6,76.4,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 111;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312351/R0000001/pct:13.6,10.2,76.8,76.5/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 115;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312353/R0000001/pct:15.6,10.2,76.4,76.8/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 117;
UPDATE ukiyoe_spot SET image_url = 'https://dl.ndl.go.jp/api/iiif/1312354/R0000001/pct:13.2,9.8,76.2,76.7/600,/0/default.jpg' WHERE series = 'EDO100' AND series_no = 118;