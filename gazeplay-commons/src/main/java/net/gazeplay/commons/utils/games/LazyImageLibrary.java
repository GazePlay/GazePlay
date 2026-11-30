package net.gazeplay.commons.utils.games;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import javafx.scene.image.Image;
import net.gazeplay.commons.random.ReplayablePseudoRandom;
import net.gazeplay.commons.utils.RuntimeExecutionException;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Image library of the image files of a directory, loaded when drawn (the last 10 are kept in a cache).
 */
public class LazyImageLibrary extends AbstractImageLibrary {

    private final Cache<Integer, Image> imageCache = CacheBuilder.newBuilder().maximumSize(10).weakValues().build();

    private final List<File> allFiles;

    /**
     * Creates the library of the image files of a folder, drawn with a random generator.
     */
    public LazyImageLibrary(File directoryFile, ReplayablePseudoRandom randomGenerator) {
        this(ImageUtils.listImageFiles(directoryFile), null, randomGenerator);
    }

    /**
     * Creates the library of the image files of a folder, drawn with a random generator; the images of {@code
     * defaultImageLibrary} are used when the folder has none.
     */
    public LazyImageLibrary(File directoryFile, ImageLibrary defaultImageLibrary, ReplayablePseudoRandom randomGenerator) {
        this(ImageUtils.listImageFiles(directoryFile), defaultImageLibrary, randomGenerator);
    }

    /**
     * Creates the library of image files given, without fallback nor random generator.
     */
    public LazyImageLibrary(List<File> allFiles) {
        this.allFiles = allFiles;
        setFallbackImageLibrary(null);
    }

    /**
     * Creates the library of image files given, drawn with a random generator; the images of {@code
     * defaultImageLibrary} are used when there are none.
     */
    public LazyImageLibrary(List<File> allFiles, ImageLibrary defaultImageLibrary, ReplayablePseudoRandom randomGenerator) {
        this.allFiles = allFiles;
        setFallbackImageLibrary(defaultImageLibrary);
        setRandomGenerator(randomGenerator);
    }

    @Override
    public int getImagesCount() {
        return allFiles.size();
    }

    @Override
    protected Image loadImageAtIndex(int index) {
        try {
            return imageCache.get(index, () -> {
                File file = allFiles.get(index);
                return ImageUtils.loadImage(file);
            });
        } catch (ExecutionException e) {
            throw new RuntimeExecutionException(e);
        }
    }
}
