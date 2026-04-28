package com.example.ecganomalies.util;

// ImageUtils.java
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    public static File preprocessImage(Context context, Uri imageUri) {
        try {
            // Load image
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (originalBitmap == null) {
                return null;
            }

            // Resize if too large
            Bitmap processedBitmap = resizeIfNeeded(originalBitmap, Constants.MAX_IMAGE_SIZE);

            // Enhance contrast for ECG lines
            processedBitmap = enhanceECGImage(processedBitmap);

            // Save to cache directory
            File outputFile = new File(context.getCacheDir(), "ecg_processed_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(outputFile);
            processedBitmap.compress(Bitmap.CompressFormat.JPEG, Constants.IMAGE_QUALITY, outputStream);
            outputStream.flush();
            outputStream.close();

            // Recycle bitmaps
            if (processedBitmap != originalBitmap) {
                processedBitmap.recycle();
            }
            originalBitmap.recycle();

            return outputFile;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Bitmap resizeIfNeeded(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width <= maxSize && height <= maxSize) {
            return bitmap;
        }

        float ratio = (float) width / height;
        if (ratio > 1) {
            width = maxSize;
            height = (int) (width / ratio);
        } else {
            height = maxSize;
            width = (int) (height * ratio);
        }

        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    private static Bitmap enhanceECGImage(Bitmap bitmap) {
        // Convert to grayscale and increase contrast
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap enhancedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        // Find min and max values for contrast stretching
        int minR = 255, maxR = 0, minG = 255, maxG = 0, minB = 255, maxB = 0;

        for (int pixel : pixels) {
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            minR = Math.min(minR, r);
            maxR = Math.max(maxR, r);
            minG = Math.min(minG, g);
            maxG = Math.max(maxG, g);
            minB = Math.min(minB, b);
            maxB = Math.max(maxB, b);
        }

        // Apply contrast stretching
        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            r = stretchComponent(r, minR, maxR);
            g = stretchComponent(g, minG, maxG);
            b = stretchComponent(b, minB, maxB);

            pixels[i] = (0xFF << 24) | (r << 16) | (g << 8) | b;
        }

        enhancedBitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return enhancedBitmap;
    }

    private static int stretchComponent(int value, int min, int max) {
        if (max == min) return value;
        return ((value - min) * 255) / (max - min);
    }
}