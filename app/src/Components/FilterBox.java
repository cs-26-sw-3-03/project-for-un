import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.HashMap;

public class FilterBox extends JPanel {
    private static FilterBox INSTANCE;
    
    private HashMap<Attribute, FilterInputPanel> inputs;
    private JPanel filtersPanel;
    private Attribute selectedAttribute;
    private RadioButtonSet buttonSet;
    
    private static final int FILTER_INPUT_WIDTH = 105;
    private static final int FILTER_INPUT_HEIGHT = 25;
    private static final int CYCLE_BUTTON_WIDTH = 45;
    
    public static FilterBox MakeInstance() {
        return INSTANCE = new FilterBox();
    }
    
    public static void DeleteInstance() {
        INSTANCE = null;
    }
    
    public static FilterBox GetInstance() {
        return INSTANCE;
    }
    
    public static FilterBox MakeOrGetInstance() {
        if(INSTANCE == null)
            INSTANCE = new FilterBox();
        return INSTANCE;
    }
    
    public AttributeFilterMap ToFilterMap() {
        AttributeFilterMap map = new AttributeFilterMap();
        for(Attribute attribute : Attribute.values()) {
            map.Put(attribute, inputs.get(attribute).ToFilter());
        }
        return map;
    }
    
    private FilterInputPanel MakeInputPanel(Filter filter, Attribute attribute) {
        FilterToFilterInputVisitor visitor = new FilterToFilterInputVisitor(FILTER_INPUT_WIDTH, FILTER_INPUT_HEIGHT, AttributeDescriber.TypeOf(attribute));
        try {
            FilterInputPanel panel = filter.Accept(visitor);
            panel.OnChange(() -> {
                FilterManager.GetInstance().GetCurrentPreset().SetFilter(attribute, panel.ToFilter());
                HomePage.GetInstance().ReloadTablePanel();
            });
            return panel;
        }
        catch (ImpossibleException e) {
            return null;
        }
    }
    
    public void ReplaceFilterInput(Attribute attribute, FilterInputPanel input) {
        FilterInputPanel oldInput = inputs.get(attribute);
        inputs.put(attribute, input);
        //The panel responsible for showing name and input panel and such of one attribute
        JPanel attributePanel = (JPanel) filtersPanel.getComponent(attribute.ordinal());
        attributePanel.remove(oldInput);
        attributePanel.add(input, BorderLayout.EAST);
    }
    
    public void SetSelectedAttribute(Attribute a) {
        selectedAttribute = a;
    }
    
    public void StopAttributeHighlight() {
        buttonSet.Toggle(null);
        selectedAttribute = null;
    }
    
    public Attribute GetSelectedAttribute() {
        return selectedAttribute;
    }
    
    public void Save() {
        FilterManager.GetInstance().GetCurrentPreset().FilterMap(ToFilterMap());
        FilterManager.GetInstance().SavePreset();
        HomePage.GetInstance().ReloadTablePanel();
    }
    
    private FilterBox() {
        super(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(1,1,1,1,java.awt.Color.GRAY));
        
        QueryConfig currentPreset = FilterManager.GetInstance().GetCurrentPreset();
        inputs = new HashMap<Attribute, FilterInputPanel>();
    
            //Save and delete button

        JPanel southPanel = new JPanel(new BorderLayout());
        JPanel filterButtonsPanel = new JPanel(new BorderLayout());

        String[] saveButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.HOMEPAGE_PRESETBOX_SAVEBUTTON);
        JButton saveButton = new JButton(saveButtonText[0]);
        saveButton.addMouseListener(new ButtonListener(saveButton, "godkend", (e) -> {
            Save();
        }));
        
        String[] deleteButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.HOMEPAGE_PRESETBOX_DELETEBUTTON);
        JButton deleteButton = new JButton(deleteButtonText[0]);
        deleteButton.addMouseListener(new ButtonListener(deleteButton, (e) -> {
            FilterManager.GetInstance().RemoveCurrentPreset();
            HomePage.GetInstance().ReloadFilterPanel();
        }));

        filterButtonsPanel.add(saveButton, BorderLayout.EAST);
        filterButtonsPanel.add(deleteButton, BorderLayout.WEST);
        southPanel.add(filterButtonsPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);
        
        
                    //filters//
        WrapLayout gridWrap = new WrapLayout();
        gridWrap.setAlignment(FlowLayout.LEADING);
        filtersPanel = new JPanel(gridWrap);
        
        buttonSet = new RadioButtonSet();

        for (Attribute attribute : Attribute.values()) {
            final Attribute fattribute = attribute;
            //The panel responsible for showing name and input panel and such of one attribute
            JPanel attributePanel = new JPanel(new BorderLayout());
            
            JLabel nameLabel = new JLabel(AttributeDescriber.NameOf(attribute), SwingConstants.RIGHT);
            nameLabel.setPreferredSize(new Dimension(FILTER_INPUT_WIDTH, FILTER_INPUT_HEIGHT));
            nameLabel.addMouseListener(new RadioButtonListener(nameLabel, buttonSet, (active) -> {
                FilterBox box = FilterBox.GetInstance();
                if(!active && box.GetSelectedAttribute().equals(fattribute))
                    box.SetSelectedAttribute(null);
                else
                    box.SetSelectedAttribute(fattribute);
                HomePage.GetInstance().ReloadTableHeader();
            }));
            attributePanel.add(nameLabel, BorderLayout.WEST);
            
            
            FilterInputPanel inputPanel = MakeInputPanel(currentPreset.GetFilter(attribute), attribute);
            attributePanel.add(inputPanel, BorderLayout.EAST);
            inputs.put(attribute, inputPanel);
            
            
            JButton cycleButton = new JButton("⇆");
            cycleButton.setPreferredSize(new Dimension(CYCLE_BUTTON_WIDTH, FILTER_INPUT_HEIGHT));
            cycleButton.addMouseListener(new ButtonListener(cycleButton, (e) -> {
                Filter newFilter = FilterManager.GetInstance().CycleFilter(fattribute);
                FilterBox.GetInstance().ReplaceFilterInput(fattribute, MakeInputPanel(newFilter, fattribute));
                FilterManager.GetInstance().GetCurrentPreset().SetFilter(attribute, inputs.get(attribute).ToFilter());
                HomePage.GetInstance().ReloadTablePanel();
                revalidate();
                repaint();
            }));
            attributePanel.add(cycleButton, BorderLayout.CENTER);
            
            filtersPanel.add(attributePanel);
        }
        add(filtersPanel, BorderLayout.CENTER);
    }
}
