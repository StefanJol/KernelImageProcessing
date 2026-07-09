package Filters;

import java.awt.image.BufferedImage;

public class Mirror {
    private BufferedImage output;

    public BufferedImage apply(BufferedImage image) {

        // process pixels here
        int width = image.getWidth();
        int height = image.getHeight();

        // mirroring didnt work so i had to see why and apparently it was the image type??
        output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // mirror horizontally
                output.setRGB(width - 1 - x, y, image.getRGB(x, y));
            }
        }
        return output;
    }
}
