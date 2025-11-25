package com.pulpudev.webpconverter.controller;



import com.pulpudev.webpconverter.service.ImageConverterService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
@Validated
public class ImageConverterController {

    private final ImageConverterService imageConverterService;

    @RequestMapping("/hello")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("Hello World!");
    }

    @PostMapping(value = "/convert-to-webp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "image/webp")
    public ResponseEntity<byte[]> convertToWebp(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "0.95") @DecimalMin("0.0") @DecimalMax("1.0") double quality,
            @RequestParam(defaultValue = "false") boolean lossless
            ) throws IOException {

        byte [] webpImage = imageConverterService.convertToWebp(file, quality, lossless);

        String originalName = file.getOriginalFilename();
        String downloadName = (originalName != null
                ? originalName.replaceAll("\\.[^.]+$", "")
                : "image") + ".webp";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                .contentType(MediaType.parseMediaType("image/webp"))
                .body(webpImage);
    }
}
