package vn.edu.hcmunre.cntt.travelbooking.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;

import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/**
 * Sinh mã QR thật (chuẩn ISO/IEC 18004) bằng thư viện ZXing dưới dạng SVG sắc nét
 * để hiển thị trực tiếp trên vé điện tử và hỗ trợ nhân viên soát vé.
 */
@Service
public class QrCodeService {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String generateTicketQrSvg(Booking booking, int sizePx) {
        String payload = String.format(
                "TRAVELPASS|%s|%s|%s->%s|%s|SEAT:%s|%s",
                booking.getBookingCode(),
                booking.getPassengerName(),
                booking.getDepartureLocation(),
                booking.getArrivalLocation(),
                booking.getDepartureTime() != null ? booking.getDepartureTime().format(DT_FMT) : "",
                booking.getSeatCode(),
                booking.getStatus().name()
        );
        if (booking.isRoundTrip()) {
            payload += String.format("|ROUND_TRIP|RET:%s|RET_SEAT:%s",
                    booking.getReturnTime() != null ? booking.getReturnTime().format(DT_FMT) : "",
                    booking.getReturnSeatCode() != null ? booking.getReturnSeatCode() : "");
        }
        return renderQrSvg(payload, sizePx);
    }

    public String renderQrSvg(String content, int sizePx) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 0, 0, hints);
            int width = matrix.getWidth();
            int height = matrix.getHeight();

            StringBuilder path = new StringBuilder();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (matrix.get(x, y)) {
                        path.append('M').append(x).append(',').append(y).append("h1v1h-1z");
                    }
                }
            }

            return String.format(
                    "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\" role=\"img\" aria-label=\"QR Code vé điện tử\">"
                            + "<rect width=\"%d\" height=\"%d\" fill=\"#ffffff\"/>"
                            + "<path d=\"%s\" fill=\"#0f172a\"/>"
                            + "</svg>",
                    sizePx, sizePx, width, height, width, height, path
            );
        } catch (WriterException e) {
            return "";
        }
    }
}
