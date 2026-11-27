package com.errorlab.vyavharbook.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportUtils {

    public static void exportEventToPdf(Context context, Uri uri, EventEntity event, List<EntryWithPerson> entries, long totalCash, int entryCount) throws IOException {
        PdfDocument document = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();
        
        int pageWidth = 595; // A4 width in points
        int pageHeight = 842; // A4 height in points
        int margin = 40;
        int y = margin;
        
        int pageNumber = 1;
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        
        // Header
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(18);
        canvas.drawText(event.name, margin, y, titlePaint);
        y += 25;
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        paint.setTextSize(12);
        canvas.drawText(context.getString(R.string.label_date_header, sdf.format(new Date(event.dateMillis))), margin, y, paint);
        y += 20;
        
        canvas.drawText(context.getString(R.string.label_total_cash) + ": " + totalCash, margin, y, paint);
        canvas.drawText(context.getString(R.string.label_total_entries) + ": " + entryCount, margin + 200, y, paint);
        y += 30;
        
        // Table Header
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(context.getString(R.string.pdf_header_name), margin, y, paint);
        canvas.drawText(context.getString(R.string.pdf_header_village), margin + 150, y, paint);
        canvas.drawText(context.getString(R.string.pdf_header_amount), margin + 300, y, paint);
        canvas.drawText(context.getString(R.string.pdf_header_type), margin + 400, y, paint);
        y += 10;
        canvas.drawLine(margin, y, pageWidth - margin, y, paint);
        y += 20;
        
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        
        for (EntryWithPerson item : entries) {
            if (y > pageHeight - margin) {
                document.finishPage(page);
                pageNumber++;
                pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                y = margin;
                
                // Redraw table header on new page
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                canvas.drawText(context.getString(R.string.pdf_header_name), margin, y, paint);
                canvas.drawText(context.getString(R.string.pdf_header_village), margin + 150, y, paint);
                canvas.drawText(context.getString(R.string.pdf_header_amount), margin + 300, y, paint);
                canvas.drawText(context.getString(R.string.pdf_header_type), margin + 400, y, paint);
                y += 10;
                canvas.drawLine(margin, y, pageWidth - margin, y, paint);
                y += 20;
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            }
            
            String name = item.person != null ? item.person.name : context.getString(R.string.label_unknown);
            String village = item.person != null ? item.person.village : "-";
            String amount = String.valueOf(item.entry.amount);
            String type = item.entry.isGift ? context.getString(R.string.type_gift) : context.getString(R.string.type_cash);
            
            canvas.drawText(truncate(name, 25), margin, y, paint);
            canvas.drawText(truncate(village, 20), margin + 150, y, paint);
            canvas.drawText(amount, margin + 300, y, paint);
            canvas.drawText(type, margin + 400, y, paint);
            
            y += 20;
        }
        
        document.finishPage(page);
        
        try (ParcelFileDescriptor pfd = context.getContentResolver().openFileDescriptor(uri, "w");
             FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor())) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
    }

    public static void exportEventToCsv(Context context, Uri uri, List<EntryWithPerson> entries) throws IOException {
        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM
        sb.append('\ufeff');
        
        sb.append(context.getString(R.string.pdf_header_name)).append(",")
          .append(context.getString(R.string.pdf_header_village)).append(",")
          .append(context.getString(R.string.pdf_header_amount)).append(",")
          .append(context.getString(R.string.label_gift_type)).append(",")
          .append(context.getString(R.string.label_gift_desc)).append(",")
          .append(context.getString(R.string.label_entry_note)).append("\n");
        
        for (EntryWithPerson item : entries) {
            String name = escapeCsv(item.person != null ? item.person.name : context.getString(R.string.label_unknown));
            String village = escapeCsv(item.person != null ? item.person.village : "");
            String amount = String.valueOf(item.entry.amount);
            String type = item.entry.isGift ? context.getString(R.string.type_gift) : context.getString(R.string.type_cash);
            String giftDesc = escapeCsv(item.entry.giftDescription != null ? item.entry.giftDescription : "");
            String note = escapeCsv(item.entry.note != null ? item.entry.note : "");
            
            sb.append(name).append(",")
              .append(village).append(",")
              .append(amount).append(",")
              .append(type).append(",")
              .append(giftDesc).append(",")
              .append(note).append("\n");
        }
        
        try (ParcelFileDescriptor pfd = context.getContentResolver().openFileDescriptor(uri, "w");
             FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor())) {
            fos.write(sb.toString().getBytes("UTF-8"));
        }
    }

    private static String truncate(String text, int maxLength) {
        if (text != null && text.length() > maxLength) {
            return text.substring(0, maxLength - 3) + "...";
        }
        return text != null ? text : "";
    }

    private static String escapeCsv(String text) {
        if (text == null) return "";
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}