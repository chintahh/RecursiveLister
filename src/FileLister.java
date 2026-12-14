import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;

/**
 * Lists a folder and everything inside it, recursively.
 * <p>
 * The recursive method {@link #list(File, int)} works like this: a plain file is the terminal
 * case (it is displayed and the method returns); a folder is displayed, and then the method
 * calls itself on every item inside the folder. Each line is passed to a Consumer, so the same
 * code can feed a text area, the console or a test.
 */
public class FileLister
{
    private static final String INDENT = "    ";

    private final Consumer<String> output;
    private int fileCount = 0;
    private int folderCount = 0;

    /**
     * Creates a lister.
     *
     * @param output receives each line of the listing, without a line break
     */
    public FileLister(Consumer<String> output)
    {
        this.output = output;
    }

    /** @return the number of files listed so far */
    public int getFileCount()
    {
        return fileCount;
    }

    /** @return the number of sub-folders listed so far (the starting folder is not counted) */
    public int getFolderCount()
    {
        return folderCount;
    }

    /**
     * Lists the starting folder and everything below it, and resets the counts first.
     *
     * @param start the folder (or file) to list
     * @throws IllegalArgumentException if start does not exist
     */
    public void list(File start)
    {
        if (!start.exists())
        {
            throw new IllegalArgumentException(start + " does not exist");
        }
        fileCount = 0;
        folderCount = 0;
        list(start, 0);
    }

    /**
     * The recursive step.
     * <ul>
     *   <li>Terminal case: a file is displayed and the method returns.</li>
     *   <li>Recursive case: a folder is displayed, then this method is called for each item in it.</li>
     * </ul>
     * Folders come before files, each group in alphabetical order. A folder that cannot be read is
     * reported and skipped. A symbolic link to a folder is shown but not followed, so a link that
     * points back up the tree cannot make the recursion run forever.
     *
     * @param item  the file or folder to list
     * @param depth how many folders deep this item is (the starting folder is 0); sets the indent
     */
    private void list(File item, int depth)
    {
        String indent = INDENT.repeat(depth);

        if (!item.isDirectory())
        {
            // terminal case: a plain file
            output.accept(indent + item.getName());
            fileCount++;
            return;
        }

        if (depth > 0)
        {
            folderCount++;
        }
        boolean isLink = Files.isSymbolicLink(item.toPath());
        String name = depth == 0 ? item.getPath() : item.getName();
        output.accept(indent + name + "/" + (isLink ? "  (link, not followed)" : ""));
        if (isLink)
        {
            return;
        }

        File[] children = item.listFiles();
        if (children == null)
        {
            output.accept(indent + INDENT + "(cannot read this folder)");
            return;
        }
        Arrays.sort(children, Comparator
                .comparing((File f) -> !f.isDirectory())
                .thenComparing(f -> f.getName().toLowerCase())
                .thenComparing(File::getName));

        for (File child : children)
        {
            list(child, depth + 1);   // recursive call
        }
    }
}
