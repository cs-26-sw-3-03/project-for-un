import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class FilterPanel extends JPanel {
    private static FilterPanel INSTANCE;

    public void OpenFilterBox() {
        OpenFilterBoxInvisible();
        Main.window.revalidate();
        Main.window.repaint();
    }
    
    public void OpenFilterBoxInvisible() {
        if(FilterBox.GetInstance() != null)
            remove(FilterBox.GetInstance());
        add(FilterBox.MakeOrGetInstance(), BorderLayout.CENTER);
    }
    
    public void ReloadFilterBox() {
        if(FilterBox.GetInstance() != null)
            remove(FilterBox.GetInstance());
        add(FilterBox.MakeInstance(), BorderLayout.CENTER);
        Main.window.revalidate();
        Main.window.repaint();
    }
    
    public void CloseFilterBox() {
        if(FilterBox.GetInstance() == null)
            return;
        remove(FilterBox.GetInstance());
        FilterBox.DeleteInstance();
        Main.window.revalidate();
        Main.window.repaint();
    }
    
    public void ToggleFilterBox() {
        if(FilterBox.GetInstance() == null)
            ReloadFilterBox();
        else
            CloseFilterBox();
    }
    
    
    public static FilterPanel MakeInstance() {
        return INSTANCE = new FilterPanel();
    }
    
    public static void DeleteInstance() {
        INSTANCE = null;
    }
    
    public static FilterPanel GetInstance() {
        return INSTANCE;
    }
    
    public static FilterPanel MakeOrGetInstance() {
        if(INSTANCE == null)
            INSTANCE = new FilterPanel();
        return INSTANCE;
    }
    
    public void SwitchPreset(final int i) {
        FilterManager.GetInstance().SwitchPreset(i);
        //Repaint the filter panel
        HomePage.GetInstance().ReloadFilterPanel();
        //The new filter panel defaults to the old filter box, so makes it sure reloads
        if(FilterBox.GetInstance() != null)
            FilterPanel.GetInstance().ReloadFilterBox();
    }
    
    private FilterPanel() {
        //Constructor of JPanel with layout to set the layout of FilterPanel
        super(new BorderLayout());
        
        FilterManager filterManager = FilterManager.GetInstance();
        int presetIndex = filterManager.GetCurrentIndex();

        if(FilterBox.GetInstance() != null)
            OpenFilterBoxInvisible();
    
                //Tab button things at the top//

        WrapLayout tabWrap = new WrapLayout();
        tabWrap.setAlignment(FlowLayout.LEADING);
        JPanel tabPanel = new JPanel(tabWrap);
        tabPanel.setBorder(BorderFactory.createMatteBorder(1,1,1,1,java.awt.Color.GRAY));

        for(int i = 0; i < filterManager.PresetCount(); i++) {
            JButton tabButton = new JButton(String.valueOf(i + 1));
            
            final int fi = i;
            tabButton.addMouseListener(new ButtonListener(tabButton, i == presetIndex ? "sekundær" : "primær", (e) -> {
                SwitchPreset(fi);
            }));
            tabPanel.add(tabButton);
        }
        
        JButton addButton = new JButton("+");
        addButton.addMouseListener(new ButtonListener(addButton, "godkend", (e) -> {
            filterManager.AddPreset();
            //Repaint the filter panel
            HomePage.GetInstance().ReloadFilterPanel();
        }));
        tabPanel.add(addButton);
        add(tabPanel, BorderLayout.NORTH);
        
                //Filter toggle
        
        JPanel southPanel = new JPanel(new BorderLayout());
        JButton filterBoxToggle = new JButton(FilterBox.GetInstance() == null ? "v" : "^");
        filterBoxToggle.setPreferredSize(new Dimension(60,30));
        filterBoxToggle.addMouseListener(new ToggleButtonListener(filterBoxToggle, FilterBox.GetInstance() == null, (e, active) -> {
            ToggleFilterBox();
            filterBoxToggle.setText(active ? "v" : "^");
        }));
        southPanel.add(filterBoxToggle, BorderLayout.EAST);

              //highlight popup button

        JButton selectedProductsPopup = new JButton("💼");
        selectedProductsPopup.setPreferredSize(new Dimension(60,30));
        selectedProductsPopup.addMouseListener(new ButtonListener(selectedProductsPopup, (e) -> {
                PopupManager.RemoveAll();
                PopupManager.Show(Popups.SelectedProduct);
        }));
        southPanel.add(selectedProductsPopup, BorderLayout.WEST);
        add(southPanel, BorderLayout.SOUTH);
    }
}
