package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.Certificate;
import com.lowagie.text.*;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
public class CertificatePdfService {

    private static final Color PRIMARY = new Color(79, 70, 229);   // same purple as the website
    private static final Color DARK    = new Color(30, 41, 59);
    private static final Color MUTED   = new Color(100, 116, 139);
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("dd MMMM yyyy");

    private final QrCodeService qrCodeService;

    public CertificatePdfService(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    public byte[] generate(Certificate certificate, String verifyUrl) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            // A4 turned sideways (landscape), 50pt margins
            Document doc = new Document(PageSize.A4.rotate(), 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            doc.open();

            Rectangle page = doc.getPageSize();
            float width = page.getWidth();
            float height = page.getHeight();

            // ----- Decorative borders (drawn behind the text) -----
            PdfContentByte under = writer.getDirectContentUnder();
            under.setColorStroke(PRIMARY);
            under.setLineWidth(6f);
            under.rectangle(20, 20, width - 40, height - 40);
            under.stroke();
            under.setLineWidth(1.5f);
            under.rectangle(32, 32, width - 64, height - 64);
            under.stroke();

            // ----- Main text, centred -----
            doc.add(centered("CampusCert", font(16, Font.BOLD, PRIMARY), 20));
            doc.add(centered("CERTIFICATE OF PARTICIPATION", font(30, Font.BOLD, DARK), 10));
            doc.add(centered("This is to certify that", font(14, Font.NORMAL, MUTED), 35));
            doc.add(centered(certificate.getRecipientName(), font(36, Font.BOLD, PRIMARY), 8));
            doc.add(centered("has successfully participated in", font(14, Font.NORMAL, MUTED), 10));
            doc.add(centered(certificate.getEventTitle(), font(24, Font.BOLD, DARK), 8));
            doc.add(centered("organised by " + certificate.getClubName()
                            + " on " + certificate.getEventDate().format(LONG_DATE),
                    font(14, Font.NORMAL, MUTED), 6));

            // ----- QR code, bottom right -----
            Image qr = Image.getInstance(qrCodeService.toPng(verifyUrl, 300));
            qr.scaleAbsolute(100, 100);
            qr.setAbsolutePosition(width - 150, 50);
            doc.add(qr);

            // ----- Small text at the bottom -----
            PdfContentByte over = writer.getDirectContent();
            ColumnText.showTextAligned(over, Element.ALIGN_RIGHT,
                    new Phrase("Certificate ID: " + certificate.getCode(), font(11, Font.BOLD, DARK)),
                    width - 160, 95, 0);
            ColumnText.showTextAligned(over, Element.ALIGN_RIGHT,
                    new Phrase("Scan the QR or visit " + verifyUrl, font(9, Font.NORMAL, MUTED)),
                    width - 160, 78, 0);
            ColumnText.showTextAligned(over, Element.ALIGN_LEFT,
                    new Phrase("Issued on " + certificate.getIssuedAt().toLocalDate().format(LONG_DATE),
                            font(11, Font.NORMAL, DARK)),
                    60, 78, 0);

            doc.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("Could not create the certificate PDF", e);
        }
    }

    private static Font font(float size, int style, Color color) {
        return new Font(Font.HELVETICA, size, style, color);
    }

    private static Paragraph centered(String text, Font font, float spaceBefore) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(spaceBefore);
        return p;
    }
}