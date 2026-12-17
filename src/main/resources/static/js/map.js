// =========================================================
// トップ画面の地図
// ・Leaflet（地図のライブラリ）で、今の地図を表示する
// ・/api/spots から名所のデータを受け取って、ピンを立てる
// ・ピンを立て終わったら、ピンが全部ちょうど入る大きさに合わせる
// =========================================================

// ページの HTML を読み終わってから動かす
document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("map");

    // 地図の場所が無いページや、Leaflet が読み込めなかったときは何もしない
    // （そのときは、地図の場所の「一覧から選んでください」の文がそのまま見える）
    if (!mapElement || typeof L === "undefined") {
        return;
    }

    // 地図の中に書いてある「読み込み中」の文を消して、地図を作る
    mapElement.textContent = "";

    // まずは東京の真ん中あたりを表示しておく（データが届いたら、ピンに合わせて動かす）
    const map = L.map(mapElement).setView([35.70, 139.77], 12);

    // OpenStreetMap の地図の絵を読み込む。右下の出典表示は必ず入れるルール
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    // 浮世絵の名所のピン（丸いむらさきの形）。形は CSS の .pin-ukiyoe で決める
    const ukiyoeIcon = L.divIcon({
        className: "pin pin-ukiyoe",
        iconSize: [34, 34],
        iconAnchor: [17, 17],   // ピンの真ん中を、その場所に合わせる
        popupAnchor: [0, -18]   // 吹き出しは、ピンの少し上に出す
    });

    // 吹き出しの中身を作る。
    // 名前などは textContent で入れる（HTML として解釈されないので安全）
    function buildPopup(spot) {
        const box = document.createElement("div");
        box.className = "popup";

        const name = document.createElement("p");
        name.className = "popup-name";
        name.textContent = spot.name;
        box.append(name);

        // 読み仮名があるときだけ、名前の下に出す
        if (spot.nameKana) {
            const kana = document.createElement("p");
            kana.className = "popup-kana";
            kana.textContent = spot.nameKana;
            box.append(kana);
        }

        const label = document.createElement("p");
        label.className = "popup-label";
        label.textContent = spot.label;

        const place = document.createElement("p");
        place.className = "popup-place";
        place.textContent = spot.placeName;

        const link = document.createElement("a");
        link.className = "popup-link";
        link.href = spot.url;
        link.textContent = "詳しく見る";

        box.append(label, place, link);
        return box;
    }

    // /api/spots からデータをもらって、1件ずつピンを立てる
    fetch("/api/spots")
        .then(response => {
            if (!response.ok) {
                throw new Error("データを読み込めませんでした");
            }
            return response.json();
        })
        .then(spots => {
            // 立てたピンの場所を集めておく箱
            const positions = [];

            spots.forEach(spot => {
                const position = [spot.latitude, spot.longitude];
                positions.push(position);

                L.marker(position, { icon: ukiyoeIcon, title: spot.name })
                    .bindPopup(buildPopup(spot))
                    .addTo(map);
            });

            // ===== ピンが全部入るように地図を合わせる =====
            // ピンが1本以上あるときだけ行う（0本だと範囲を計算できない）
            if (positions.length > 0) {
                map.fitBounds(positions, {
                    padding: [40, 40],  // 地図の端から40pxあけて、ピンが端に切れないようにする
                    maxZoom: 15         // ピンが近すぎても、拡大しすぎないようにする
                });
            }
        })
        .catch(() => {
            // 読み込めなかったときは、地図の上にお知らせを出す（地図自体は残す）
            const notice = document.createElement("p");
            notice.className = "map-notice";
            notice.textContent = "名所のデータを読み込めませんでした。下の一覧からお選びください。";
            mapElement.appendChild(notice);
        });
});