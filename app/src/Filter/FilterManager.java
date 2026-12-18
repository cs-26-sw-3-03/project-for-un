import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.nio.file.*;
import java.math.BigDecimal;
import javax.swing.JOptionPane;
import javax.swing.UIManager;


public class FilterManager {
    private ArrayList<QueryConfig> presets;
    private int currentIndex;
    private QueryConfig currentPreset;
    
    private static FilterManager INSTANCE = null;
    
    public static final int OFFSET = 0;
    public static final int LIMIT = 100;

    private FilterManager() {
        try {
            presets = ReadFromPresetFile();
        } catch (java.io.IOException e) {
            e.printStackTrace();
            presets = new ArrayList<QueryConfig>();
        }

        if(presets.size() == 0)
            AddPreset();

        SwitchPreset(currentIndex);
    }

    
    public static FilterManager GetInstance() {
        if(INSTANCE == null)
            INSTANCE = new FilterManager();
        return INSTANCE;
    }

    
    public int PresetCount() {
        return presets.size();
    }
    
    public int GetCurrentIndex() {
        return currentIndex;
    }
    
    public void SwitchPreset(int i) {
        if(i < 0 || i >= presets.size())
            return;
        currentIndex = i;
        SetPreset(presets.get(currentIndex).Clone());
    }
    
