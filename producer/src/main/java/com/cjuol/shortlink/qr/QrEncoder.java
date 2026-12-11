package com.cjuol.shortlink.qr;

import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Codifica el contenido a una matriz lógica QR (una celda por módulo, sin
 * escalado) usando ZXing, y calcula la máscara de zonas funcionales.
 */
@Component
public class QrEncoder {

    private static final Map<EncodeHintType, Object> HINTS = new EnumMap<>(EncodeHintType.class);

    static {
        HINTS.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
    }

    public EncodedQr encode(String contents) {
        try {
            QRCode qr = Encoder.encode(contents, ErrorCorrectionLevel.H, HINTS);
            int version = qr.getVersion().getVersionNumber();
            ByteMatrix matrix = qr.getMatrix();
            int dimension = matrix.getWidth();
            boolean[][] modules = new boolean[dimension][dimension];
            for (int y = 0; y < dimension; y++) {
                for (int x = 0; x < dimension; x++) {
                    modules[y][x] = matrix.get(x, y) == 1;
                }
            }
            boolean[][] functional = FunctionalZones.compute(version);
            return new EncodedQr(modules, functional, version);
        } catch (WriterException e) {
            throw new QrGenerationException(contents, e);
        }
    }
}
