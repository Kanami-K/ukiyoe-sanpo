-- =========================================================
-- V5：読み仮名・説明・季節・年代の列を足す
-- ・読み仮名、説明、季節は、ここで20枚分を入れる
--   （説明は英語版ウィキペディアの一覧などで内容を確かめて書いたもの）
-- ・季節は名所江戸百景の分け方：春 1〜42、夏 43〜72、秋 73〜98、冬 99〜118
-- ・年代（published_era、published_year）は、起動時に国会図書館の API から取って入れる
-- ※ 一度動かしたら、このファイルは書き換えない
-- =========================================================

ALTER TABLE ukiyoe_spot ADD COLUMN name_kana VARCHAR(100);
ALTER TABLE ukiyoe_spot ADD COLUMN description VARCHAR(500);
-- 季節は SPRING / SUMMER / AUTUMN / WINTER の記号で入れる（画面では「春」などに読みかえる）
ALTER TABLE ukiyoe_spot ADD COLUMN season VARCHAR(10);
-- 和暦（例：安政４）と西暦（例：1857）
ALTER TABLE ukiyoe_spot ADD COLUMN published_era VARCHAR(30);
ALTER TABLE ukiyoe_spot ADD COLUMN published_year INT;

-- ===== 季節（番号の範囲で決まる） =====
UPDATE ukiyoe_spot SET season = 'SPRING' WHERE series = 'EDO100' AND series_no BETWEEN 1 AND 42;
UPDATE ukiyoe_spot SET season = 'SUMMER' WHERE series = 'EDO100' AND series_no BETWEEN 43 AND 72;
UPDATE ukiyoe_spot SET season = 'AUTUMN' WHERE series = 'EDO100' AND series_no BETWEEN 73 AND 98;
UPDATE ukiyoe_spot SET season = 'WINTER' WHERE series = 'EDO100' AND series_no BETWEEN 99 AND 118;

-- ===== 読み仮名と説明 =====
UPDATE ukiyoe_spot SET name_kana = 'にほんばしゆきばれ',
    description = '雪がやんで晴れた朝の日本橋を、上から見下ろした絵です。日本橋のほかに、奥の江戸城と富士山も描かれています。'
    WHERE series = 'EDO100' AND series_no = 1;
UPDATE ukiyoe_spot SET name_kana = 'かんだみょうじんあけぼののけい',
    description = '夜明けの神田明神（神田神社）を描いた絵です。神社のお祭りに合わせて作られた、おみやげの絵だったと考えられています。'
    WHERE series = 'EDO100' AND series_no = 10;
UPDATE ukiyoe_spot SET name_kana = 'うえのきよみずどうしのばずのいけ',
    description = '上野の寛永寺にある清水堂と「月の松」、そして不忍池を描いた絵です。月の松は、枝が輪のように曲がった松です。'
    WHERE series = 'EDO100' AND series_no = 11;
UPDATE ukiyoe_spot SET name_kana = 'しながわごてんやま',
    description = '桜の名所だった品川の御殿山を描いた絵です。山肌が削られているのは、1853年にペリーが来たあと、海に台場（砲台）を作る土を取ったためです。'
    WHERE series = 'EDO100' AND series_no = 28;
UPDATE ukiyoe_spot SET name_kana = 'かめいどうめやしき',
    description = '亀戸の梅園を、手前の梅の枝ごしに見た絵です。ゴッホがこの絵を写して油絵を描いたことでも知られています。'
    WHERE series = 'EDO100' AND series_no = 30;
UPDATE ukiyoe_spot SET name_kana = 'しょうへいばしせいどうかんだがわ',
    description = '神田川にかかる昌平橋と、昌平坂、湯島聖堂の塀を描いた絵です。左の坂は、実際より大きく描かれています。'
    WHERE series = 'EDO100' AND series_no = 47;
UPDATE ukiyoe_spot SET name_kana = 'すいどうばしするがだい',
    description = '駿河台から神田川と水道橋を見た絵で、遠くに江戸城と富士山があります。大きなこいのぼりが泳いでいて、端午の節句のころの景色だと分かります。'
    WHERE series = 'EDO100' AND series_no = 48;
