// =========================================================
// 詳しいページの「場所」の小さな地図
// ・HTML の data-lat / data-lng / data-name を読んで、ピンを1本立てる
// ・data-type="discovery" のときは、わたしの発見のピン（緑のひし形）にする
//   （書いていないときは、浮世絵の名所のピン（丸いむらさき））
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
    const isDiscovery = mapElement.dataset.type === "discovery";

    mapElement.textContent = "";

    // その場所を真ん中に、少し拡大して表示する（ズーム16 ≒ 町の一角が見える大きさ）
    const map = L.map(mapElement).setView([lat, lng], 16);

    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    // ピンの形を決める（わたしの発見：緑のひし形／浮世絵の名所：丸いむらさき）
    const icon = isDiscovery
        ? L.divIcon({ className: "pin pin-discovery", iconSize: [30, 30], iconAnchor: [15, 15] })
        : L.divIcon({ className: "pin pin-ukiyoe", iconSize: [34, 34], iconAnchor: [17, 17] });

    L.marker([lat, lng], { icon: icon, title: name }).addTo(map);
});