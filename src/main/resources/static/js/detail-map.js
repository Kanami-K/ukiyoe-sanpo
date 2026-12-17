// =========================================================
// 詳しいページの「場所」の小さな地図
// ・HTML の data-lat / data-lng / data-name を読んで、ピンを1本立てる
// =========================================================

document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("detail-map");

    // 地図の場所が無い、または Leaflet が読み込めなかったときは何もしない
    // （そのときは、場所の名前の文がそのまま見える）
    if (!mapElement || typeof L === "undefined") {
        return;
    }

    // data- の属性から値を取り出す（文字なので、数値に直す）
    const lat = Number(mapElement.dataset.lat);
    const lng = Number(mapElement.dataset.lng);
    const name = mapElement.dataset.name;

    mapElement.textContent = "";

    // その場所を真ん中に、少し拡大して表示する（ズーム16 ≒ 町の一角が見える大きさ）
    const map = L.map(mapElement).setView([lat, lng], 16);

    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    // トップと同じ形のピン
    const ukiyoeIcon = L.divIcon({
        className: "pin pin-ukiyoe",
        iconSize: [34, 34],
        iconAnchor: [17, 17]
    });

    L.marker([lat, lng], { icon: ukiyoeIcon, title: name }).addTo(map);
});