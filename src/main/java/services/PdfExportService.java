package services;

import entities.Excursion;
import entities.GuideLocal;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PdfExportService {

    // =========================================================
    // 1) FICHE EXCURSION (TON DESIGN)
    // =========================================================
    public void exportFicheExcursion(File outFile, Excursion e, GuideLocal guide) throws IOException {

        try (PDDocument doc = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                float margin = 50;
                float y = 800;

                // ================= HEADER BAR =================
                cs.setNonStrokingColor(52, 152, 219); // Bleu TravelEase
                cs.addRect(0, 740, page.getMediaBox().getWidth(), 90);
                cs.fill();

                // Charger le logo
                PDImageXObject logo = loadLogo(doc);

                float headerY = 785;

                // Dessiner logo à gauche
                if (logo != null) {
                    float logoWidth = 80;
                    float logoHeight = 80;

                    float logoY = 740 + (90 - logoHeight) / 2f;
                    cs.drawImage(logo, 60, logoY, logoWidth, logoHeight);
                }

                // Titre centré
                cs.setNonStrokingColor(255, 255, 255);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                writeCenteredTextType1(cs, "FICHE EXCURSION", page, headerY, PDType1Font.HELVETICA_BOLD, 18);

                cs.setNonStrokingColor(0, 0, 0);
                y = 750;

                // ================= IMAGE =================
                float imgW = 220;
                float imgH = 130;

                PDImageXObject img = loadImage(doc, safe(e.getImage()));
                if (img != null) {
                    cs.drawImage(img, margin, y - imgH, imgW, imgH);
                } else {
                    // Placeholder image
                    cs.setNonStrokingColor(240, 242, 246);
                    cs.addRect(margin, y - imgH, imgW, imgH);
                    cs.fill();
                    cs.setNonStrokingColor(120, 120, 120);
                    cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                    writeTextType1(cs, "Aucune image", margin + 70, y - 70);
                    cs.setNonStrokingColor(0, 0, 0);
                }

                // ================= INFOS BOX =================
                float boxX = margin + 250;
                float boxWidth = 250;
                float boxHeight = 130;

                cs.setNonStrokingColor(245, 247, 250);
                cs.addRect(boxX, y - boxHeight, boxWidth, boxHeight);
                cs.fill();

                cs.setNonStrokingColor(0, 0, 0);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);

                float infoY = y - 20;

                writeTextType1(cs, "Nom: " + safe(e.getNom()), boxX + 10, infoY);
                infoY -= 18;
                writeTextType1(cs, "Lieu: " + safe(e.getLieu()), boxX + 10, infoY);
                infoY -= 18;
                writeTextType1(cs, "Date: " + safe(e.getDateDebut()), boxX + 10, infoY);
                infoY -= 18;
                writeTextType1(cs, "Durée: " + e.getDuree() + " h", boxX + 10, infoY);

                // Prix en vert
                cs.setNonStrokingColor(39, 174, 96);
                writeTextType1(cs, "Prix: " + String.format("%.2f DT", e.getPrix()), boxX + 10, infoY - 18);
                cs.setNonStrokingColor(0, 0, 0);

                y -= 170;

                // ================= DESCRIPTION =================
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                writeTextType1(cs, "Description", margin, y);
                y -= 20;

                cs.setFont(PDType1Font.HELVETICA, 11);
                y = writeParagraphType1(cs, safe(e.getDescription()), margin, y, 500, 15);

                y -= 15;

                // ================= GUIDE BOX =================
                cs.setNonStrokingColor(240, 248, 255);
                cs.addRect(margin, y - 90, 500, 90);
                cs.fill();

                cs.setNonStrokingColor(0, 0, 0);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
                writeTextType1(cs, "Guide Affecté", margin + 10, y - 20);

                cs.setFont(PDType1Font.HELVETICA, 11);

                if (guide != null) {
                    writeTextType1(cs, "Nom: " + safe(guide.getNom()), margin + 10, y - 38);
                    writeTextType1(cs, "Langue: " + safe(guide.getLangue()), margin + 10, y - 55);
                    writeTextType1(cs, "Expérience: " + guide.getExperience() + " ans", margin + 250, y - 38);
                    writeTextType1(cs, "Contact: " + safe(guide.getContact()), margin + 250, y - 55);
                } else {
                    writeTextType1(cs, "Guide introuvable (ID=" + e.getIdGuide() + ")", margin + 10, y - 38);
                }

                // ================= FOOTER =================
                cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 9);
                writeCenteredTextType1(cs, "TravelEase © " + LocalDate.now().getYear(),
                        page, 30, PDType1Font.HELVETICA_OBLIQUE, 9);
            }

            doc.save(outFile);
        }
    }

    // =========================================================
    // 2) CATALOGUE EXCURSIONS (PREMIUM cartes + images)
    // =========================================================
    public void exportCatalogueExcursions(File outFile,
                                          List<Excursion> excursions,
                                          Map<Integer, GuideLocal> guideById) throws IOException {

        try (PDDocument doc = new PDDocument()) {

            // Unicode font (accents OK)
            PDType0Font unicodeFont = loadUnicodeFont(doc);

            PDImageXObject logo = loadLogo(doc);

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);

            float pageW = page.getMediaBox().getWidth();
            float margin = 40;

            // Header
            drawHeader(cs, page, logo, "CATALOGUE DES EXCURSIONS", unicodeFont);

            float y = 740 - 18;

            cs.setNonStrokingColor(0, 0, 0);
            y = writeLine(cs, unicodeFont, 10,
                    "Nombre : " + (excursions == null ? 0 : excursions.size()) + " | Date : " + LocalDate.now(),
                    margin, y, 14);
            y -= 8;

            if (excursions == null || excursions.isEmpty()) {
                writeText(cs, unicodeFont, 11, "Aucune excursion.", margin, y);
                cs.close();
                doc.save(outFile);
                return;
            }

            // Cartes (2 colonnes)
            float gap = 16;
            float cardW = (pageW - 2 * margin - gap) / 2f;
            float cardH = 245; // un peu plus grand pour image + guide
            float xLeft = margin;
            float xRight = margin + cardW + gap;

            int idx = 0;
            for (Excursion e : excursions) {

                // saut de page si pas de place
                if (y - cardH < 70) {
                    cs.close();

                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);

                    drawHeader(cs, page, logo, "CATALOGUE DES EXCURSIONS", unicodeFont);

                    y = 740 - 18;
                    cs.setNonStrokingColor(0, 0, 0);
                    y = writeLine(cs, unicodeFont, 10,
                            "Nombre : " + excursions.size() + " | Date : " + LocalDate.now(),
                            margin, y, 14);
                    y -= 8;
                }

                float x = (idx % 2 == 0) ? xLeft : xRight;

                GuideLocal g = (guideById != null) ? guideById.get(e.getIdGuide()) : null;

                drawExcursionCard(cs, doc, unicodeFont, x, y, cardW, cardH, e, g);

                if (idx % 2 == 1) {
                    y -= (cardH + gap);
                }
                idx++;
            }

            // Footer
            writeCenteredText(cs, unicodeFont, 9,
                    "TravelEase © " + LocalDate.now().getYear(), page, 30);

            cs.close();
            doc.save(outFile);
        }
    }

    // =========================================================
    // 3) LISTE GUIDES (table pro zebra + séparateurs)
    // =========================================================
    public void exportListeGuides(File outFile, List<GuideLocal> guides) throws IOException {

        try (PDDocument doc = new PDDocument()) {

            PDType0Font unicodeFont = loadUnicodeFont(doc);
            PDImageXObject logo = loadLogo(doc);

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);

            float margin = 40;
            float pageW = page.getMediaBox().getWidth();

            drawHeader(cs, page, logo, "LISTE DES GUIDES LOCAUX", unicodeFont);

            float y = 740 - 18;

            cs.setNonStrokingColor(0, 0, 0);
            y = writeLine(cs, unicodeFont, 10,
                    "Nombre : " + (guides == null ? 0 : guides.size()) + " | Date : " + LocalDate.now(),
                    margin, y, 14);
            y -= 6;

            // Table config
            float tableX = margin;
            float tableW = pageW - 2 * margin;
            float rowH = 22;

            float wNom = tableW * 0.30f;
            float wLangue = tableW * 0.18f;
            float wExp = tableW * 0.12f;
            float wContact = tableW * 0.25f;
            float wDispo = tableW * 0.15f;

            float[] colW = new float[]{wNom, wLangue, wExp, wContact, wDispo};

            y = drawTableHeaderRow(cs, unicodeFont, tableX, y, rowH, colW,
                    new String[]{"Nom", "Langue", "Exp", "Contact", "Dispo"});

            if (guides != null) {
                int i = 0;
                for (GuideLocal g : guides) {

                    if (y < 110) {
                        cs.close();

                        page = new PDPage(PDRectangle.A4);
                        doc.addPage(page);
                        cs = new PDPageContentStream(doc, page);

                        drawHeader(cs, page, logo, "LISTE DES GUIDES LOCAUX", unicodeFont);

                        y = 740 - 18;
                        cs.setNonStrokingColor(0, 0, 0);
                        y = writeLine(cs, unicodeFont, 10,
                                "Nombre : " + guides.size() + " | Date : " + LocalDate.now(),
                                margin, y, 14);
                        y -= 6;

                        y = drawTableHeaderRow(cs, unicodeFont, tableX, y, rowH, colW,
                                new String[]{"Nom", "Langue", "Exp", "Contact", "Dispo"});
                    }

                    boolean zebra = (i % 2 == 0);
                    String dispoTxt = g.isDisponibilite() ? "Disponible" : "Indisponible";

                    y = drawTableDataRow(cs, unicodeFont, tableX, y, rowH, zebra, colW,
                            new String[]{
                                    safe(g.getNom()),
                                    safe(g.getLangue()),
                                    g.getExperience() + " ans",
                                    safe(g.getContact()),
                                    dispoTxt
                            });

                    i++;
                }
            }

            writeCenteredText(cs, unicodeFont, 9,
                    "TravelEase © " + LocalDate.now().getYear(), page, 30);

            cs.close();
            doc.save(outFile);
        }
    }

    // =========================================================
    // HEADER (UNICODE) pour Catalogue + Liste Guides
    // =========================================================
    private void drawHeader(PDPageContentStream cs, PDPage page,
                            PDImageXObject logo, String title, PDType0Font unicodeFont) throws IOException {

        float pageW = page.getMediaBox().getWidth();

        // bande
        cs.setNonStrokingColor(52, 152, 219);
        cs.addRect(0, 740, pageW, 90);
        cs.fill();

        // logo
        if (logo != null) {
            float logoW = 80;
            float logoH = 80;
            float logoY = 740 + (90 - logoH) / 2f;
            cs.drawImage(logo, 60, logoY, logoW, logoH);
        }

        // titre centré
        cs.setNonStrokingColor(255, 255, 255);
        writeCenteredText(cs, unicodeFont, 18, title, page, 785);

        // petit séparateur
        cs.setStrokingColor(255, 255, 255);
        cs.setLineWidth(1f);
        cs.moveTo(40, 740);
        cs.lineTo(pageW - 40, 740);
        cs.stroke();

        cs.setNonStrokingColor(0, 0, 0);
    }

    // =========================================================
    // CARTE EXCURSION (Catalogue)
    // =========================================================
    private void drawExcursionCard(PDPageContentStream cs, PDDocument doc, PDType0Font font,
                                   float x, float y, float w, float h,
                                   Excursion e, GuideLocal g) throws IOException {

        float padding = 10;
        float cardBottom = y - h;

        // background carte
        cs.setNonStrokingColor(255, 255, 255);
        cs.addRect(x, cardBottom, w, h);
        cs.fill();

        // border
        cs.setStrokingColor(220, 225, 235);
        cs.setLineWidth(1f);
        cs.addRect(x, cardBottom, w, h);
        cs.stroke();

        // image
        float imgH = 115;
        float imgX = x + padding;
        float imgY = y - padding - imgH;
        float imgW = w - 2 * padding;

        PDImageXObject img = loadImage(doc, safe(e.getImage()));
        if (img != null) {
            cs.drawImage(img, imgX, imgY, imgW, imgH);
        } else {
            cs.setNonStrokingColor(240, 242, 246);
            cs.addRect(imgX, imgY, imgW, imgH);
            cs.fill();
            cs.setNonStrokingColor(120, 120, 120);
            writeText(cs, font, 10, "Aucune image", imgX + 8, imgY + imgH / 2f);
        }

        float cursorY = imgY - 12;

        // Nom
        cs.setNonStrokingColor(20, 30, 50);
        String nom = cutUnicode(font, 13, safe(e.getNom()), imgW);
        writeText(cs, font, 13, nom, x + padding, cursorY);
        cursorY -= 18;

        // Lieu + date
        cs.setNonStrokingColor(60, 80, 110);
        String line1 = "Lieu: " + safe(e.getLieu()) + "  |  Date: " + safe(e.getDateDebut());
        line1 = cutUnicode(font, 10, line1, imgW);
        writeText(cs, font, 10, line1, x + padding, cursorY);
        cursorY -= 16;

        // Badges prix/durée
        float badgeH = 16;
        float badgeY = cursorY - badgeH + 4;

        // Prix badge
        cs.setNonStrokingColor(232, 248, 239);
        cs.addRect(x + padding, badgeY, imgW * 0.48f, badgeH);
        cs.fill();
        cs.setNonStrokingColor(39, 174, 96);
        writeText(cs, font, 10, "Prix: " + String.format("%.2f DT", e.getPrix()), x + padding + 6, cursorY);

        // Durée badge
        float bx2 = x + padding + imgW * 0.52f;
        cs.setNonStrokingColor(255, 245, 235);
        cs.addRect(bx2, badgeY, imgW * 0.48f, badgeH);
        cs.fill();
        cs.setNonStrokingColor(230, 126, 34);
        writeText(cs, font, 10, "Durée: " + e.getDuree() + " h", bx2 + 6, cursorY);

        cursorY -= 22;

        // Description (courte)
        cs.setNonStrokingColor(50, 50, 50);
        String desc = safe(e.getDescription());
        if (desc.length() > 140) desc = desc.substring(0, 140) + "...";
        desc = cutUnicode(font, 9, desc, imgW);
        writeText(cs, font, 9, desc, x + padding, cursorY);
        cursorY -= 18;

        // Guide box bas
        cs.setNonStrokingColor(245, 247, 250);
        cs.addRect(x + padding, cardBottom + padding, imgW, 40);
        cs.fill();

        cs.setNonStrokingColor(30, 60, 100);

        String guideLine;
        if (g != null) {
            guideLine = "Guide: " + safe(g.getNom()) + " (" + safe(g.getLangue()) + ", " + g.getExperience() + " ans)";
        } else {
            guideLine = "Guide introuvable (ID=" + e.getIdGuide() + ")";
        }
        guideLine = cutUnicode(font, 9, guideLine, imgW - 10);
        writeText(cs, font, 9, guideLine, x + padding + 6, cardBottom + padding + 25);

        if (g != null) {
            cs.setNonStrokingColor(90, 90, 90);
            String contact = "Contact: " + safe(g.getContact());
            contact = cutUnicode(font, 9, contact, imgW - 10);
            writeText(cs, font, 9, contact, x + padding + 6, cardBottom + padding + 10);
        }
    }

    // =========================================================
    // TABLE (GUIDES) - Header row
    // =========================================================
    private float drawTableHeaderRow(PDPageContentStream cs, PDType0Font font,
                                     float x, float y, float rowH,
                                     float[] colW, String[] headers) throws IOException {

        // header bg
        cs.setNonStrokingColor(52, 152, 219);
        cs.addRect(x, y - rowH, sum(colW), rowH);
        cs.fill();

        // border
        cs.setStrokingColor(220, 230, 240);
        cs.addRect(x, y - rowH, sum(colW), rowH);
        cs.stroke();

        float cx = x;
        for (int i = 0; i < colW.length; i++) {

            // vertical lines
            cs.moveTo(cx, y);
            cs.lineTo(cx, y - rowH);
            cs.stroke();

            // header text
            cs.setNonStrokingColor(255, 255, 255);
            String t = cutUnicode(font, 10, headers[i], colW[i] - 12);
            writeText(cs, font, 10, t, cx + 6, y - 15);

            cx += colW[i];
        }

        cs.moveTo(x + sum(colW), y);
        cs.lineTo(x + sum(colW), y - rowH);
        cs.stroke();

        cs.setNonStrokingColor(0, 0, 0);
        return y - rowH;
    }

    // =========================================================
    // TABLE (GUIDES) - Data row zebra
    // =========================================================
    private float drawTableDataRow(PDPageContentStream cs, PDType0Font font,
                                   float x, float y, float rowH,
                                   boolean zebra,
                                   float[] colW, String[] values) throws IOException {

        // zebra bg
        if (zebra) cs.setNonStrokingColor(245, 247, 250);
        else cs.setNonStrokingColor(255, 255, 255);

        cs.addRect(x, y - rowH, sum(colW), rowH);
        cs.fill();

        // borders
        cs.setStrokingColor(225, 225, 225);
        cs.addRect(x, y - rowH, sum(colW), rowH);
        cs.stroke();

        float cx = x;
        for (int i = 0; i < colW.length; i++) {

            cs.moveTo(cx, y);
            cs.lineTo(cx, y - rowH);
            cs.stroke();

            cs.setNonStrokingColor(35, 35, 35);
            String t = cutUnicode(font, 10, values[i], colW[i] - 12);
            writeText(cs, font, 10, t, cx + 6, y - 15);

            cx += colW[i];
        }

        cs.moveTo(x + sum(colW), y);
        cs.lineTo(x + sum(colW), y - rowH);
        cs.stroke();

        cs.setNonStrokingColor(0, 0, 0);
        return y - rowH;
    }

    // =========================================================
    // UNICODE TEXT HELPERS
    // =========================================================
    private float writeLine(PDPageContentStream cs, PDType0Font font, int size,
                            String text, float x, float y, float lineHeight) throws IOException {
        writeText(cs, font, size, text, x, y);
        return y - lineHeight;
    }

    private void writeText(PDPageContentStream cs, PDType0Font font, int size,
                           String text, float x, float y) throws IOException {
        cs.setFont(font, size);
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text == null ? "" : text);
        cs.endText();
    }

    private void writeCenteredText(PDPageContentStream cs, PDType0Font font, int size,
                                   String text, PDPage page, float y) throws IOException {
        cs.setFont(font, size);
        float textWidth = (font.getStringWidth(text) / 1000f) * size;
        float startX = (page.getMediaBox().getWidth() - textWidth) / 2f;

        cs.beginText();
        cs.newLineAtOffset(startX, y);
        cs.showText(text);
        cs.endText();
    }

    private String cutUnicode(PDType0Font font, int fontSize, String text, float maxWidth) throws IOException {
        String s = safe(text);
        float w = (font.getStringWidth(s) / 1000f) * fontSize;
        if (w <= maxWidth) return s;

        String ell = "...";
        float ellW = (font.getStringWidth(ell) / 1000f) * fontSize;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            String test = sb + "" + s.charAt(i);
            float tw = (font.getStringWidth(test) / 1000f) * fontSize;
            if (tw + ellW > maxWidth) break;
            sb.append(s.charAt(i));
        }
        return sb.toString().trim() + ell;
    }

    // =========================================================
    // TYPE1 HELPERS (Fiche excursion)
    // =========================================================
    private void writeTextType1(PDPageContentStream cs, String text, float x, float y) throws IOException {
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text == null ? "" : text);
        cs.endText();
    }

    private void writeCenteredTextType1(PDPageContentStream cs, String text, PDPage page, float y,
                                        PDType1Font font, int fontSize) throws IOException {
        float textWidth = (font.getStringWidth(text) / 1000f) * fontSize;
        float startX = (page.getMediaBox().getWidth() - textWidth) / 2f;

        cs.beginText();
        cs.newLineAtOffset(startX, y);
        cs.showText(text);
        cs.endText();
    }

    private float writeParagraphType1(PDPageContentStream cs, String text, float x, float y,
                                      float maxWidth, float lineHeight) throws IOException {
        if (text == null || text.isBlank()) return y;

        int fontSize = 11;
        PDType1Font font = PDType1Font.HELVETICA;

        String[] words = text.replace("\r", " ").split("\\s+");
        StringBuilder line = new StringBuilder();

        for (String w : words) {
            String test = line.length() == 0 ? w : (line + " " + w);
            float width = (font.getStringWidth(test) / 1000f) * fontSize;

            if (width > maxWidth) {
                writeTextType1(cs, line.toString(), x, y);
                y -= lineHeight;
                line = new StringBuilder(w);
            } else {
                line = new StringBuilder(test);
            }
        }

        if (line.length() > 0) {
            writeTextType1(cs, line.toString(), x, y);
            y -= lineHeight;
        }

        return y;
    }

    // =========================================================
    // LOADERS
    // =========================================================
    private PDType0Font loadUnicodeFont(PDDocument doc) throws IOException {
        try (InputStream fontStream = getClass().getResourceAsStream("/fonts/DejaVuSans.ttf")) {
            if (fontStream == null) {
                throw new IOException("Police Unicode introuvable: /fonts/DejaVuSans.ttf");
            }
            return PDType0Font.load(doc, fontStream);
        }
    }

    private PDImageXObject loadLogo(PDDocument doc) {
        try (InputStream is = getClass().getResourceAsStream("/images/travelease_logo.png")) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                return PDImageXObject.createFromByteArray(doc, bytes, "logo");
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private PDImageXObject loadImage(PDDocument doc, String pathOrUrl) {
        try {
            if (pathOrUrl == null || pathOrUrl.isBlank()) return null;

            // file:/... (FileChooser)
            if (pathOrUrl.startsWith("file:")) {
                URI uri = URI.create(pathOrUrl);
                byte[] bytes = Files.readAllBytes(Paths.get(uri));
                return PDImageXObject.createFromByteArray(doc, bytes, "img");
            }

            // local file
            File f = new File(pathOrUrl);
            if (f.exists()) {
                byte[] bytes = Files.readAllBytes(f.toPath());
                return PDImageXObject.createFromByteArray(doc, bytes, "img");
            }

            // http(s)
            if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
                try (InputStream in = new URL(pathOrUrl).openStream()) {
                    byte[] bytes = in.readAllBytes();
                    return PDImageXObject.createFromByteArray(doc, bytes, "img");
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // =========================================================
    // SMALL UTILS
    // =========================================================
    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private float sum(float[] arr) {
        float s = 0;
        for (float v : arr) s += v;
        return s;
    }



    //////////////////////////Facture payement//////////////////////////////////
    public void exportFacture(File out, int reservationId, int userId, String excursionNom,
                               String lieu, String dateExc, double montant, String tx) throws Exception {

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float pageW = page.getMediaBox().getWidth();
            float pageH = page.getMediaBox().getHeight();
            float margin = 50;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                // ===================== HEADER BAR =====================
                cs.setNonStrokingColor(52, 152, 219);
                cs.addRect(0, pageH - 110, pageW, 110);
                cs.fill();

                 PDImageXObject logo = loadLogo(doc);
                 if (logo != null) cs.drawImage(logo, margin, pageH - 100, 100, 100);

                // Titre
                cs.setNonStrokingColor(255, 255, 255);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 20);

                String title = "FACTURE";

                // Calcul largeur du texte
                float titleWidth = (PDType1Font.HELVETICA_BOLD.getStringWidth(title) / 1000f) * 20;

                // Position centrée
                float centerX = (pageW - titleWidth) / 2f;

                writeFact(cs, centerX, pageH - 55, title);


                // TX à droite
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                String txText = "TX : " + tx;
                float txW = (PDType1Font.HELVETICA_BOLD.getStringWidth(txText) / 1000f) * 12;
                writeFact(cs, pageW - margin - txW, pageH - 60, txText);

                // ===================== BADGE SANDBOX =====================
                String badge = "SANDBOX";
                float badgeW = (PDType1Font.HELVETICA_BOLD.getStringWidth(badge) / 1000f) * 10 + 18;

                cs.setNonStrokingColor(255, 255, 255);
                cs.addRect(pageW - margin - badgeW, pageH - 95, badgeW, 18);
                cs.fill();

                cs.setNonStrokingColor(52, 152, 219);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 10);
                writeFact(cs, pageW - margin - badgeW + 9, pageH - 82, badge);

                // ===================== BODY START =====================
                float y = pageH - 140;

                // Carte principale (fond clair)
                cs.setNonStrokingColor(245, 247, 250);
                cs.addRect(margin, y - 290, pageW - 2 * margin, 290);
                cs.fill();

                cs.setStrokingColor(220, 225, 235);
                cs.setLineWidth(1f);
                cs.addRect(margin, y - 290, pageW - 2 * margin, 290);
                cs.stroke();

                // ===================== INFOS HEADER =====================
                cs.setNonStrokingColor(20, 30, 50);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                writeFact(cs, margin + 18, y - 30, "Informations de paiement");

                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.setNonStrokingColor(60, 60, 60);
                writeFact(cs, margin + 18, y - 50, "Date : " + LocalDate.now());
                writeFact(cs, margin + 18, y - 68, "N° Reservation : " + reservationId);

                // ===================== 2 COLONNES =====================
                float col1X = margin + 18;
                float col2X = margin + (pageW - 2 * margin) / 2f + 10;

                cs.setNonStrokingColor(20, 30, 50);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                writeFact(cs, col1X, y - 100, "Client");
                writeFact(cs, col2X, y - 100, "Excursion");

                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.setNonStrokingColor(60, 60, 60);

                writeFact(cs, col1X, y - 120, "Identifiant Client : " + userId);
                writeFact(cs, col1X, y - 138, "Mode : Paiement simulé");

                writeFact(cs, col2X, y - 120, "Nom : " + safe(excursionNom));
                writeFact(cs, col2X, y - 138, "Lieu : " + safe(lieu));
                writeFact(cs, col2X, y - 156, "Date : " + safe(dateExc));

                // ===================== TABLE MONTANT =====================
                float tableY = y - 200;
                float tableX = margin + 18;
                float tableW = pageW - 2 * margin - 36;
                float rowH = 28;

                // header row
                cs.setNonStrokingColor(52, 152, 219);
                cs.addRect(tableX, tableY, tableW, rowH);
                cs.fill();

                cs.setNonStrokingColor(255, 255, 255);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
                writeFact(cs, tableX + 10, tableY + 9, "Désignation");
                writeFact(cs, tableX + tableW - 90, tableY + 9, "Montant");

                // data row
                cs.setNonStrokingColor(255, 255, 255);
                cs.addRect(tableX, tableY - rowH, tableW, rowH);
                cs.fill();

                cs.setStrokingColor(220, 225, 235);
                cs.addRect(tableX, tableY - rowH, tableW, rowH);
                cs.stroke();

                cs.setNonStrokingColor(60, 60, 60);
                cs.setFont(PDType1Font.HELVETICA, 11);
                writeFact(cs, tableX + 10, tableY - rowH + 9, "Paiement excursion - " + safe(excursionNom));

                String amountStr = String.format("%.2f DT", montant);
                float amountW = (PDType1Font.HELVETICA.getStringWidth(amountStr) / 1000f) * 11;
                writeFact(cs, tableX + tableW - 10 - amountW, tableY - rowH + 9, amountStr);

                // total row (vert)
                float totalY = tableY - 2 * rowH;

                cs.setNonStrokingColor(232, 248, 239);
                cs.addRect(tableX, totalY, tableW, rowH);
                cs.fill();

                cs.setStrokingColor(200, 235, 215);
                cs.addRect(tableX, totalY, tableW, rowH);
                cs.stroke();

                cs.setNonStrokingColor(39, 174, 96);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                writeFact(cs, tableX + 10, totalY + 8, "TOTAL");

                float totalW = (PDType1Font.HELVETICA_BOLD.getStringWidth(amountStr) / 1000f) * 12;
                writeFact(cs, tableX + tableW - 10 - totalW, totalY + 8, amountStr);

                // ===================== FOOTER =====================
                cs.setNonStrokingColor(120, 120, 120);
                cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 9);

                String footer = "TravelEase © " + LocalDate.now().getYear() + "  |  Facture générée automatiquement";
                float footerW = (PDType1Font.HELVETICA_OBLIQUE.getStringWidth(footer) / 1000f) * 9;
                writeFact(cs, (pageW - footerW) / 2f, 30, footer);
            }

            doc.save(out);
        }
    }

    // Helpers facture (évite conflit avec tes autres write/line)
    private void writeFact(PDPageContentStream cs, float x, float y, String text) throws IOException {
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text == null ? "" : text);
        cs.endText();
    }


}
