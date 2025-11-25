package com.pulpudev.webpconverter.service;

import com.luciad.imageio.webp.WebPWriteParam;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

@Service
public class ImageConverterService {


    public byte[] convertToWebp(MultipartFile file, double quality, boolean lossless) throws IOException {
        BufferedImage img = ImageIO.read(file.getInputStream());
        return encode(img, quality, lossless);
    }

    private byte[] encode(BufferedImage img, double quality, boolean lossless) {
        if (img == null) {
            throw new IllegalArgumentException("Input image is null");
        }

        // Find a WebP writer (provided by webp-imageio)
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByMIMEType("image/webp");
        if (!writers.hasNext()) {
            throw new IllegalStateException("No WebP ImageWriter found. Is webp-imageio on the classpath?");
        }
        ImageWriter writer = writers.next();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream output = new MemoryCacheImageOutputStream(baos)) {
            writer.setOutput(output);

            WebPWriteParam writeParam = new WebPWriteParam(writer.getLocale());
            writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

            if (lossless) {
                // Lossless WebP
                writeParam.setCompressionType(writeParam.getCompressionTypes()[WebPWriteParam.LOSSLESS_COMPRESSION]);
            } else {
                // Lossy WebP with configurable quality (0.0 – 1.0)
                writeParam.setCompressionType(writeParam.getCompressionTypes()[WebPWriteParam.LOSSY_COMPRESSION]);

                float clampedQuality = (float) Math.max(0.0, Math.min(1.0, quality));
                writeParam.setCompressionQuality(clampedQuality);
            }

            writer.write(null, new IIOImage(img, null, null), writeParam);
        } catch (IOException e) {
            throw new RuntimeException("Failed to encode image to WebP", e);
        } finally {
            writer.dispose();
        }

        return baos.toByteArray();
    }
}
