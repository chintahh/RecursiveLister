import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class RecursiveListerRunner
{
    public static void main(String[] args)
    {
        try
        {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
            {
                if ("Nimbus".equals(info.getName()))
                {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        }
        catch (Exception e)
        {
            // keep the default look and feel
        }
        SwingUtilities.invokeLater(() -> new RecursiveListerFrame().setVisible(true));
    }
}
