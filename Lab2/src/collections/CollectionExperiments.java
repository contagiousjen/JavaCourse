package collections;

import Model.Helper.RandomUniversityFactory;
import Model.University;
import logging.MessageHandler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class CollectionExperiments {
    private static final int[] SIZES = {10, 100, 1000, 10_000, 100_000};
    private static final SimpleDateFormat TIMESTAMP = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");

    private final ViewAdapter view;

    public CollectionExperiments(ViewAdapter view) {
        this.view = view;
    }

    public void run() {
        Path logDir = resolveLogDir();
        view.showCollectionHeader(logDir.toAbsolutePath().toString());
        Random random = new Random();
        int logCount = 0;
        for (int size : SIZES) {
            runOne("ArrayList", new ArrayList<>(), size, logDir, random);
            runOne("LinkedList", new LinkedList<>(), size, logDir, random);
            logCount += 2;
        }
        view.showCollectionDone(logCount);
    }

    private void runOne(
            String collectionName,
            List<University> list,
            int size,
            Path logDir,
            Random random) {
        Path logFile = logDir.resolve(collectionName.toLowerCase() + "_" + size + ".log");
        MessageHandler messages = new MessageHandler(logFile);
        messages.open();
        view.showCollectionRun(collectionName, size);

        OperationTimes addTimes = new OperationTimes();
        OperationTimes removeTimes = new OperationTimes();
        RandomUniversityFactory factory = new RandomUniversityFactory(new Random(random.nextLong()));

        messages.info("Start program: " + TIMESTAMP.format(new Date()));
        messages.info(collectionName);

        for (int i = 0; i < size; i++) {
            University university;
            try {
                university = factory.next();
            } catch (RuntimeException e) {
                messages.error("Ошибка генерации University при add, ID = " + (i + 1), e);
                continue;
            }
            long started = System.nanoTime();
            try {
                list.add(university);
            } catch (RuntimeException e) {
                messages.error("Ошибка add, ID = " + (i + 1), e);
                continue;
            }
            long elapsed = System.nanoTime() - started;
            addTimes.add(elapsed);
            messages.info("add, ID = " + (i + 1) + ", " + elapsed);
        }

        messages.info("addTotalCount = " + addTimes.count());
        messages.info("addTotalTime = " + addTimes.total());
        messages.info("addMedianTime = " + addTimes.mean());

        int removeCount = Math.max(1, size / 10);
        List<Integer> indices = randomUniqueIndices(list.size(), removeCount, random);
        for (int index : indices) {
            long started = System.nanoTime();
            try {
                list.remove(index);
            } catch (RuntimeException e) {
                messages.error("Ошибка remove, ID = " + (index + 1), e);
                continue;
            }
            long elapsed = System.nanoTime() - started;
            removeTimes.add(elapsed);
            messages.info("remove, ID = " + (index + 1) + ", " + elapsed);
        }

        messages.info("removeTotalCount = " + removeTimes.count());
        messages.info("removeTotalTime = " + removeTimes.total());
        messages.info("Finish program: " + TIMESTAMP.format(new Date()));
        messages.close();

        view.showCollectionLogWritten(logFile.toAbsolutePath().toString(), messages.getErrorCount());
    }

    private static List<Integer> randomUniqueIndices(int size, int count, Random random) {
        int actual = Math.min(count, size);
        Set<Integer> unique = new HashSet<>();
        while (unique.size() < actual) {
            unique.add(random.nextInt(size));
        }
        List<Integer> indices = new ArrayList<>(unique);
        indices.sort(Comparator.reverseOrder());
        return indices;
    }

    private static Path resolveLogDir() {
        Path cwd = Path.of(System.getProperty("user.dir"));
        Path nested = cwd.resolve("Lab2");
        if (Files.isDirectory(nested.resolve("src"))) {
            return nested.resolve("logs");
        }
        return cwd.resolve("logs");
    }

    public interface ViewAdapter {
        void showCollectionHeader(String logDir);

        void showCollectionRun(String collectionName, int size);

        void showCollectionLogWritten(String path, int errorCount);

        void showCollectionDone(int logCount);
    }
}
