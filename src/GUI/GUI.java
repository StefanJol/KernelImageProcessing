package GUI;

import Engine.Engine;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.*;
import java.io.File;
import java.lang.reflect.Array;
import java.util.Arrays;

public class GUI extends JFrame {

    // declaring buttons
    private JButton imageBtn;
    private JButton folderBtn;
    private JButton Process;
    JTextField blurField = new JTextField(5);
    JTextField edgeField = new JTextField(5);
    JTextField mirrorField = new JTextField(5);
    JTextField sharpenField = new JTextField(5);

    private String filepath;
    public int[] kernelOrder = new int[4];
    public boolean oneImage = false;
    public boolean folderOfImages = false;

    int blurValue = 0;
    JLabel blurLabel = new JLabel("Blur Order");
    int edgeValue = 0;
    JLabel edgeLabel = new JLabel("Edge Order");
    int mirrorValue = 0;
    JLabel mirrorLabel = new JLabel("Mirror Order");
    int sharpenValue = 0;
    JLabel sharpenLabel = new JLabel("Sharpen Order");

    // constructor, creating basic window
    public GUI(){
        //creating the window for the program
        setSize(700,120);
        setTitle("Enter filter order (1–4). Use 0 to disable a filter. Values must be unique.");
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setVisible(true);

        // Creating buttons needed here
        imageBtn = new JButton("Select Image");
        folderBtn = new JButton("Select Folder");
        Process = new JButton("Process");

        // panels creation
        JPanel ButtonPanel = new JPanel(new GridLayout(1, 3, 10, 5));
        JPanel FilterPanel = new JPanel(new GridLayout(2, 4, 10, 5));
        // adding buttons
        ButtonPanel.add(imageBtn);
        ButtonPanel.add(folderBtn);
        ButtonPanel.add(Process);


        // labels row
        FilterPanel.add(blurLabel);
        FilterPanel.add(edgeLabel);
        FilterPanel.add(mirrorLabel);
        FilterPanel.add(sharpenLabel);

        // text fields row
        FilterPanel.add(blurField);
        FilterPanel.add(edgeField);
        FilterPanel.add(mirrorField);
        FilterPanel.add(sharpenField);

        //adding button listeners
        addButtonListeners();
        //adding panel
        add(ButtonPanel, BorderLayout.NORTH);
        add(FilterPanel, BorderLayout.CENTER);
        //refresh
        revalidate();
        repaint();
        //
    }

    private void addButtonListeners() {

        imageBtn.addActionListener(e -> selectImage());

        folderBtn.addActionListener(e -> selectFolder());

        Process.addActionListener(e -> Compute());
    }

    private void Compute() {
        imageBtn.setEnabled(true);
        folderBtn.setEnabled(true);


        boolean isValid = true;

        try {
            String blurText = blurField.getText().trim();
            String edgeText = edgeField.getText().trim();
            String mirrorText = mirrorField.getText().trim();
            String sharpenText = sharpenField.getText().trim();


            // just in case theyre 0, because my previous format of just having the initial values be 0 didnt work
            blurValue = blurText.isEmpty() ? 0 : Integer.parseInt(blurText);
            edgeValue = edgeText.isEmpty() ? 0 : Integer.parseInt(edgeText);
            mirrorValue = mirrorText.isEmpty() ? 0 : Integer.parseInt(mirrorText);
            sharpenValue = sharpenText.isEmpty() ? 0 : Integer.parseInt(sharpenText);

            // check if the ranges are correct
            if (blurValue < 0 || blurValue > 4) {
                System.out.println("Enter a number between 0 and 4 in blur field");

            }
            if (edgeValue < 0 || edgeValue > 4) {
                System.out.println("Enter a number between 0 and 4 in edge field");
            }
            if (mirrorValue < 0 || mirrorValue > 4) {
                System.out.println("Enter a number between 0 and 4 in mirror field");
            }
            if (sharpenValue < 0 || sharpenValue > 4) {
                System.out.println("Enter a number between 0 and 4 in sharpen field");
            }
            /// ORDERING THE KERNELS IN THE ARRAY
            kernelOrder[0] = blurValue;
            kernelOrder[1] = edgeValue;
            kernelOrder[2] = mirrorValue;
            kernelOrder[3] = sharpenValue;
            ///// Ordering the array


            // checking if there are duplicates in the order
            for (int i = 0; i < kernelOrder.length; i++) {
                if (kernelOrder[i] == 0) continue;

                for (int j = i + 1; j < kernelOrder.length; j++) {
                    if (kernelOrder[i] == kernelOrder[j] && kernelOrder[j] != 0) {
                        isValid = false;
                        break;
                    }
                }
            }

            if (!isValid) {
                System.out.println("Error: filter order values must be unique (except 0).");
            }
            /////

        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
        }

            // Sending the Order off so the program can now do the work finally
            if (isValid && oneImage) {
                new Engine("image", kernelOrder, filepath);
            }
            if (isValid && folderOfImages) {
                // send it for an entire folder of images to be processed
                new Engine("folder", kernelOrder, filepath);
            }
    }


    private void selectImage() {
        JFileChooser chooser = new JFileChooser();
        // make sure its proper file type
        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Image files", "jpg", "jpeg", "png"
                )
        );

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = chooser.getSelectedFile();
        if (selectedFile == null) return; // extra safe shit

        // set filepath to the image
        filepath = selectedFile.getAbsolutePath();

        // validate image i needaed help here from chatgpt this made me want to blow my shit smooth off
        try {
            if (javax.imageio.ImageIO.read(selectedFile) == null) {
                throw new Exception();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a valid image file.",
                    "Invalid File",
                    JOptionPane.ERROR_MESSAGE
            );
            imageBtn.setEnabled(true);
            folderBtn.setEnabled(true);


        }

        // finally checked file
        System.out.println(selectedFile.getAbsolutePath());
        oneImage = true;
        folderOfImages = false;
        folderBtn.setEnabled(false);
    }





    private void selectFolder() {
        //choose path
        JFileChooser chooser = new JFileChooser();

        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return; // do not accpet bad files although i dont think its possible with the directories
        }

        chooser.setAcceptAllFileFilterUsed(false);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = chooser.getSelectedFile();

            System.out.println(selectedFolder.getAbsolutePath());




            // store path
            filepath = selectedFolder.getAbsolutePath();
            //disable img
            folderOfImages = true;
            oneImage = false;
            imageBtn.setEnabled(false);
        }






    }
}
