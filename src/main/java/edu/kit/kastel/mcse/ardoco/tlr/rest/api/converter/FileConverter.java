/* Licensed under MIT 2025-2026. */
package edu.kit.kastel.mcse.ardoco.tlr.rest.api.converter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import edu.kit.kastel.mcse.ardoco.tlr.rest.api.exception.FileConversionException;
import edu.kit.kastel.mcse.ardoco.tlr.rest.api.exception.FileNotFoundException;

/**
 * This is a utility class for converting files and handling file-related operations.
 * It provides methods to convert files to byte arrays, convert multipart files to regular files,
 * and detect character encoding in files.
 */
public final class FileConverter {

    private FileConverter() {
    }

    /**
     * Converts a list of {@link File} objects to a single byte array.
     * It reads the contents of each file in the list and concatenates them into a single byte array.
     *
     * @param files the list of {@link File} objects to convert to a byte array
     * @return a byte array representing the concatenated contents of all files
     * @throws FileConversionException if an error occurs during file reading or conversion
     * @throws FileNotFoundException   if the provided file list is empty
     */
    public static byte[] convertFilesToByte(List<File> files) throws FileConversionException, FileNotFoundException {
        if (files.isEmpty()) {
            throw new FileNotFoundException("File list is empty");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        for (File file : files) {
            try {
                byte[] bytes = Files.readAllBytes(file.toPath());
                outputStream.write(bytes);
            } catch (IOException e) {
                throw new FileConversionException("Error occurred while transferring the file with name " + file.getName() + " to Bytes: " + e.getMessage(), e);
            }
        }
        return outputStream.toByteArray();
    }

    /**
     * Converts a {@link MultipartFile} to a {@link File} object.
     * If the multipart file is empty or null, an exception is thrown.
     * Otherwise, the file is saved in the system’s temporary directory.
     *
     * @param multipartFile the {@link MultipartFile} to convert
     * @return a {@link File} object containing the contents of the {@link MultipartFile}
     * @throws FileNotFoundException   if the file is empty or null
     * @throws FileConversionException if an error occurs during file conversion
     */
    public static File convertMultipartFileToFile(MultipartFile multipartFile) throws FileNotFoundException, FileConversionException {
        return convertMultipartFileToFile(multipartFile, Path.of(System.getProperty("java.io.tmpdir")));
    }

    /**
     * Converts a {@link MultipartFile} to a {@link File} in the given directory, keeping the original file name.
     * Only the name part of the original file name is used, so the file cannot end up outside the directory.
     *
     * @param multipartFile the {@link MultipartFile} to convert
     * @param directory     the directory to store the file in; created if it does not exist
     * @return a {@link File} object containing the contents of the {@link MultipartFile}
     * @throws FileNotFoundException   if the file is empty
     * @throws FileConversionException if the file is null, has no usable name, or cannot be written
     */
    public static File convertMultipartFileToFile(MultipartFile multipartFile, Path directory) throws FileNotFoundException, FileConversionException {
        if (multipartFile == null) {
            throw new FileConversionException("Multipart file is null.");
        }

        if (multipartFile.isEmpty()) {
            throw new FileNotFoundException("The file with name " + multipartFile.getOriginalFilename() + " is empty.");
        }

        try {
            Path target = getFilePath(multipartFile, directory);
            Files.createDirectories(directory);
            multipartFile.transferTo(target);
            return target.toFile();
        } catch (IOException e) {
            throw new FileConversionException("Error occurred while transferring the MultipartFile to File: " + e.getMessage(), e);
        }
    }

    private static Path getFilePath(MultipartFile multipartFile, Path directory) {
        String originalFilename = multipartFile.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new FileConversionException("Multipart file has no usable name.");
        }
        Path filename = Path.of(originalFilename).getFileName();
        if (filename == null) {
            throw new FileConversionException("Multipart file has no usable name.");
        }
        if (filename.toString().equals(".") || filename.toString().equals("..")) {
            throw new FileConversionException("Multipart file has an invalid name.");
        }
        return directory.resolve(filename);
    }
}
