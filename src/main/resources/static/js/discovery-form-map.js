// =========================================================
// 史跡の登録画面の地図
// ・地図をクリックすると、その場所に緑のひし形のピンを立てて、
//   緯度・経度の入力欄に数字を入れる
// ・入力欄にすでに数字が入っているとき（入力のまちがいで画面に戻ってきたときなど）は、
//   その場所にピンを立てておく
// ・緯度・経度の入力欄を手で書きかえたときも、ピンを動かす
// =========================================================

document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("pick-map");
    const latInput = document.getElementById("latitude");
    const lngInput = document.getElementById("longitude");

    // 地図の場所や入力欄が無い、または Leaflet が読み込めなかったときは何もしない
    // （そのときは、緯度・経度を手で入力してもらう）
    if (!mapElement || !latInput || !lngInput || typeof L === "undefined") {
        return;
    }

    mapElement.textContent = "";

    // 最初は東京駅のあたりを表示する
    const map = L.map(mapElement).setView([35.681, 139.767], 13);

    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 18,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    // わたしの発見のピン（緑のひし形）。形は CSS の .pin-discovery で決める
    const discoveryIcon = L.divIcon({
        className: "pin pin-discovery",
        iconSize: [30, 30],
        iconAnchor: [15, 15]
    });

    // 立てたピン（まだ立てていないときは null）
    let marker = null;

    // 指定した場所にピンを立てる（すでにあれば動かす）
    function placeMarker(lat, lng) {
        if (marker) {
            marker.setLatLng([lat, lng]);
        } else {
            marker = L.marker([lat, lng], { icon: discoveryIcon }).addTo(map);
        }
    }

    // 入力欄にすでに数字が入っていれば、その場所にピンを立てて、地図の真ん中にする
    const startLat = parseFloat(latInput.value);
    const startLng = parseFloat(lngInput.value);
    if (!Number.isNaN(startLat) && !Number.isNaN(startLng)) {
        placeMarker(startLat, startLng);
        map.setView([startLat, startLng], 16);
    }

    // 地図をクリックしたら、ピンを立てて、緯度・経度の欄に数字を入れる
    map.on("click", event => {
        const lat = event.latlng.lat;
        const lng = event.latlng.lng;
        placeMarker(lat, lng);
        // 小数点以下6けた（だいたい10cm単位）にそろえる
        latInput.value = lat.toFixed(6);
        lngInput.value = lng.toFixed(6);
    });

    // 緯度・経度の欄を手で書きかえたら、ピンを動かす
    function onInputChange() {
        const lat = parseFloat(latInput.value);
        const lng = parseFloat(lngInput.value);
        if (!Number.isNaN(lat) && !Number.isNaN(lng)) {
            placeMarker(lat, lng);
            map.panTo([lat, lng]);
        }
    }
    latInput.addEventListener("change", onInputChange);
    lngInput.addEventListener("change", onInputChange);
});