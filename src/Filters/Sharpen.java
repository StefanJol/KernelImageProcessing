package Filters;

import java.awt.image.BufferedImage;

public class Sharpen {

    private BufferedImage output;

    // 3x3 sharpen filter
    private static final int[][] KERNEL = {
            { 0, -1,  0},
            {-1,  5, -1},
            { 0, -1,  0}
    };

    private static final int KERNEL_DIVISOR = 1; //because its 1 for sharpen as i found out after wanting to bash my head into the laptop

    public BufferedImage apply(BufferedImage image) {

        output = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                image.getType()
        );

        int width = image.getWidth();
        int height = image.getHeight();

        // loop over every pixel (including edges)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int redSum = 0;
                int greenSum = 0;
                int blueSum = 0;

                // apply filter, loops over all the pixels sorrounding it
                for (int ky = -1; ky <= 1; ky++) { // WHYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYY, i hate this quad for loop bulslhit
                    for (int kx = -1; kx <= 1; kx++) {


                        // WHY SINT IT WORKINGGGGGGGGGGGGGGGGGG
                        // ok the values were messed up because there was no clamping
                        int px = clamp(x + kx, 0, width - 1);
                        int py = clamp(y + ky, 0, height - 1);

                        int rgb = image.getRGB(px, py); // gets the rgb values of the pixel

                        // seperates them >> is shifting and & is masking so any extra bits are removed, this part i had to look up in tutorials
                        int red   = (rgb >> 16) & 0xFF;
                        int green = (rgb >> 8) & 0xFF;
                        int blue  = rgb & 0xFF;

                        int weight = KERNEL[ky + 1][kx + 1];

                        redSum   += red   * weight;
                        greenSum += green * weight;
                        blueSum  += blue  * weight;
                    }
                }

                int r = redSum / KERNEL_DIVISOR;
                int g = greenSum / KERNEL_DIVISOR;
                int b = blueSum / KERNEL_DIVISOR;

                r = clamp(r, 0, 255);
                g = clamp(g, 0, 255);
                b = clamp(b, 0, 255);
                // this part made me want to blow my brains out, << shifts to the left so the new rgb value is properly formatted and | combines them so theyre not overwriting each other
                int newRGB = (r << 16) | (g << 8) | b;
                output.setRGB(x, y, newRGB);
            }
        }

        return output;
    }

    // helper function which i needed help with because i had no idea why it wasnt working
    private int clamp(int value, int min, int max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
