package com.example.ecganomalies.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import com.example.ecganomalies.data.local.entity.ECGAnalysisEntity;
import com.example.ecganomalies.data.local.entity.UserEntity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PdfGenerator {
    public static File generateReport(Context context, ECGAnalysisEntity analysis, UserEntity user) throws IOException {
        PdfDocument document = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint(Paint.UNDERLINE_TEXT_FLAG);
        titlePaint.setTextSize(24);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int y = 40;
        canvas.drawText("ECG Analysis Report", 200, y, titlePaint);
        y += 40;
        canvas.drawText("Patient: " + user.getFullName(), 20, y, paint);
        y += 20;
        canvas.drawText("Phone: " + user.getPhoneNumber(), 20, y, paint);
        y += 20;
        canvas.drawText("Age: " + (user.getAge() != null ? user.getAge() : "N/A"), 20, y, paint);
        y += 20;
        canvas.drawText("Blood Group: " + (user.getBloodGroup() != null ? user.getBloodGroup() : "N/A"), 20, y, paint);
        y += 30;
        canvas.drawText("ECG Result: " + analysis.getResult(), 20, y, paint);
        y += 20;
        canvas.drawText("Confidence: " + (analysis.getConfidenceScore() * 100) + "%", 20, y, paint);
        y += 20;
        canvas.drawText("Date: " + analysis.getTimestamp(), 20, y, paint);
        // add more ...

        document.finishPage(page);

        File outputDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (outputDir == null) outputDir = context.getFilesDir();
        File pdfFile = new File(outputDir, "ECG_Report_" + analysis.getAnalysisId() + ".pdf");
        document.writeTo(new FileOutputStream(pdfFile));
        document.close();
        return pdfFile;
    }
}