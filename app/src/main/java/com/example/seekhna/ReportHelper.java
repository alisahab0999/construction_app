package com.example.seekhna;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class ReportHelper {

    public static String money(double value) {
        return String.format(Locale.US, "%,.0f", value);
    }

    // breaks a long line into pieces that fit the page
    private static ArrayList<String> wrap(String line, int max) {
        ArrayList<String> out = new ArrayList<>();
        while (line.length() > max) {
            int cut = line.lastIndexOf(' ', max);
            if (cut <= 0) cut = max;
            out.add(line.substring(0, cut));
            line = line.substring(cut).trim();
        }
        out.add(line);
        return out;
    }

    public static void sharePdf(Context context, String title, String body) {
        try {
            PdfDocument pdf = new PdfDocument();
            Paint titlePaint = new Paint();
            titlePaint.setTextSize(20);
            titlePaint.setFakeBoldText(true);
            Paint textPaint = new Paint();
            textPaint.setTextSize(12);

            int pageWidth = 595, pageHeight = 842, margin = 40, lineHeight = 18;
            int pageNumber = 1;
            PdfDocument.Page page = pdf.startPage(
                    new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create());
            Canvas canvas = page.getCanvas();
            int y = margin + 10;
            canvas.drawText("Taameer - " + title, margin, y, titlePaint);
            y += 30;

            for (String paragraph : body.split("\n")) {
                for (String line : wrap(paragraph, 85)) {
                    if (y > pageHeight - margin) {
                        pdf.finishPage(page);
                        pageNumber++;
                        page = pdf.startPage(new PdfDocument.PageInfo.Builder(
                                pageWidth, pageHeight, pageNumber).create());
                        canvas = page.getCanvas();
                        y = margin + 10;
                    }
                    canvas.drawText(line, margin, y, textPaint);
                    y += lineHeight;
                }
            }
            pdf.finishPage(page);

            File dir = new File(context.getCacheDir(), "reports");
            dir.mkdirs();
            File file = new File(dir, "taameer_report.pdf");
            FileOutputStream out = new FileOutputStream(file);
            pdf.writeTo(out);
            out.close();
            pdf.close();

            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/pdf");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(send, "Share report"));
        } catch (IOException e) {
            Toast.makeText(context, "Could not create PDF", Toast.LENGTH_SHORT).show();
        }
    }
}