package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.entity.UkiyoeSpot;
import com.example.ukiyoesanpo.entity.UkiyoeVisit;
import com.example.ukiyoesanpo.form.VisitForm;
import com.example.ukiyoesanpo.repository.UkiyoeSpotRepository;
import com.example.ukiyoesanpo.repository.UkiyoeVisitRepository;
import com.example.ukiyoesanpo.service.PhotoStorage;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * 浮世絵の名所のページを担当するコントローラー。
 */
@Controller
public class UkiyoeController {

    private final UkiyoeSpotRepository ukiyoeSpotRepository;
    private final UkiyoeVisitRepository ukiyoeVisitRepository;
    private final PhotoStorage photoStorage;

    public UkiyoeController(UkiyoeSpotRepository ukiyoeSpotRepository,
                            UkiyoeVisitRepository ukiyoeVisitRepository,
                            PhotoStorage photoStorage) {
        this.ukiyoeSpotRepository = ukiyoeSpotRepository;
        this.ukiyoeVisitRepository = ukiyoeVisitRepository;
        this.photoStorage = photoStorage;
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

        model.addAttribute("visitForm", form);
        return showEditForm(id, spot, model);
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
            return showEditForm(id, spot, model);
        }

        // ===== 新しい写真が選ばれていれば、先に保存する =====
        String newPhotoFile = null;
        MultipartFile photo = form.getPhoto();
        if (photo != null && !photo.isEmpty()) {
            try {
                newPhotoFile = photoStorage.save(photo);
            } catch (PhotoStorage.InvalidPhotoException e) {
                bindingResult.rejectValue("photo", "invalid", "JPEGまたはPNGの画像を選択してください。");
                return showEditForm(id, spot, model);
            } catch (IOException e) {
                bindingResult.rejectValue("photo", "failed", "写真を保存できませんでした。もう一度お試しください。");
                return showEditForm(id, spot, model);
            }
        }

        // まだ登録していなければ新しく作り、登録してあればそれを書きかえる
        UkiyoeVisit visit = ukiyoeVisitRepository.findByUkiyoeSpotId(id)
                .orElseGet(() -> new UkiyoeVisit(id));
        String oldPhotoFile = visit.getPhotoFile();

        visit.updateMemo(blankToNull(form.getMemo()), form.getVisitedOn());
        if (newPhotoFile != null) {
            // 新しい写真に入れかえる
            visit.updatePhoto(newPhotoFile);
        } else if (form.isDeletePhoto()) {
            // 「この写真を削除する」にチェックが入っていたら、写真なしにする
            visit.updatePhoto(null);
        }
        ukiyoeVisitRepository.save(visit);

        // 使わなくなった古い写真のファイルを消す（データベースに保存できたあとで消す）
        if (oldPhotoFile != null && !Objects.equals(oldPhotoFile, visit.getPhotoFile())) {
            photoStorage.delete(oldPhotoFile);
        }

        // 保存したあとは、詳しいページに移る（再読み込みで二重に保存されないように）
        // addFlashAttribute は、移った先の画面で1回だけ表示されるメッセージ
        redirectAttributes.addFlashAttribute("message", "写真とメモを保存しました。");
        return "redirect:/ukiyoe/" + id;
    }

    /**
     * 登録画面を表示するときに、毎回必要なものを画面に渡す。
     */
    private String showEditForm(Long id, UkiyoeSpot spot, Model model) {
        model.addAttribute("spot", spot);
        // 今登録されている写真を見せるため
        model.addAttribute("visit", ukiyoeVisitRepository.findByUkiyoeSpotId(id).orElse(null));
        // 訪問日の入力欄で、未来の日付を選べないようにするため
        model.addAttribute("today", LocalDate.now().toString());
        return "ukiyoe/edit";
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