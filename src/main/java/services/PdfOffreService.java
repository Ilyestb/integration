package services;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import entities.Offre;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfOffreService {

    private static final DeviceRgb COLOR_HEADER    = new DeviceRgb(0x7b, 0x9e, 0xf0);
    private static final DeviceRgb COLOR_ROW_ALT   = new DeviceRgb(0x1e, 0x21, 0x30);
    private static final DeviceRgb COLOR_ROW_LIGHT = new DeviceRgb(0xf5, 0xf6, 0xff);
    private static final DeviceRgb COLOR_DARK      = new DeviceRgb(0x0d, 0x11, 0x17);
    private static final DeviceRgb COLOR_LIGHT     = new DeviceRgb(0xe8, 0xe8, 0xf0);
    private static final DeviceRgb COLOR_GOLD      = new DeviceRgb(0xc9, 0xa9, 0x6e);
    private static final DeviceRgb COLOR_GREEN     = new DeviceRgb(0x4c, 0xaf, 0x7d);
    private static final DeviceRgb COLOR_RED       = new DeviceRgb(0xf4, 0x43, 0x36);
    private static final DeviceRgb COLOR_ORANGE    = new DeviceRgb(0xff, 0x98, 0x00);
    private static final DeviceRgb COLOR_WHITE     = new DeviceRgb(0xff, 0xff, 0xff);
    private static final DeviceRgb COLOR_BORDER    = new DeviceRgb(0x2a, 0x2d, 0x3a);
    private static final DeviceRgb COLOR_FOOTER    = new DeviceRgb(0x5a, 0x5f, 0x73);

    public void exporterOffresPdf(List<Offre> offres, String filePath) throws IOException {

        PdfWriter   writer   = new PdfWriter(filePath);
        PdfDocument pdfDoc   = new PdfDocument(writer);
        Document    document = new Document(pdfDoc, PageSize.A4.rotate());

        PdfFont fontBold   = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // ── EN-TÊTE ──────────────────────────────────────────────────
        Table header = new Table(UnitValue.createPercentArray(new float[]{1, 3}))
                .useAllAvailableWidth();

        Cell logoCell = new Cell()
                .add(new Paragraph("TravelEase")
                        .setFont(fontBold).setFontSize(22).setFontColor(COLOR_GOLD))
                .add(new Paragraph("Administration - Catalogue des Offres")
                        .setFont(fontNormal).setFontSize(9).setFontColor(COLOR_BORDER))
                .setBorder(Border.NO_BORDER)
                .setPaddingBottom(8);

        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        Cell infoCell = new Cell()
                .add(new Paragraph("Rapport des Offres")
                        .setFont(fontBold).setFontSize(16).setFontColor(COLOR_HEADER)
                        .setTextAlignment(TextAlignment.RIGHT))
                .add(new Paragraph("Exporte le " + now)
                        .setFont(fontNormal).setFontSize(9).setFontColor(COLOR_BORDER)
                        .setTextAlignment(TextAlignment.RIGHT))
                .add(new Paragraph("Total : " + offres.size() + " offre(s)")
                        .setFont(fontBold).setFontSize(9).setFontColor(COLOR_BORDER)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER)
                .setPaddingBottom(8);

        header.addCell(logoCell);
        header.addCell(infoCell);
        document.add(header);

        // ✅ Ligne séparatrice dorée (sans setLineWidth)
        SolidLine separatorLine = new SolidLine(1.5f); // épaisseur ici
        separatorLine.setColor(COLOR_GOLD);
        LineSeparator separator = new LineSeparator(separatorLine);
        separator.setMarginBottom(16);
        document.add(separator);

        // ── TABLEAU ──────────────────────────────────────────────────
        float[] colWidths = {3, 16, 9, 8, 7, 10, 10, 8};
        Table table = new Table(UnitValue.createPercentArray(colWidths))
                .useAllAvailableWidth();

        // En-têtes
        String[] headers = {"ID", "Titre", "Type", "Prix (TND)", "Places", "Date debut", "Date fin", "Statut"};
        for (String h : headers) {
            table.addHeaderCell(
                    new Cell()
                            .add(new Paragraph(h)
                                    .setFont(fontBold).setFontSize(9).setFontColor(COLOR_WHITE))
                            .setBackgroundColor(COLOR_HEADER)
                            .setPadding(8)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setBorder(Border.NO_BORDER)
            );
        }

        // Lignes de données
        boolean alt = false;
        for (Offre o : offres) {
            DeviceRgb rowBg   = alt ? COLOR_ROW_ALT   : COLOR_ROW_LIGHT;
            DeviceRgb textClr = alt ? COLOR_LIGHT      : COLOR_DARK;

            String[] values = {
                    String.valueOf(o.getIdOffre()),
                    o.getTitre()     != null ? o.getTitre()     : "-",
                    o.getTypeOffre() != null ? o.getTypeOffre() : "-",
                    String.format("%.2f", o.getPrix()),
                    String.valueOf(o.getPlacesDisponibles()),
                    o.getDateDebut() != null ? o.getDateDebut().toString() : "-",
                    o.getDateFin()   != null ? o.getDateFin().toString()   : "-",
                    o.getStatut()    != null ? o.getStatut()    : "-"
            };

            TextAlignment[] aligns = {
                    TextAlignment.CENTER,
                    TextAlignment.LEFT,
                    TextAlignment.CENTER,
                    TextAlignment.RIGHT,
                    TextAlignment.CENTER,
                    TextAlignment.CENTER,
                    TextAlignment.CENTER,
                    TextAlignment.CENTER
            };

            for (int i = 0; i < values.length; i++) {
                Cell cell;
                if (i == 7) {
                    // Colonne Statut colorée
                    DeviceRgb statutColor = switch (values[i].toLowerCase()) {
                        case "active"  -> COLOR_GREEN;
                        case "expire"  -> COLOR_RED;
                        case "complet" -> COLOR_ORANGE;
                        default        -> COLOR_HEADER;
                    };
                    cell = new Cell()
                            .add(new Paragraph(values[i])
                                    .setFont(fontBold).setFontSize(8).setFontColor(statutColor))
                            .setBackgroundColor(rowBg)
                            .setPadding(6)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setBorder(Border.NO_BORDER)
                            .setBorderBottom(new SolidBorder(COLOR_BORDER, 0.3f));
                } else {
                    cell = new Cell()
                            .add(new Paragraph(values[i])
                                    .setFont(fontNormal).setFontSize(8).setFontColor(textClr))
                            .setBackgroundColor(rowBg)
                            .setPadding(6)
                            .setTextAlignment(aligns[i])
                            .setBorder(Border.NO_BORDER)
                            .setBorderBottom(new SolidBorder(COLOR_BORDER, 0.3f));
                }
                table.addCell(cell);
            }
            alt = !alt;
        }

        document.add(table);

        // ✅ Pied de page (sans setLineWidth)
        SolidLine footerLine = new SolidLine(0.5f);
        footerLine.setColor(COLOR_BORDER);
        LineSeparator footerSep = new LineSeparator(footerLine);
        footerSep.setMarginTop(20);
        document.add(footerSep);

        document.add(new Paragraph("TravelEase - Document genere automatiquement")
                .setFont(fontNormal).setFontSize(8)
                .setFontColor(COLOR_FOOTER)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(6));

        document.close();
    }
}