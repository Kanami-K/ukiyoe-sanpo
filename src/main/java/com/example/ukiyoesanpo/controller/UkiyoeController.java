package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import com.example.ukiyoesanpo.entity.UkiyoeVisit;
import com.example.ukiyoesanpo.form.VisitForm;
import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import com.example.ukiyoesanpo.repository.UkiyoeVisitRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * 浮世絵の名所のページを担当するコントローラー。
 */
@Controller
public class UkiyoeController {

    private final UkiyoeSpotRepository ukiyoeSpotRepository;
    private final UkiyoeVisitRepository ukiyoeVisitRepository;

    public UkiyoeController(UkiyoeSpotRepository ukiyoeSpotRepository,
                            UkiyoeVisitRepository ukiyoeVisitRepository) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
        this.ukiyoeVisitRepository = ukiyoeVisitRepository;
    }

    /**
     * GET /ukiyoe  浮世絵の名所の一覧ページ
     * 名所を全部取ってきて、"spots" という名前で画面に渡す。
     */
    @GetMapping("/ukiyoe")
    public String list(Model model) {
        model.addAttribute("spots", ukiyoeSpotRepository.findAllByOrderBySeriesAscSeriesNoAsc());
        return "ukiyoe/list"; // templates/ukiyoe/list.html を表示する
    }

    /**
     * GET /ukiyoe/{id}  詳しいページ
     *
     * {id} の部分（例：/ukiyoe/3 なら 3）を、@PathVariable で受け取る。
     * Flask でいう @app.route("/ukiyoe/<int:id>") と同じ。
     */
    @GetMapping("/ukiyoe/{id}")
    public String detail(@PathVariable Long id, Model model) {
        UkiyoeSpot spot = findSpot(id);

        // わたしの写真とメモ（まだ登録していなければ null）
        UkiyoeVisit visit = ukiyoeVisitRepository.findByUkiyoeSpotId(id).orElse(null);

        model.addAttribute("spot", spot);
        model.addAttribute("visit", visit);
        return "ukiyoe/detail"; // templates/ukiyoe/detail.html を表示する
    }

    /**
     * GET /ukiyoe/{id}/edit  写真とメモの登録画面
     * すでに登録してあれば、その内容を入力欄に入れておく。
     */
    @GetMapping("/ukiyoe/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        UkiyoeSpot spot = findSpot(id);

        VisitForm form = new VisitForm();
        ukiyoeVisitRepository.findByUkiyoeSpotId(id).ifPresent(visit -> {
            form.setMemo(visit.getMemo());
            form.setVisitedOn(visit.getVisitedOn());
        });

        model.addAttribute("spot", spot);
        model.addAttribute("visitForm", form);
        model.addAttribute("today", LocalDate.now().toString());
        return "ukiyoe/edit";
    }

    /**
     * POST /ukiyoe/{id}/edit  写真とメモを保存する
     *
     * @Valid を付けると、VisitForm に書いたルールで入力チェックが行われ、
     * 結果が BindingResult に入る（BindingResult は @Valid のすぐ後ろに書く決まり）。
     */
    @PostMapping("/ukiyoe/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("visitForm") VisitForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        UkiyoeSpot spot = findSpot(id);

        // 入力にまちがいがあるときは、保存せずに同じ画面に戻す（入力した内容は残る）
        if (bindingResult.hasErrors()) {
            model.addAttribute("spot", spot);
            model.addAttribute("today", LocalDate.now().toString());
            return "ukiyoe/edit";
        }

        // まだ登録していなければ新しく作り、登録してあればそれを書きかえる
        UkiyoeVisit visit = ukiyoeVisitRepository.findByUkiyoeSpotId(id)
                .orElseGet(() -> new UkiyoeVisit(id));
        visit.updateMemo(blankToNull(form.getMemo()), form.getVisitedOn());
        ukiyoeVisitRepository.save(visit);

        // 保存したあとは、詳しいページに移る（再読み込みで二重に保存されないように）
        // addFlashAttribute は、移った先の画面で1回だけ表示されるメッセージ
        redirectAttributes.addFlashAttribute("message", "メモを保存しました。");
        return "redirect:/ukiyoe/" + id;
    }

    /**
     * 番号で名所を1件探す。見つからなければ「404 ページが見つかりません」にする
     * （日本語のエラー画面は、あとで作る）
     */
    private UkiyoeSpot findSpot(Long id) {
        return ukiyoeSpotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "名所が見つかりません"));
    }

    /**
     * 空白だけの文字は null にする（何も書いていないメモを「空」として保存するため）
     */
    private String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text;
    }
}