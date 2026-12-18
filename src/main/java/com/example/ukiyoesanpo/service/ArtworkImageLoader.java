package com.example.ukiyoesanpo.service;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * アプリが起動したときに1回だけ動いて、浮世絵の画像の URL と年代を取ってくる係。
 *
 * ・ApplicationRunner を実装したクラスは、起動が終わった直後に run() が呼ばれる。
 * ・画像の URL か年代がまだ無くて、国会図書館の資料番号がある名所だけ、API に問い合わせる。
 *   （両方そろったら、次の起動からは問い合わせない）
 * ・画像の URL がすでに入っているときは、それを残す
 *   （マイグレーションで絵ごとに切り取る範囲を決めた URL を、上書きしないため）
 * ・つながらなくても、アプリは止めない（画像は「準備中」のまま表示される）。
 */
@Component
public class ArtworkImageLoader implements ApplicationRunner {

    /** ログ（下の実行ウィンドウに出る文）を書くための道具 */
    private static final Logger log = LoggerFactory.getLogger(ArtworkImageLoader.class);

    /** 画像の出典として表示する文 */
    private static final String NDL_CREDIT = "国立国会図書館デジタルコレクション";

    private final UkiyoeSpotRepository ukiyoeSpotRepository;
    private final NdlClient ndlClient;

    /** application.properties の app.image.fetch-on-startup（false にすると、この処理をしない） */
    private final boolean fetchOnStartup;

    public ArtworkImageLoader(UkiyoeSpotRepository ukiyoeSpotRepository,
                              NdlClient ndlClient,
                              @Value("${app.image.fetch-on-startup:true}") boolean fetchOnStartup) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
        this.ndlClient = ndlClient;
        this.fetchOnStartup = fetchOnStartup;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!fetchOnStartup) {
            log.info("【浮世絵の画像】設定でオフになっているので、取りに行きません");
            return;
        }

        int saved = 0;   // 取れた数
        int failed = 0;  // 取れなかった数

        for (UkiyoeSpot spot : ukiyoeSpotRepository.findAllByOrderBySeriesAscSeriesNoAsc()) {
            // 国会図書館の資料番号が無い名所は飛ばす
            if (spot.getNdlPid() == null) {
                continue;
            }
            // 画像と年代がどちらもそろっている名所も飛ばす（もう取ってある）
            if (spot.getImageUrl() != null && spot.getPublishedYear() != null) {
                continue;
            }

            try {
                Optional<NdlClient.NdlArtwork> artwork = ndlClient.findArtwork(spot.getNdlPid());
                if (artwork.isPresent()) {
                    NdlClient.NdlArtwork found = artwork.get();

                    // 画像の URL がすでにあれば、それを残す（無いときだけ API の URL を使う）
                    String imageUrl = (spot.getImageUrl() != null) ? spot.getImageUrl() : found.imageUrl();

                    spot.updateFromNdl(imageUrl, NDL_CREDIT, found.publishedEra(), found.publishedYear());
                    ukiyoeSpotRepository.save(spot);
                    saved++;
                    log.info("【浮世絵の画像】取れました：{}（国会図書館 {}）年代：{}",
                            spot.getName(), spot.getNdlPid(), spot.getPublishedLabel());
                } else {
                    failed++;
                    log.warn("【浮世絵の画像】パブリックドメインの画像がありません：{}（国会図書館 {}）",
                            spot.getName(), spot.getNdlPid());
                }
            } catch (Exception e) {
                // ネットにつながらない、API が答えない など。アプリは止めずに次へ進む
                failed++;
                log.warn("【浮世絵の画像】取りに行けませんでした：{}（国会図書館 {}）理由：{}",
                        spot.getName(), spot.getNdlPid(), e.getMessage());
            }
        }

        log.info("【浮世絵の画像】おわり：取れた {} 件／取れなかった {} 件", saved, failed);
    }
}