UPDATE ukiyoe_spot SET name_kana = 'おおはしあたけのゆうだち',
    description = '隅田川にかかる新大橋を、急な夕立の中で人々が渡っていく場面です。広重の作品の中でもいちばん有名と言われる1枚で、ゴッホもこの絵を写しています。'
    WHERE series = 'EDO100' AND series_no = 58;
UPDATE ukiyoe_spot SET name_kana = 'こまかたどうあづまばし',
    description = '隅田川のほとりの駒形堂と、吾妻橋を描いた絵です。空を飛ぶほととぎすと駒形堂は、江戸時代の恋の歌にちなんでいます。'
    WHERE series = 'EDO100' AND series_no = 62;
UPDATE ukiyoe_spot SET name_kana = 'ほりきりのはなしょうぶ',
    description = '花菖蒲の名所だった堀切の菖蒲園を、手前に花を大きく置いて描いた絵です。ヨーロッパのアール・ヌーヴォーにも影響を与えたと言われています。'
    WHERE series = 'EDO100' AND series_no = 64;
UPDATE ukiyoe_spot SET name_kana = 'かめいどてんじんけいだい',
    description = '亀戸天神の太鼓橋と庭を描いた絵です。藤の花が咲いていて、夏の景色だと分かります。'
    WHERE series = 'EDO100' AND series_no = 65;
UPDATE ukiyoe_spot SET name_kana = 'しばしんめいぞうじょうじ',
    description = '芝神明（今の芝大神宮）と増上寺のあたりを描いた絵です。国会図書館の資料では、「江戸百景余興」という題で登録されています。'
    WHERE series = 'EDO100' AND series_no = 79;
UPDATE ukiyoe_spot SET name_kana = 'よつやないとうしんじゅく',
    description = '甲州街道の最初の宿場だった内藤新宿を描いた絵です。手前に大きく描いた馬ふんが、当時「品がない」と言われました。'
    WHERE series = 'EDO100' AND series_no = 86;
UPDATE ukiyoe_spot SET name_kana = 'りょうごくはなび',
    description = '夜の隅田川と両国橋の上に、花火が上がる場面です。川には花火見物の船が浮かんでいます。'
    WHERE series = 'EDO100' AND series_no = 98;
UPDATE ukiyoe_spot SET name_kana = 'あさくさきんりゅうざん',
    description = '雪の浅草寺を、雷門の内側から見た絵です。奥に宝蔵門と五重塔が見えます。1855年の地震で傷んだ五重塔が直ったことを記念した絵と考えられています。'
    WHERE series = 'EDO100' AND series_no = 99;
UPDATE ukiyoe_spot SET name_kana = 'せんじゅのおおはし',
    description = '荒川（今の隅田川）にかかる千住大橋を描いた絵です。シリーズの中で、最初に出版の許可が出た5枚のうちの1枚です。'
    WHERE series = 'EDO100' AND series_no = 103;
UPDATE ukiyoe_spot SET name_kana = 'めぐろたいこばしゆうひのおか',
    description = '目黒川にかかる石の太鼓橋を、雪の日に描いた絵です。目黒不動の仏像が公開される時期に合わせて、目黒の絵4枚がまとめて出されました。'
    WHERE series = 'EDO100' AND series_no = 111;
UPDATE ukiyoe_spot SET name_kana = 'たかたのばば',
    description = '武士が馬や弓の稽古をした、高田の馬場を描いた絵です。手前では、弓を引く人が大きく描かれています。'
    WHERE series = 'EDO100' AND series_no = 115;
UPDATE ukiyoe_spot SET name_kana = 'ゆしまてんじんさかうえちょうぼう',
    description = '湯島天神の坂の上から見下ろした景色です。下に不忍池が、奥に寛永寺のある上野の山が見えます。'
    WHERE series = 'EDO100' AND series_no = 117;
UPDATE ukiyoe_spot SET name_kana = 'おうじしょうぞくえのきおおみそかのきつねび',
    description = '大晦日の夜、王子の大きなえのきの木の下に、狐たちが集まる場面です。狐はここで装束を整えてから、王子稲荷へお参りしたという言い伝えがあります。'
    WHERE series = 'EDO100' AND series_no = 118;