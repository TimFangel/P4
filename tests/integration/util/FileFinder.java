package integration.util;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileFinder {

    public static List<String> listFilesForFolder(final File folder) {
        return listFilesForFolder(folder, "");
    }

    public static List<String> listFilesForFolder(final File folder, String fileExtension) {
        List<String> list = new ArrayList<>();

        // Read every file in directory
        for (final File fileEntry : folder.listFiles()) {
            if (fileEntry.isDirectory()) {
                list.addAll(listFilesForFolder(fileEntry, fileExtension));
            } else if (!fileEntry.getPath().endsWith(fileExtension)) {
                fail("Expected file with extension '" + fileExtension + "' but got '" + fileEntry.getPath() + "'.");
            } else {
                list.add(fileEntry.toPath().normalize().toString());
            }
        }

        return list;
    }
}
