package com.pos.util;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.pos.model.CartItem;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class InvoiceGenerator {

    private static final Font TITLE_FONT  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.DARK_GRAY);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE);
    private static final Font BODY_FONT   = FontFactory.getFont(FontFactory.HELVETICA,      10, BaseColor.BLACK);
    private static final Font BOLD_FONT   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK);
    private static final Font SMALL_FONT  = FontFactory.getFont(FontFactory.HELVETICA,       9, BaseColor.GRAY);

    public static void generate(List<CartItem> items, double grandTotal, int saleId, String paymentMethod) {
        String downloadsPath = System.getProperty("user.home") + File.separator + "Downloads";
        String filePath = downloadsPath + File.separator + "Invoice_" + saleId + ".pdf";

        try {
            Document document = new Document(PageSize.A5);
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            Paragraph storeName = new Paragraph("MY STORE", TITLE_FONT);
            storeName.setAlignment(Element.ALIGN_CENTER);
            document.add(storeName);

            Paragraph sub = new Paragraph("Point of Sale Invoice", SMALL_FONT);
            sub.setAlignment(Element.ALIGN_CENTER);
            document.add(sub);
            document.add(Chunk.NEWLINE);

            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1f, 1f});
            addBorderlessCell(infoTable, "Invoice No: #" + saleId,   BOLD_FONT, Element.ALIGN_LEFT);
            addBorderlessCell(infoTable, "Date: " + date,            BODY_FONT, Element.ALIGN_RIGHT);
            addBorderlessCell(infoTable, "Payment: " + paymentMethod, BOLD_FONT, Element.ALIGN_LEFT);
            addBorderlessCell(infoTable, "",                          BODY_FONT, Element.ALIGN_RIGHT);
            document.add(infoTable);
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.5f, 1f, 1.5f, 1.5f});
            BaseColor headerBg = new BaseColor(52, 73, 94);
            addHeaderCell(table, "Item",     headerBg);
            addHeaderCell(table, "Qty",      headerBg);
            addHeaderCell(table, "Price",    headerBg);
            addHeaderCell(table, "Subtotal", headerBg);

            boolean alt = false;
            for (CartItem item : items) {
                BaseColor rowBg = alt ? new BaseColor(240, 240, 240) : BaseColor.WHITE;
                addBodyCell(table, item.getProduct().getName(),                    rowBg, Element.ALIGN_LEFT);
                addBodyCell(table, String.valueOf(item.getQuantity()),             rowBg, Element.ALIGN_CENTER);
                addBodyCell(table, String.format("Rs.%.2f", item.getUnitPrice()), rowBg, Element.ALIGN_RIGHT);
                addBodyCell(table, String.format("Rs.%.2f", item.getSubtotal()),  rowBg, Element.ALIGN_RIGHT);
                alt = !alt;
            }
            document.add(table);
            document.add(Chunk.NEWLINE);

            double subtotal = items.stream().mapToDouble(CartItem::getSubtotal).sum();
            double tax      = subtotal * 0.18;
            PdfPTable totals = new PdfPTable(2);
            totals.setWidthPercentage(60);
            totals.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totals.setWidths(new float[]{1.5f, 1f});
            addTotalRow(totals, "Subtotal:",    String.format("Rs.%.2f", subtotal),   false);
            addTotalRow(totals, "GST (18%):",   String.format("Rs.%.2f", tax),        false);
            addTotalRow(totals, "GRAND TOTAL:", String.format("Rs.%.2f", grandTotal), true);
            document.add(totals);
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);

            Paragraph footer = new Paragraph("Thank you for shopping with us!", SMALL_FONT);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);
            document.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(new File(filePath));
            }
            System.out.println("Invoice saved: " + filePath);

        } catch (Exception e) {
            System.err.println("Invoice error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void addHeaderCell(PdfPTable table, String text, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(bg);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static void addBodyCell(PdfPTable table, String text, BaseColor bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, BODY_FONT));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(new BaseColor(220, 220, 220));
        cell.setBorder(Rectangle.BOTTOM);
        table.addCell(cell);
    }

    private static void addBorderlessCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(align);
        cell.setPadding(2);
        table.addCell(cell);
    }

    private static void addTotalRow(PdfPTable table, String label, String value, boolean bold) {
        Font f = bold ? BOLD_FONT : BODY_FONT;
        PdfPCell lc = new PdfPCell(new Phrase(label, f));
        PdfPCell vc = new PdfPCell(new Phrase(value, f));
        int border = bold ? Rectangle.TOP : Rectangle.NO_BORDER;
        lc.setBorder(border); vc.setBorder(border);
        lc.setPadding(4);     vc.setPadding(4);
        vc.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(lc);
        table.addCell(vc);
    }
}
