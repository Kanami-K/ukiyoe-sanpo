package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.entity.Discovery;
import com.example.ukiyoesanpo.form.DiscoveryForm;
import com.example.ukiyoesanpo.repository.DiscoveryRepository;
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
 * わたしの発見（史跡）のページを担当するコントローラー。
 */
@Controller
public class DiscoveryController {

    private final DiscoveryRepository discoveryRepository;

    public DiscoveryController(DiscoveryRepository discoveryRepository) {
        this.discoveryRepository = discoveryRepository;
    }

    /**
     * GET /discoveries/new  史跡の登録画面
     */
    @GetMapping("/discoveries/new")
    public String newForm(Model model) {
        model.addAttribute("discoveryForm", new DiscoveryForm());
        return showForm(model);
    }

    /**
     * POST /discoveries  史跡を保存する
     * 入力にまちがいがあるときは、保存せずに同じ画面に戻す（入力した内容は残る）。
     */
    @PostMapping("/discoveries")
    public String create(@Valid @ModelAttribute("discoveryForm") DiscoveryForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showForm(model);
        }

        Discovery discovery = new Discovery(
                form.getName().strip(),          // 前後の空白は取りのぞく
                form.getLatitude(),
                form.getLongitude(),
                blankToNull(form.getSignText()),
                blankToNull(form.getMemo()),
                form.getFoundOn()
        );
        Discovery saved = discoveryRepository.save(discovery);

        // 保存したあとは、詳しいページに移る（再読み込みで二重に保存されないように）
        redirectAttributes.addFlashAttribute("message", "史跡を登録しました。");
        return "redirect:/discoveries/" + saved.getId();
    }

    /**
     * GET /discoveries/{id}  史跡の詳しいページ
     */
    @GetMapping("/discoveries/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Discovery discovery = discoveryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "史跡が見つかりません"));
        model.addAttribute("discovery", discovery);
        return "discoveries/detail"; // templates/discoveries/detail.html を表示する
    }

    /**
     * 登録画面を表示するときに、毎回必要なものを画面に渡す。
     */
    private String showForm(Model model) {
        // 発見日の入力欄で、未来の日付を選べないようにするため
        model.addAttribute("today", LocalDate.now().toString());
        return "discoveries/new"; // templates/discoveries/new.html を表示する
    }

    /**
     * 空白だけの文字は null にする
     */
    private String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text;
    }
}