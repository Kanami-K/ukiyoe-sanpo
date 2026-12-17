package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * 浮世絵の名所のページを担当するコントローラー。
 */
@Controller
public class UkiyoeController {

    private final UkiyoeSpotRepository ukiyoeSpotRepository;

    public UkiyoeController(UkiyoeSpotRepository ukiyoeSpotRepository) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
    }

    /**
     * GET /ukiyoe/{id}  詳しいページ
     *
     * {id} の部分（例：/ukiyoe/3 なら 3）を、@PathVariable で受け取る。
     * Flask でいう @app.route("/ukiyoe/<int:id>") と同じ。
     */
    @GetMapping("/ukiyoe/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // 番号で1件探す。見つからなければ「404 ページが見つかりません」にする
        // （日本語のエラー画面は、あとで作る）
        UkiyoeSpot spot = ukiyoeSpotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "名所が見つかりません"));

        model.addAttribute("spot", spot);
        return "ukiyoe/detail"; // templates/ukiyoe/detail.html を表示する
    }
}