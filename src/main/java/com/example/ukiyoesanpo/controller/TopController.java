package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * トップ画面（地図と一覧）を担当するコントローラー。
 */
@Controller
public class TopController {

    private final UkiyoeSpotRepository ukiyoeSpotRepository;

    /** Spring が UkiyoeSpotRepository を自動で渡してくれる（コンストラクタ・インジェクション） */
    public TopController(UkiyoeSpotRepository ukiyoeSpotRepository) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
    }

    /**
     * 「/」にアクセスされたときの処理。
     * 浮世絵の名所を全部取ってきて、"spots" という名前で画面（index.html）に渡す。
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("spots", ukiyoeSpotRepository.findAllByOrderBySeriesAscSeriesNoAsc());
        return "index"; // templates/index.html を表示する
    }
}