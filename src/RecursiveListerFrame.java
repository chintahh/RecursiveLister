import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;

/**
 * Swing window with a title, a Start button that asks for a folder, a Quit button and a
 * scrolling text area that shows every file below the chosen folder.
 */
public class RecursiveListerFrame extends JFrame
{
    private final JButton startButton = new JButton("Start");
    private final JButton quitButton = new JButton("Quit");
    private final JTextArea listArea = new JTextArea(22, 70);
    private final JLabel statusLabel = new JLabel("Click Start and choose a folder to list.");

    public RecursiveListerFrame()
    {
        super("Recursive File Lister");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                confirmQuit();
            }
        });

        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        add(title, BorderLayout.NORTH);

        listArea.setEditable(false);
        listArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(listArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Files"));
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        buttons.add(startButton);
        buttons.add(quitButton);
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        startButton.addActionListener(e -> chooseFolder());
        quitButton.addActionListener(e -> confirmQuit());

        pack();
        setLocationRelativeTo(null);
    }

    /** Shows a folders-only chooser and lists the folder the user picks. */
    private void chooseFolder()
    {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        chooser.setDialogTitle("Choose a folder to list");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setApproveButtonText("List This Folder");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            listFolder(chooser.getSelectedFile());
        }
    }

    /**
     * Lists a folder in the text area. The work runs on a background thread so the window stays
     * responsive; lines are added to the text area as they are found.
     *
     * @param folder the folder to list
     */
    void listFolder(File folder)
    {
        listArea.setText("");
        startButton.setEnabled(false);
        statusLabel.setText("Listing " + folder.getPath() + " ...");

        SwingWorker<Void, String> worker = new SwingWorker<>()
        {
            private FileLister lister;

            @Override
            protected Void doInBackground()
            {
                lister = new FileLister(line -> publish(line));
                lister.list(folder);
                return null;
            }

            @Override
            protected void process(List<String> lines)
            {
                for (String line : lines)
                {
                    listArea.append(line + "\n");
                }
            }

            @Override
            protected void done()
            {
                startButton.setEnabled(true);
                listArea.setCaretPosition(0);
                try
                {
                    get();
                    statusLabel.setText("Done: " + lister.getFileCount() + " files in "
                            + lister.getFolderCount() + " sub-folders of " + folder.getPath());
                }
                catch (Exception e)
                {
                    statusLabel.setText("Could not list the folder: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void confirmQuit()
    {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }
}
