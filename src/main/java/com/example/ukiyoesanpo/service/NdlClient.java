package com.example.ukiyoesanpo.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * 国立国会図書館デジタルコレクションの IIIF API に問い合わせる係。
 *
 * ・API キーは不要。だれでも無料で使える。
 * ・資料番号を渡すと、資料の情報（マニフェスト）が JSON で返ってくる。
 *   例：https://dl.ndl.go.jp/api/iiif/1312347/manifest.json
 * ・その中から「パブリックドメインかどうか」「画像の住所」「年代」を読み取る。
 * ・Flask でいう requests.get(url).json() にあたる処理を、RestClient で行う。
 */
@Component
public class NdlClient {

    /** 国会図書館の IIIF API の住所 */
    private static final String API_BASE = "https://dl.ndl.go.jp/api/iiif";

    /**
     * 画像の切り取る範囲と大きさ（IIIF の決まった書き方）。
     * ・pct:12,10,79,77 … 左から12%、上から10%の位置から、幅79%・高さ77%を切り取る
     *   （撮影のときに写っている色見本・目盛り・黒い帯を取りのぞくため）
     * ・600, … 幅600px（高さは比率に合わせて自動で決まる）
     * ・0 … 回転しない
     */
    private static final String IMAGE_PATH = "/pct:12,10,79,77/600,/0/default.jpg";

    /**
     * API から取り出した情報をまとめる入れ物。
     *
     * @param imageUrl      画像の URL
     * @param publishedEra  和暦の年代（例：安政４）。無いときは null
     * @param publishedYear 西暦の年（例：1857）。無いときは null
     */
    public record NdlArtwork(String imageUrl, String publishedEra, Integer publishedYear) {
    }

    private final RestClient restClient;

    public NdlClient() {
        // つながらないときに、いつまでも待ち続けないように時間の上限を決める
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))          // つなぐまで最大5秒
                .followRedirects(HttpClient.Redirect.NORMAL)    // 住所が移っていたら、移った先へ行く
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10)); // 返事を待つのは最大10秒

        this.restClient = RestClient.builder()
                .baseUrl(API_BASE)
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * 資料番号から、画像の URL と年代を取ってくる。
     * パブリックドメイン（PDM）でない資料や、画像が無い資料のときは、空（Optional.empty()）を返す。
     *
     * @param pid 国会図書館の資料番号
     * @return 画像の URL と年代（取れなかったときは空）
     */
    public Optional<NdlArtwork> findArtwork(Long pid) {
        // 例：GET https://dl.ndl.go.jp/api/iiif/1312347/manifest.json
        Manifest manifest = restClient.get()
                .uri("/{pid}/manifest.json", pid)
                .retrieve()
                .body(Manifest.class);

        if (manifest == null) {
            return Optional.empty();
        }

        // "Access Restrictions" が "PDM"（パブリックドメイン）のものだけ使う
        if (!"PDM".equalsIgnoreCase(findMetadata(manifest, "Access Restrictions"))) {
            return Optional.empty();
        }

        String imageUrl = findImageUrl(manifest);
        if (imageUrl == null) {
            return Optional.empty();
        }

        // 年代："Publication Date" に和暦（例：安政４）、
        // "Publication Date (W3CDTF fortmat)" に西暦（例：1857）が入っている
        // （fortmat は国会図書館の JSON のつづりのまま。format のまちがいだが、合わせないと見つからない）
        String publishedEra = findMetadata(manifest, "Publication Date");
        Integer publishedYear = parseYear(findMetadata(manifest, "Publication Date (W3CDTF fortmat)"));

        return Optional.of(new NdlArtwork(imageUrl, publishedEra, publishedYear));
    }

    /**
     * sequences → 1つ目の canvases → 1つ目の images → resource → service → @id の順にたどって、
     * 画像の URL を作る（@id の例：https://dl.ndl.go.jp/api/iiif/1312347/R0000001）。
     * 思っていた形の JSON でなかったときは null を返す。
     */
    private String findImageUrl(Manifest manifest) {
        try {
            String serviceId = manifest.sequences().get(0)
                    .canvases().get(0)
                    .images().get(0)
                    .resource()
                    .service()
                    .id();
            return (serviceId == null) ? null : serviceId + IMAGE_PATH;
        } catch (NullPointerException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    /**
     * metadata の中から、label がぴったり同じものを探して、その value を返す。
     * 見つからないときは null。
     */
    private String findMetadata(Manifest manifest, String label) {
        if (manifest.metadata() == null) {
            return null;
        }
        for (Metadata item : manifest.metadata()) {
            if (label.equals(item.label())) {
                return item.value();
            }
        }
        return null;
    }

    /**
     * "1857" のような文字から、年の数字を取り出す。先頭の4文字が数字でなければ null。
     */
    private Integer parseYear(String value) {
        if (value == null || value.length() < 4) {
            return null;
        }
        String first4 = value.substring(0, 4);
        if (!first4.chars().allMatch(Character::isDigit)) {
            return null;
        }
        return Integer.valueOf(first4);
    }

    // ===== API から返ってくる JSON の形（使う項目だけ） =====
    // @JsonIgnoreProperties(ignoreUnknown = true) で、使わない項目があっても無視する
    // "@id" のように Java の名前に使えない記号を含む項目は、@JsonProperty で名前を合わせる

    /** マニフェスト全体 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Manifest(String label, List<Metadata> metadata, List<Sequence> sequences) {
    }

    /** 資料の情報 1件（例：label="Access Restrictions", value="PDM"） */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Metadata(String label, String value) {
    }

    /** ページのまとまり */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Sequence(List<Canvas> canvases) {
    }

    /** 1ページ（浮世絵は1枚なので、1ページだけ） */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Canvas(List<Image> images) {
    }

    /** ページに貼られている画像 */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Image(Resource resource) {
    }

    /** 画像のもと */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Resource(Service service) {
    }

    /** 画像の住所（大きさを指定して取り出せる） */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Service(@JsonProperty("@id") String id) {
    }
}