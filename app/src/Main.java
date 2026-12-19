import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.event.WindowEvent;

public class Main {
  private static JFrame window;
  private static JPanel mainPanel;
  private static JLayeredPane paneOfContent;
  private static Pages currentPage = Pages.HOME_PAGE;
  private static JPanel contextPanel;
  private static JPanel popupPanel;
  
  private static final Dimension DEFAULT_WINDOW_SIZE = new Dimension(1100, 700);

  public static void main(String[] args) {

    // Initialize configs
    Settings.GetSettingsFromSettingsfile();
    CustomTheme.ReadThemesFromThemefile();
    TranslateModule.Load();

    // MockData.makeMockData();

    // Load window
    SwingUtilities.invokeLater(new Runnable() {
      public void run() { showWindow(); }
    });
  }

  private static void showWindow() {
    //Window Setup
    window = new JFrame("Ordex");
    
    // Application logo
    ImageIcon logo = new ImageIcon("resources/logo.png");
    window.setIconImage(logo.getImage());

    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    window.setLocationRelativeTo(null);

    // Activate Shortcut Listener
    KeyboardShortcuts.Initialize();

    // Main Panel
    mainPanel = new JPanel(new BorderLayout(0,0));
    
    // JLayeredPane with the content with contextPanel and popupPanel
    paneOfContent = new JLayeredPane();
    
    // Initializing popup- & contextPanel, children of paneOfContent
    contextPanel  = new JPanel(new BorderLayout());
    popupPanel    = new JPanel(new BorderLayout());
    popupPanel.setBackground(new Color(0,0,0,25));
    popupPanel.setVisible(false);
    
    // TEMPORARY FIX TO NOT INTERACT THROUGH POPUPPANEL
    popupPanel.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {System.out.println("popupPanel clicked");}
    });

    // Add Default content to contextPanel
    EventQueue.invokeLater(() -> { 
      PageSwitcher.switchPage(Pages.HOME_PAGE);
    });

    // Popup- and contextPanel added to parent paneOfContent
    paneOfContent.add(contextPanel, JLayeredPane.DEFAULT_LAYER);
    paneOfContent.add(popupPanel  , JLayeredPane.POPUP_LAYER);

    // paneOfContent added to parent mainPanel
    mainPanel.add(paneOfContent, BorderLayout.CENTER);

    // Buttons for switching page
    PageButtons pageButtons = PageButtons.MakeInstance();
    mainPanel.add(pageButtons, BorderLayout.SOUTH);

    //Draw to window
    window.add(mainPanel);

    window.setExtendedState(JFrame.MAXIMIZED_BOTH);

    // Resize main on window resize
    window.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        contextPanel.setBounds(0, 0, paneOfContent.getWidth(), paneOfContent.getHeight());
        popupPanel.setBounds(0, 0, paneOfContent.getWidth(), paneOfContent.getHeight()-1);
        window.revalidate();
        window.repaint();
      }
    });

    // Start by resizing
    EventQueue.invokeLater(() -> {
      contextPanel.setBounds(0, 0, paneOfContent.getWidth(), paneOfContent.getHeight());
      popupPanel.setBounds(0, 0, paneOfContent.getWidth(), paneOfContent.getHeight()-1);
      window.pack();
      window.setSize(DEFAULT_WINDOW_SIZE);
      window.setVisible(true);
    });
  }

  public static Pages GetCurrentPage() {
    return currentPage;
  }
  public static void SetCurrentPage(Pages page) {
    currentPage = page;
  }
  public static JPanel GetContextPanel() {
    return contextPanel;
  }
  public static JPanel GetPopupPanel() {
    return popupPanel;
  }
  public static void ReloadWindow() {
    window.revalidate();
    window.repaint();
  }
}
