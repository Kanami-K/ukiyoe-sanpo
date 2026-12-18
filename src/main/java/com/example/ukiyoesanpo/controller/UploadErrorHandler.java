package com.example.ukiyoesanpo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;

/**
 * 写真が大きすぎたときの処理。
 *
 * 10MB を超える写真は、コントローラーに届く前にエラーになる。
 * @ControllerAdvice を付けたクラスに @ExceptionHandler を書くと、
 * アプリのどこで起きたエラーでも、ここで受け止められる。
 */
@ControllerAdvice
public class UploadErrorHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage",
                "写真のサイズが大きすぎます。10MB以内の写真を選択してください。");

        // 送ってきた画面（登録画面）に戻す。
        // Referer（どの画面から来たか）の場所が「/ukiyoe/数字/edit」のときだけ使い、それ以外はトップに戻す
        // （ほかのサイトの住所に飛ばされないようにするため）
        String backTo = "/";
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getPath();
                if (path != null && path.matches("^/ukiyoe/\\d+/edit$")) {
                    backTo = path;
                }
            } catch (IllegalArgumentException ignored) {
                // 住所の形がおかしいときは、トップに戻す
            }
        }
        return "redirect:" + backTo;
    }
}