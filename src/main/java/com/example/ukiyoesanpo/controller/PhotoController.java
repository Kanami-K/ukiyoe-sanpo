package com.example.ukiyoesanpo.controller;

import com.example.ukiyoesanpo.service.PhotoStorage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.Optional;

/**
 * 保存した写真をブラウザに返すコントローラー。
 * Flask でいう send_from_directory にあたる。
 */
@RestController
public class PhotoController {

    private final PhotoStorage photoStorage;

    public PhotoController(PhotoStorage photoStorage) {
        this.photoStorage = photoStorage;
    }

    /**
     * GET /photos/{fileName}  写真の画像を返す
     * このアプリが付けた形のファイル名で、ファイルがあるときだけ返す。無いときは 404。
     */
    @GetMapping("/photos/{fileName}")
    public ResponseEntity<Resource> photo(@PathVariable String fileName) {
        Optional<Path> path = photoStorage.find(fileName);
        if (path.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // 拡張子で、画像の種類をブラウザに伝える
        MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .body(new FileSystemResource(path.get()));
    }
}