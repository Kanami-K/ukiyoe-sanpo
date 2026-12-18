package com.example.ukiyoesanpo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 写真を保存・削除・読み出しする係。
 *
 * ・写真はデータベースに入れず、uploads フォルダにファイルとして保存する（データベースにはファイル名だけ）。
 * ・保存するときは、画像を読み込んで「作り直して」から書き出す。
 *   作り直すと、写真に付いていた位置情報（GPS）や撮影した機種などの情報が、すべて取りのぞかれる。
 * ・長い辺が1600pxより大きい写真は、1600pxまで縮める（ファイルを小さくするため）。
 * ・ファイル名は元の名前を使わず、ランダムな名前（UUID）にする。
 */
@Service
public class PhotoStorage {

    private static final Logger log = LoggerFactory.getLogger(PhotoStorage.class);

    /** 保存する写真の長い辺の最大の大きさ（px） */
    private static final int MAX_SIDE = 1600;

    /**
     * このアプリが付けたファイル名の形（例：3f2a…-…-….jpg）。
     * この形に合わない名前は読まない・消さない（uploads の外のファイルをさわらないため）
     */
    private static final Pattern SAFE_NAME = Pattern.compile("^[0-9a-f\\-]{36}\\.(jpg|png)$");

    /** 写真を保存するフォルダ */
    private final Path uploadDir;

    /** 画像として読めない・JPEG と PNG 以外のファイルだったときのエラー */
    public static class InvalidPhotoException extends Exception {
        public InvalidPhotoException() {
            super("JPEG または PNG の画像ではありません");
        }
    }

    public PhotoStorage(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        // プロジェクトのフォルダから見た場所を、完全な場所（C: から始まる場所）に直しておく
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        // フォルダが無ければ作る
        Files.createDirectories(this.uploadDir);
    }

    /**
     * 写真を保存して、付けたファイル名を返す。
     *
     * @param file 画面から送られてきた写真
     * @return 保存したファイル名（例：3f2a….jpg）
     * @throws InvalidPhotoException JPEG・PNG でない、または画像として読めないとき
     * @throws IOException           ファイルに書き込めなかったとき
     */
    public String save(MultipartFile file) throws InvalidPhotoException, IOException {
        // ブラウザが教えてくれる種類で、JPEG か PNG かを分ける
        String extension;
        if ("image/jpeg".equals(file.getContentType())) {
            extension = "jpg";
        } else if ("image/png".equals(file.getContentType())) {
            extension = "png";
        } else {
            throw new InvalidPhotoException();
        }

        // 本当に画像として読めるかを確かめる（名前だけ .jpg の別のファイルを防ぐ）
        BufferedImage original;
        try (InputStream in = file.getInputStream()) {
            original = ImageIO.read(in);
        } catch (IOException e) {
            throw new InvalidPhotoException();
        }
        if (original == null) {
            throw new InvalidPhotoException();
        }

        // 画像を作り直す（ここで位置情報などが取りのぞかれる）
        BufferedImage cleaned = redraw(original, "png".equals(extension));

        // ランダムな名前を付けて保存する
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = uploadDir.resolve(fileName);
        boolean written = ImageIO.write(cleaned, extension, target.toFile());
        if (!written) {
            throw new IOException("画像を書き出せませんでした");
        }
        return fileName;
    }

    /**
     * 写真のファイルを消す（ファイル名が null のときや、無いときは何もしない）。
     */
    public void delete(String fileName) {
        Path path = resolveSafe(fileName);
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // 消せなくても、アプリは止めない（ログにだけ残す）
            log.warn("写真のファイルを消せませんでした：{}", fileName);
        }
    }

    /**
     * ファイル名から、保存してある写真の場所を探す（無いときは空）。
     */
    public Optional<Path> find(String fileName) {
        Path path = resolveSafe(fileName);
        if (path == null || !Files.isRegularFile(path)) {
            return Optional.empty();
        }
        return Optional.of(path);
    }

    /**
     * 新しい画像に描き直す。長い辺が MAX_SIDE より大きいときは縮める。
     * 新しく作った画像には、元の写真の位置情報などは入らない。
     *
     * @param keepTransparent PNG の透明な部分を残すかどうか
     */
    private BufferedImage redraw(BufferedImage src, boolean keepTransparent) {
        int width = src.getWidth();
        int height = src.getHeight();

        // 縮める割合（1600px 以下なら 1.0 = そのまま）
        double scale = Math.min(1.0, (double) MAX_SIDE / Math.max(width, height));
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));

        int type = keepTransparent ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage dst = new BufferedImage(newWidth, newHeight, type);

        Graphics2D g = dst.createGraphics();
        // 縮めたときに、なめらかに見えるようにする
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        if (!keepTransparent) {
            // JPEG は透明にできないので、白で塗ってから描く
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, newWidth, newHeight);
        }
        g.drawImage(src, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return dst;
    }

    /**
     * ファイル名が安全な形のときだけ、uploads の中の場所を返す（そうでなければ null）。
     * 「../」などで uploads の外のファイルを指定されるのを防ぐ。
     */
    private Path resolveSafe(String fileName) {
        if (fileName == null || !SAFE_NAME.matcher(fileName).matches()) {
            return null;
        }
        return uploadDir.resolve(fileName);
    }
}