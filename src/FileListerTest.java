import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeNoException;

public class FileListerTest
{
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File root;
    private List<String> lines;
    private FileLister lister;

    @Before
    public void setUp() throws IOException
    {
        // project/
        //     empty/
        //     sub/
        //         deeper/
        //             c.txt
        //         b.txt
        //     a.txt
        root = tmp.newFolder("project");
        new File(root, "empty").mkdir();
        File sub = new File(root, "sub");
        sub.mkdir();
        File deeper = new File(sub, "deeper");
        deeper.mkdir();
        new File(root, "a.txt").createNewFile();
        new File(sub, "b.txt").createNewFile();
        new File(deeper, "c.txt").createNewFile();

        lines = new ArrayList<>();
        lister = new FileLister(lines::add);
    }

    @Test
    public void testListsEverythingRecursivelyWithIndentation()
    {
        lister.list(root);
        // the first line is the path of the starting folder, so compare the rest
        List<String> expected = Arrays.asList(
                "    empty/",
                "    sub/",
                "        deeper/",
                "            c.txt",
                "        b.txt",
                "    a.txt");
        assertTrue(lines.get(0).endsWith("project/"));
        assertEquals(expected, lines.subList(1, lines.size()));
    }

    @Test
    public void testCounts()
    {
        lister.list(root);
        assertEquals(3, lister.getFileCount());
        assertEquals(3, lister.getFolderCount());   // empty, sub, deeper (not the starting folder)
    }

    @Test
    public void testEmptyFolder()
    {
        lister.list(new File(root, "empty"));
        assertEquals(1, lines.size());
        assertEquals(0, lister.getFileCount());
        assertEquals(0, lister.getFolderCount());
    }

    @Test
    public void testSingleFileIsTheTerminalCase()
    {
        lister.list(new File(root, "a.txt"));
        assertEquals(Arrays.asList("a.txt"), lines);
        assertEquals(1, lister.getFileCount());
    }

    @Test
    public void testCountsResetOnEachCall()
    {
        lister.list(root);
        lister.list(root);
        assertEquals(3, lister.getFileCount());
        assertEquals(3, lister.getFolderCount());
    }

    @Test
    public void testFoldersComeBeforeFilesAndNamesAreSortedIgnoringCase() throws IOException
    {
        File dir = tmp.newFolder("sorted");
        new File(dir, "banana.txt").createNewFile();
        new File(dir, "Apple.txt").createNewFile();
        new File(dir, "zeta").mkdir();
        new File(dir, "Alpha").mkdir();
        lister.list(dir);
        assertEquals(Arrays.asList("    Alpha/", "    zeta/", "    Apple.txt", "    banana.txt"),
                lines.subList(1, lines.size()));
    }

    @Test
    public void testSymbolicLinkToFolderIsNotFollowed() throws IOException
    {
        File dir = tmp.newFolder("withlink");
        File target = new File(dir, "real");
        target.mkdir();
        new File(target, "inside.txt").createNewFile();
        try
        {
            // a link that points back up the tree would recurse forever if it were followed
            Files.createSymbolicLink(new File(dir, "loop").toPath(), dir.toPath());
        }
        catch (UnsupportedOperationException | IOException e)
        {
            assumeNoException(e);
        }
        lister.list(dir);
        assertTrue(lines.contains("    loop/  (link, not followed)"));
        assertEquals(1, lister.getFileCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMissingFolderRejected()
    {
        lister.list(new File(root, "does-not-exist"));
    }
}
