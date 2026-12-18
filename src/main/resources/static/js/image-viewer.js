// =========================================================
// 詳しいページ：浮世絵と写真を、ページの上に大きく重ねて表示する
// ・.compare-link（絵と写真のリンク）をクリックすると、<dialog> に大きい画像を入れて表示する
// ・ダイアログの中で絵をクリックするたびに、「画面に収める」と「拡大（元の大きさ）」が切りかわる
//   （拡大のときは、スクロールして細かいところまで見られる）
// ・閉じ方：右上の×ボタン／Esc キー（dialog のしくみで自動）／絵のまわりの暗いところをクリック
// ・JavaScript が動かないときは、リンクのとおり新しいタブで開く
// =========================================================

document.addEventListener("DOMContentLoaded", () => {
    const viewer = document.getElementById("image-viewer");

    // ダイアログが無いページや、dialog に対応していない古いブラウザでは何もしない
    // （そのときは、リンクのとおり新しいタブで開く）
    if (!viewer || typeof viewer.showModal !== "function") {
        return;
    }

    const viewerImage = viewer.querySelector(".viewer-image");
    const closeButton = viewer.querySelector(".viewer-close");

    // 絵と写真のリンクを押したとき
    document.querySelectorAll(".compare-link").forEach(link => {
        link.addEventListener("click", event => {
            // 新しいタブで開くのをやめて、代わりにダイアログで表示する
            event.preventDefault();

            // 開くときは、いつも「画面に収める」大きさから始める
            viewer.classList.remove("is-zoomed");

            // リンク先（大きい画像の URL）を、ダイアログの画像に入れる
            viewerImage.src = link.href;
            // 画像の説明文（alt）も、小さい画像のものを使う
            const smallImage = link.querySelector("img");
            viewerImage.alt = smallImage ? smallImage.alt : "";

            // ページの上に重ねて表示する（後ろのページは操作できなくなる）
            viewer.showModal();
            // キーボードでもすぐ閉じられるように、×ボタンを選んだ状態にする
            closeButton.focus();
        });
    });

    // ダイアログの中の絵をクリックしたら、「画面に収める」⇔「拡大」を切りかえる
    // classList.toggle は、class が無ければ付け、あれば外す
    viewerImage.addEventListener("click", () => {
        viewer.classList.toggle("is-zoomed");
        // 拡大したときは、いちばん上から見られるようにする
        viewer.scrollTop = 0;
    });

    // ×ボタンを押したら閉じる
    closeButton.addEventListener("click", () => {
        viewer.close();
    });

    // 絵のまわりの暗いところ（ダイアログそのもの）を押したら閉じる
    // 絵や×ボタンを押したときは、event.target がそれらになるので閉じない
    viewer.addEventListener("click", event => {
        if (event.target === viewer) {
            viewer.close();
        }
    });

    // 閉じたら、拡大を元に戻して、画像を空にしておく
    // （次に開いたとき、前の画像が一瞬見えないように）
    viewer.addEventListener("close", () => {
        viewer.classList.remove("is-zoomed");
        viewerImage.removeAttribute("src");
    });
});