package com.mrf.stock.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mrf.stock.exception.DataAccessException;
import com.mrf.stock.model.JsonData;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe JSON data utility for reading and writing stock data.
 * Uses ReadWriteLock for concurrent read access and exclusive write access.
 */
@Component
public class JsonUtil {
    private final ObjectMapper objectMapper;
    private final String dataFilePath;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public JsonUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // Data files are loaded from classpath resources during application startup
        // At runtime, they are copied to a working directory
        this.dataFilePath = System.getProperty("user.dir") + "/data/mrf_2024.json";
    }

    /**
     * Reads the JSON data file with read lock for thread-safety.
     * Multiple threads can read simultaneously.
     *
     * @return JsonData object parsed from the JSON file
     * @throws DataAccessException if file cannot be read or parsed
     */
    public JsonData read() {
        lock.readLock().lock();
        try {
            File file = new File(dataFilePath);
            if (!file.exists() || !file.canRead()) {
                throw new DataAccessException("Data file not readable: " + dataFilePath);
            }

            return objectMapper.readValue(file, JsonData.class);
        } catch (IOException e) {
            throw new DataAccessException("Failed to read data file", e);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Writes the JSON data file with write lock for exclusive thread-safe access.
     * Only one write operation can occur at a time, and no reads during write.
     *
     * @param data JsonData object to write
     * @throws DataAccessException if file cannot be written
     */
    public void write(JsonData data) {
        lock.writeLock().lock();
        try {
            File file = new File(dataFilePath);
            File directory = file.getParentFile();

            if (directory != null && !directory.exists()) {
                if (!directory.mkdirs()) {
                    throw new DataAccessException("Failed to create data directory");
                }
            }

            // Atomic write: write to temp file then rename
            File tempFile = File.createTempFile("tmp_mrf_", ".json", directory);
            try {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(tempFile, data);

                // Atomic rename
                if (!tempFile.renameTo(file)) {
                    throw new DataAccessException("Failed to write data file (rename failed)");
                }
            } catch (Exception e) {
                tempFile.delete();
                throw e;
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to write data file", e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Finds the index of a stock by month in the company's stocks list.
     *
     * @param stocks list of stocks
     * @param month the month to search for
     * @return index of the stock or -1 if not found
     */
    public int findStockIndex(java.util.List<com.mrf.stock.model.Stock> stocks, String month) {
        if (stocks == null) {
            return -1;
        }
        for (int i = 0; i < stocks.size(); i++) {
            if (stocks.get(i).getMonth() != null && stocks.get(i).getMonth().equals(month)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Initialize data directory and copy bundled data if not exists.
     * Called during application startup.
     */
    public void initializeDataDirectory() {
        try {
            Path dataDir = Paths.get(System.getProperty("user.dir"), "data");
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }

            // If data file doesn't exist, copy from classpath
            Path dataFile = dataDir.resolve("mrf_2024.json");
            if (!Files.exists(dataFile)) {
                try {
                    byte[] resourceData = getClass().getClassLoader()
                            .getResourceAsStream("data/mrf_2024.json").readAllBytes();
                    Files.write(dataFile, resourceData);
                } catch (Exception e) {
                    // Resource might not be available, create empty structure
                    JsonData emptyData = new JsonData();
                    write(emptyData);
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to initialize data directory", e);
        }
    }
}
