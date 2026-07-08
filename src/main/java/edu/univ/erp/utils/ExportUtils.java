package edu.univ.erp.utils;

import java.awt.Color;
import java.io.FileWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;

public class ExportUtils {

    public static void exportToCSV(ResultSet rs, String filePath) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            String[] header = new String[cols];
            for (int i = 1; i <= cols; i++)
                header[i - 1] = meta.getColumnLabel(i);

            writer.writeNext(header);

            while (rs.next()) {
                String[] row = new String[cols];
                for (int i = 1; i <= cols; i++)
                    row[i - 1] = rs.getString(i);

                writer.writeNext(row);
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void exportToPDF(ResultSet rs, String filePath, String titleText) {

        Document doc = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(doc, new java.io.FileOutputStream(filePath));
            doc.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph(titleText, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);

            doc.add(title);

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            PdfPTable table = new PdfPTable(cols);
            table.setWidthPercentage(100);

            for (int i = 1; i <= cols; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(meta.getColumnLabel(i)));
                cell.setBackgroundColor(new Color(220, 220, 220));
                table.addCell(cell);
            }

            while (rs.next()) {
                for (int i = 1; i <= cols; i++)
                    table.addCell(new Phrase(rs.getString(i)));
            }

            doc.add(table);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            doc.close();
        }
    }
}