    public void RemoveCurrentPreset() {
        presets.remove(currentIndex);
        
        if(presets.size() == 0) {
            AddPreset();
            return;        
        }
        
        if(currentIndex >= presets.size())
            currentIndex = presets.size() - 1;
        
        SwitchPreset(currentIndex);
        
        try {
            SaveToPresetFile();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
    
    public void AddPreset() {
        QueryConfig newPreset = new QueryConfig(OFFSET, LIMIT);
        
        final Attribute[] attributes = Attribute.values();
        final FType[] fTypes = FType.values();
        
        for(Attribute attribute : attributes) {
            //Finds the first filter that allows this attribute
            for(FType fType : fTypes) {
                Filter filter = FilterFactory.MakeFilter(fType);
                if(filter.AttributeAllowed(attribute)) {
                    newPreset.SetFilter(attribute, filter);
                    break;
                }
            }
        }
        newPreset.Show(Attribute.ID);
        newPreset.Show(Attribute.NAME);
        newPreset.Show(Attribute.MATERIAL_ID);
        newPreset.Show(Attribute.COMPOSITION);
        newPreset.Show(Attribute.SIZE);
        newPreset.Show(Attribute.COMMENTS);
        newPreset.Show(Attribute.COUNT);
        presets.add(newPreset.Clone());
        SwitchPreset(presets.size() - 1);
        try {
            SaveToPresetFile();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
    
    public void SetPreset(QueryConfig preset) {
        currentPreset = preset;
        if(HomePage.GetInstance() != null)
            HomePage.GetInstance().ReloadTablePanel();
    }
    
    public void SavePreset() {
        presets.set(currentIndex, currentPreset);
        try {
            SaveToPresetFile();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
    
    //This intentionally returns the same copy to all callers
    public QueryConfig GetCurrentPreset() {
        return currentPreset;
    }
    
    public QueryConfig GetCurrentSavedPreset() {
        return presets.get(currentIndex);
    }
    
    
    //The order of cycling is defined in the FType file
    public Filter CycleFilter(Attribute attribute) {
        Filter filter = currentPreset.GetFilter(attribute);
        FType fType = filter.GetFType();
        
        do {
            int nextFTypeOrdinal = (fType.ordinal() + 1) % FType.values().length;
            fType = FType.values()[nextFTypeOrdinal];
            filter = FilterFactory.MakeFilter(fType);
        } while(!filter.AttributeAllowed(attribute));
        
        currentPreset.SetFilter(attribute, filter);
        return filter;
    }

    public static final char META_PRESET_DELIM =      'Ω'; // seperates the "metadata" from the presets
    public static final char PRESET_DELIM =           '«'; // between presets
    public static final char PRESET_MAP_DELIM =        '↑'; // between the maps/sets in a preset
    public static final char ENTRY_DELIM =            '¿'; // between entries in a map/set
    public static final char ENTRY_META_VALUE_DELIM = 'Ð'; // seperates "metadata", like attribute name, from the values in a map/set entry
    public static final char ENTRY_META_DELIM =       '»'; // seperates multiple metadata in a map/set entry
    public static final char ENTRY_VALUE_DELIM =      '¦'; // seperates multiple values in a map/set entry
    
    public static final String META_PRESET_DELIM_S =      String.valueOf(META_PRESET_DELIM);
    public static final String PRESET_DELIM_S =           String.valueOf(PRESET_DELIM);
    public static final String PRESET_MAP_DELIM_S =       String.valueOf(PRESET_MAP_DELIM);
    public static final String ENTRY_DELIM_S =            String.valueOf(ENTRY_DELIM);
    public static final String ENTRY_META_VALUE_DELIM_S = String.valueOf(ENTRY_META_VALUE_DELIM);
    public static final String ENTRY_META_DELIM_S =       String.valueOf(ENTRY_META_DELIM);
    public static final String ENTRY_VALUE_DELIM_S =      String.valueOf(ENTRY_VALUE_DELIM);
    
    private void SaveToPresetFile() throws java.io.IOException {
        String saveString = String.valueOf(currentIndex) + META_PRESET_DELIM_S;
        boolean firstPreset = true;
        for (QueryConfig qc : presets) {
            if(!firstPreset)
                saveString += PRESET_DELIM_S;
                
            boolean firstTime = true;
            for (Attribute a : qc.GetShowList()) {
                if(!firstTime)
                    saveString += ENTRY_DELIM_S;
                saveString += a;
                firstTime = false;
            }
            saveString += PRESET_MAP_DELIM_S;

            Map<Attribute, Boolean> sortMap = qc.GetSortMap();
            firstTime = true;
            for (Attribute a : sortMap.keySet()) {
                if(!firstTime)
                    saveString += ENTRY_DELIM_S;
                saveString += a + ENTRY_META_VALUE_DELIM_S + (qc.IsAscending(a) ? "true" : "false");
                firstTime = false;
            }
            saveString += PRESET_MAP_DELIM_S;

            // AttributeFilterMap: Map<Attribute, Filter>
            firstTime = true;
            AttributeFilterMap filterMap = qc.GetAttributeFilterMap();
            for (Attribute a : filterMap.GetAttributeSet()) {
                if(!firstTime)
                    saveString += ENTRY_DELIM_S;
                saveString += a + ENTRY_META_DELIM_S + qc.GetFilter(a).ToSaveString();
                firstTime = false;
            }
            
            firstPreset = false;
        }

        Path path = Path.of("resources/Presets.dontedit");
        if (!Files.exists(path)) 
          throw new java.io.IOException();

        Files.writeString(path, saveString, java.nio.charset.StandardCharsets.UTF_8);
    }
    

  private ArrayList<QueryConfig> ReadFromPresetFile() throws java.io.IOException {
    String content;
    Path path = Path.of("resources/Presets.dontedit");
    if (!Files.exists(path)) 
      throw new java.io.IOException();

    try {
      content = Files.readString(path).stripTrailing();
    } catch (java.io.IOException e) {
      e.printStackTrace();
      return new ArrayList<QueryConfig>();
    }

    if (content.equals("")) 
      return new ArrayList<QueryConfig>();


    int metaPresetDelimIndex = content.indexOf(META_PRESET_DELIM);
    String metaString =   content.substring(0, metaPresetDelimIndex);
    String presetString = content.substring(metaPresetDelimIndex + 1, content.length());

    //Replace with something else if more metadata is introduced
    currentIndex = Integer.parseInt(metaString);

    ArrayList<QueryConfig> loadedPresets = new ArrayList<QueryConfig>();

    String[] presetList = presetString.split(PRESET_DELIM_S);

    int presetIndex = 0;
    for (String preset : presetList) {
      if (preset.equals("")) continue;

      try {
        QueryConfig out = new QueryConfig(OFFSET, LIMIT);
        String[] presetCollections = preset.split(PRESET_MAP_DELIM_S);

        // presets are divided into 3 things: ShowList, SortMap and FilterMap, with delimeter PRESET_MAP_DELIM
        String showListString  = presetCollections[0];
        String sortMapString   = presetCollections[1];
        String filterMapString = presetCollections[2];

        // ShowList - List of attribues to be shown.
        int i = 0;
        for (String showString : showListString.split(ENTRY_DELIM_S)) {
          if (showString.equals("null")) {
            out.ShowAt(i++, null);
            continue;
          }
          Attribute showAttribute = Attribute.valueOf(showString);
          out.ShowAt(i++, Attribute.valueOf(showString));
        }
        
        // SortMap - Map of attributes and their sorting direction
        for (String sortString : sortMapString.split(ENTRY_DELIM_S)) {
          if(sortString.equals(""))
            continue;
          int metaValueDelimIndex = sortString.indexOf(ENTRY_META_VALUE_DELIM);
          
          Attribute sortAttribute = Attribute.valueOf(sortString.substring(0, metaValueDelimIndex));
          boolean sortDirection = sortString.substring(metaValueDelimIndex + 1, sortString.length()).equals("true");
          out.Sort(sortAttribute, sortDirection);
        }


        // FilterMap - Map of Attributes and Filters
        AttributeFilterMap filterMap = new AttributeFilterMap();
        for (String filterString : filterMapString.split(ENTRY_DELIM_S)) {
          int fTypeStartIndex = filterString.indexOf(ENTRY_META_DELIM) + 1;
          int valueStartIndex = filterString.indexOf(ENTRY_META_VALUE_DELIM) + 1;

          Attribute filterAttribute = Attribute.valueOf(filterString.substring(0, fTypeStartIndex - 1));
          FType filterType = FType.valueOf(filterString.substring(fTypeStartIndex, valueStartIndex - 1));

          Filter filter = FilterFactory.MakeFilter(filterType);

          String valueString = filterString.substring(valueStartIndex, filterString.length());

          if (valueString.length() > 0 && valueString.charAt(0) != ENTRY_VALUE_DELIM) {
            //Set value to filter
            switch(filterType) {
              case FType.EXISTS:
                ((SingleValueFilter)filter).SetValue(ParseSaveValueString(valueString, Type.BOOL));
                break;

              case FType.EQUALS: case FType.CONTAINS: case FType.LEQ: case FType.GEQ:
                ((SingleValueFilter)filter).SetValue(ParseSaveValueString(valueString, AttributeDescriber.TypeOf(filterAttribute)));
                break;

              case FType.RANGE:
                int delimIndex = valueString.indexOf(ENTRY_VALUE_DELIM);
                String minString = valueString.substring(0, delimIndex);
                String maxString = valueString.substring(delimIndex + 1, valueString.length());
                Object min = ParseSaveValueString(minString, AttributeDescriber.TypeOf(filterAttribute));
                Object max = ParseSaveValueString(maxString, AttributeDescriber.TypeOf(filterAttribute));
                ((RangeFilter)filter).SetRange(min, max);
                break;
                
              case null:
                System.out.println("Tried to read filter without FType. Skipping");
                break;
            }
          }
          
          filterMap.Put(filterAttribute, filter);
        }
        out.FilterMap(filterMap);
        loadedPresets.add(out);
        presetIndex++;
      
      } catch (Exception e) {
        e.printStackTrace();
        UIManager.put("OptionPane.yesButtonText", "Ja");
        UIManager.put("OptionPane.noButtonText", "Nej");
        if (JOptionPane.showConfirmDialog(
          null, "Fejl i læsning af preset #" + (presetIndex+1) + ".\r\n Vil du slette dette preset og prøve igen?", 
          "Error Window", JOptionPane.YES_NO_OPTION) 
          == JOptionPane.YES_OPTION) {
        DeletePresetInFile(presetIndex);
        return ReadFromPresetFile();
        } else
        System.exit(1);
      }
    }
    return loadedPresets;
  }

    private static void DeletePresetInFile(int presetIndexToDelete) throws java.io.IOException {
        String content;
        Path path = Path.of("settings/Presets.dontedit");
        if (!Files.exists(path)) 
          throw new java.io.IOException();

        try {
            content = new String(Files.readString(path));
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return;
        }

        int metadataLength = content.indexOf(META_PRESET_DELIM_S)+1;

        String[] metaData = content.substring(0, metadataLength).split(ENTRY_DELIM_S);
        metaData[0] = "0" + (metaData.length > 1 ? ENTRY_DELIM_S : META_PRESET_DELIM_S);
        String out = "";
        for (String s : metaData)
          out = out + s;


        content = content.substring(metadataLength, content.length());

        String[] presets = content.split(PRESET_DELIM_S, -1);

        int i = 0;
        while (i++ < presets.length-1) {
          String preset = presets[i-1];
          if (preset.equals("") || i-1 == presetIndexToDelete)
            continue;
          out = out + (i-1 < presets.length && i-1 > 0 ? PRESET_DELIM_S : "") + preset;
        }

        Files.write(path, out.getBytes());
    }

    private Object ParseSaveValueString(String s, Type type) {
        switch(type) {
            case Type.INT:
                return Integer.parseInt(s);

            case Type.DECIMAL:
                return new BigDecimal(s);

            case Type.STRING:
                return s;

            case Type.BOOL:
                return Boolean.parseBoolean(s);

            default: case Type.IMAGE:
                return null;
        }
    }
}

