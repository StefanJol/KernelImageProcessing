package Engine;

import Filters.Blur;
import Filters.EdgeDetection;
import Filters.Mirror;
import Filters.Sharpen;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Engine {
    Blur blur;
    EdgeDetection edgeDetection;
    Mirror mirror;
    Sharpen sharpen;
    public Engine(String type, int[] order, String filepath) {

        long startTime = System.currentTimeMillis(); // start timer



        switch (type) {
            case "image" -> {
                // grabbing the image
                BufferedImage image;


                try {
                    image = ImageIO.read(new File(filepath));
                } catch (IOException e) {
                    throw new RuntimeException("Failed to load image");
                }

                for (int step = 1; step <= 4; step++) {
                    if (order[0] == step) {
                        image = new Blur().apply(image);
                    }
                    if (order[1] == step) {
                        image = new EdgeDetection().apply(image);
                    }
                    if (order[2] == step) {
                      //  System.out.println("Applying Mirror filter...");
                        image = new Mirror().apply(image);
                    }
                    if (order[3] == step) {
                        image = new Sharpen().apply(image);
                    }
                }

                // Save result

                File inputFile = new File(filepath);
                // Build file name based on order
                StringBuilder filtersApplied = new StringBuilder();

                for (int step = 1; step <= 4; step++) {
                    if (order[0] == step) filtersApplied.append("_blur");
                    if (order[1] == step) filtersApplied.append("_edge");
                    if (order[2] == step) filtersApplied.append("_mirror");
                    if (order[3] == step) filtersApplied.append("_sharpen");
                }

                // name before adding filters
                String originalName = inputFile.getName();
                int dotIndex = originalName.lastIndexOf('.'); // i needed chatgpt here i had no idea how to do this
                if (dotIndex != -1) {
                    originalName = originalName.substring(0, dotIndex);
                }

                // create output directory
                File outputDir = new File("src/Processed images");
                if (!outputDir.exists()) {
                    outputDir.mkdirs();
                }

                // Final output file
                File outputFile = new File(
                        outputDir,
                        originalName + filtersApplied + ".png"
                );

                try {
                    ImageIO.write(image, "png", outputFile);

                } catch (IOException e) {
                    throw new RuntimeException("Failed to save image");
                }





            }
            case "folder" -> {


                File folder = new File(filepath);  // making an array of the images
                File[] files = folder.listFiles((dir, name) -> {
                    String lower = name.toLowerCase(); // this i needed help with because i had no idea why it wasnt working, but it just makes them lowercase and chosoes files with the end extension
                    return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
                });

                if (files != null) {
                    for (File inputFile : files) {
                        BufferedImage image;
                        try {
                            image = ImageIO.read(inputFile);
                        } catch (IOException e) {
                            System.out.println("Failed to load image: " + inputFile.getName());
                            continue;
                        }

                        for (int step = 1; step <= 4; step++) {
                            if (order[0] == step) image = new Blur().apply(image);
                            if (order[1] == step) image = new EdgeDetection().apply(image);
                            if (order[2] == step) {
                              //  System.out.println("Applying Mirror filter...");
                                image = new Mirror().apply(image);
                            }
                            if (order[3] == step) image = new Sharpen().apply(image);
                        }

                        // Build file name based on order
                        StringBuilder filtersApplied = new StringBuilder();
                        for (int step = 1; step <= 4; step++) {
                            if (order[0] == step) filtersApplied.append("_blur");
                            if (order[1] == step) filtersApplied.append("_edge");
                            if (order[2] == step) filtersApplied.append("_mirror");
                            if (order[3] == step) filtersApplied.append("_sharpen");
                        }

                        String originalName = inputFile.getName();
                        int dotIndex = originalName.lastIndexOf('.');
                        if (dotIndex != -1) originalName = originalName.substring(0, dotIndex);

                        File outputDir = new File("src/Processed images");
                        if (!outputDir.exists()) outputDir.mkdirs();

                        File outputFile = new File(outputDir, originalName + filtersApplied + ".png");
                        try {
                            ImageIO.write(image, "png", outputFile);
                        } catch (IOException e) {
                            System.out.println("Failed to save image: " + inputFile.getName());
                        }
                    }
                }

            }



        }
        long endTime = System.currentTimeMillis(); // time when done with process
        System.out.println("Processing time: " + (endTime - startTime) + " ms");
    }


}
