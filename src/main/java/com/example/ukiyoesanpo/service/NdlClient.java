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
 * ・その中から「パブリックドメインかどうか」と「画像の住所」を読み取る。
 * ・Flask でいう requests.get(url).json() にあたる処理を、RestClient で行う。
 */
@Component
public class NdlClient {

    /** 国会図書館の IIIF API の住所 */
    private static final String API_BASE = "https://dl.ndl.go.jp/api/iiif";

    /** 画像の大きさ（幅600px。高さは元の絵の比率に合わせて自動で決まる） */
    private static final String IMAGE_SIZE = "/full/600,/0/default.jpg";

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
     * 資料番号から、画像の URL を作って返す。
     * パブリックドメイン（PDM）でない資料や、画像が無い資料のときは、空（Optional.empty()）を返す。
     *
     * @param pid 国会図書館の資料番号
     * @return 画像の URL（取れなかったときは空）
     */
    public Optional<String> findPublicDomainImageUrl(Long pid) {
        // 例：GET https://dl.ndl.go.jp/api/iiif/1312347/manifest.json
        Manifest manifest = restClient.get()
                .uri("/{pid}/manifest.json", pid)
                .retrieve()
                .body(Manifest.class);

        if (manifest == null || !isPublicDomain(manifest)) {
            return Optional.empty();
        }

        // sequences → 1つ目の canvases → 1つ目の images → resource → service → @id の順にたどる
        // （@id の例：https://dl.ndl.go.jp/api/iiif/1312347/R0000001）
        try {
            String serviceId = manifest.sequences().get(0)
                    .canvases().get(0)
                    .images().get(0)
                    .resource()
                    .service()
                    .id();
            if (serviceId == null) {
                return Optional.empty();
            }
            return Optional.of(serviceId + IMAGE_SIZE);
        } catch (NullPointerException | IndexOutOfBoundsException e) {
            // 思っていた形の JSON でなかったとき
            return Optional.empty();
        }
    }

    /**
     * metadata の中の "Access Restrictions" が "PDM"（パブリックドメイン）かどうかを調べる。
     */
    private boolean isPublicDomain(Manifest manifest) {
        if (manifest.metadata() == null) {
            return false;
        }
        for (Metadata item : manifest.metadata()) {
            if ("Access Restrictions".equals(item.label())) {
                return "PDM".equalsIgnoreCase(item.value());
            }
        }
        return false;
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