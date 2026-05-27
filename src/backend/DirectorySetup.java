package backend;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import exception.DirectoryException;

import java.nio.file.Files;

public class DirectorySetup {
    static final String C_MAKE_FILE = "CMakeLists.txt";

    private DirectorySetup() {
    }

    /**
     * Delete folder and all its content recursively
     * 
     * @param folder folder as a path
     */
    public static void deleteDirectory(String folder) {
        deleteDirectory(new File(folder));
    }

    /**
     * Delete folder and all its content recursively
     * 
     * @param file folder as a file
     */
    public static void deleteDirectory(File file) {
        if (!file.exists()) {
            return;
        }

        if (file.isDirectory()) {
            File[] subfiles = file.listFiles();

            if (subfiles == null) {
                throw new DirectoryException("Could not list directory contents: " + file.getAbsolutePath());
            }

            // Recursively delete files and subdirectories
            for (File subfile : subfiles) {
                deleteDirectory(subfile);
            }
        }

        // Delete the file or now-empty directory (including the root)
        if (!file.delete()) {
            throw new DirectoryException("Could not delete file: " + file.getAbsolutePath());
        }
    }

    /**
     * Sets up the output folder including the 2 cmake files
     * 
     * @param outputFolder path for root folder of output
     * @param mainFolder   path for program (sub-)folder
     * @param name         project/file name
     * @throws IOException
     */
    public static void create(String outputFolder, String mainFolder, String name) throws IOException {
        createProjectSetup(outputFolder, name);
        createMainSetup(outputFolder, mainFolder, name);
    }

    /**
     * Creates setup of project for ESP-IDF
     * 
     * @param outputFolder path for output folder
     * @param name         project/file name
     * @throws IOException
     */
    private static void createProjectSetup(String outputFolder, String name) throws IOException {
        // Create path for cmake file
        Path path = Paths.get(outputFolder, C_MAKE_FILE);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            writer.write("cmake_minimum_required(VERSION 3.16)");
            writer.newLine();
            writer.newLine();

            // Include ESP-IDF tools
            writer.write("include($ENV{IDF_PATH}/tools/cmake/project.cmake)");
            writer.newLine();

            // Set project name
            writer.write("project(" + name + ")");
        }
    }

    /**
     * Creates setup of main file (the code) for ESP-IDF
     * 
     * @param outputFolder path for output folder
     * @param mainFolder   path for main (sub-)folder for main code
     * @param name         project/file name
     * @throws IOException
     */
    private static void createMainSetup(String outputFolder, String mainFolder, String name) throws IOException {
        // Create path for cmake file
        Path path = Paths.get(outputFolder, mainFolder, C_MAKE_FILE);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            // Create component to assembly file (compiled code)
            writer.write("idf_component_register(SRCS \"" + name + ".S\" INCLUDE_DIRS \".\")");
        }
    }
}
