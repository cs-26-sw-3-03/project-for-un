import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.nio.file.*;
import java.math.BigDecimal;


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
        currentIndex = Math.clamp(i, 0, presets.size() - 1);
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
        presets.add(newPreset.Clone());
        SwitchPreset(presets.size() - 1);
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

  private void SaveToPresetFile() throws java.io.IOException {
    String data = String.valueOf(currentIndex) + "Ω";
    System.out.println("EOGKGOEKGOEQKQEOKQOGK" + data);
    // « -> '{'
    // ¿ -> '+'
    // Ð -> ', '
    // ¦ -> '&'
    // ↑ -> ';'
    for (QueryConfig qc : presets) {
      for (Attribute showAttr : qc.GetShowList()) {
        data = data + showAttr + "¿";
      }
      data = data.substring(0, data.length()-1);
      data = data + "↑ ";
      System.out.println("After showList: " + data);

      LinkedHashMap<Attribute, Boolean> sortMap = qc.GetSortMap();
      for (Attribute sortAttr : sortMap.keySet()) {
        data = data + sortAttr + "Ð" + (sortMap.get(sortAttr).equals("true") ? "1" : "0") + "¿";
      }
      data = data.substring(0, data.length()-1);
      data = data + "↑ ";
      System.out.println("After sortMap: " + data);

      // AttributeFilterMap: HashMap<Attribute, Filter>
      AttributeFilterMap filterMap = qc.GetAttributeFilterMap();
      for (Attribute filterAttr : filterMap.GetAttributeSet()) {
        data = data + filterAttr + "Ð" + filterMap.Get(filterAttr).GetDataString() + "¿";
      }
      data = data.substring(0, data.length()-1);
      data = data + "↑ ";
      System.out.println("After filterMap: " + data);

      data = data + "«";
    }
    data = data.substring(0, data.length()-1);

    Path path = Path.of("settings/Presets.txt");
    if (!Files.exists(path)) throw new java.io.IOException();

    try {
      Files.write(path, data.getBytes());
    } catch (java.io.IOException e) {
      e.printStackTrace();
      return;
    }
  }

  private ArrayList<QueryConfig> ReadFromPresetFile() throws java.io.IOException {
    String data = "";
    Path path = Path.of("settings/Presets.txt");
    if (!Files.exists(path)) throw new java.io.IOException();

    try {
      data = new String(Files.readString(path));
    } catch (java.io.IOException e) {
      e.printStackTrace();
      return new ArrayList<QueryConfig>();
    }
    if (data.equals("")) return new ArrayList<QueryConfig>();
    data = data.replace(" ", "");


    int currPresetIndex = data.indexOf('Ω');
    currentIndex = Integer.parseInt(data.substring(0, currPresetIndex));
    data = data.substring(currPresetIndex+1, data.length());


    System.out.println(data);
    System.out.println();
    System.out.println();


    ArrayList<QueryConfig> loadedPresets = new ArrayList<QueryConfig>();

    String[] presetList = data.split("«");

    for (String preset : presetList) {
      // Magic numbers: offset + limit, (vals are alexs' wishes)
      if (preset.equals("")) continue;
      System.out.println(preset);

      QueryConfig out = new QueryConfig(0, 100);
      String[] presetCollections = preset.split("↑");

      String showListString   = presetCollections[0];
      String sortMapString    = presetCollections[1];
      String filterMapString  = presetCollections[2];

      // ShowList - List of Attributes
      ArrayList<Attribute> showList = new ArrayList<Attribute>();
      for (String s : showListString.split("¿")) {
        if(s.equals("null"))
          continue;
        showList.add(Attribute.valueOf(s));
      }
      out.ShowCollection(showList);

      // SortMap - Map of Attribute and true/false (ascending/descending)
      HashMap<Attribute, Boolean> sortMap = new HashMap<Attribute, Boolean>();
      for (String s : sortMapString.split("¿")) {
        if(s.equals(""))
          continue;
        int valDelim = s.indexOf('Ð');
        sortMap.put(Attribute.valueOf(s.substring(0,valDelim)), ((s.substring(valDelim+1, s.length())).equals("1") ? true : false));
      }
      out.SortMap(sortMap);

      // FilterMap - Map of Attributes and Filters
      AttributeFilterMap filterMap = new AttributeFilterMap();
      for (String s : filterMapString.split("¿")) {
        int otherDelim = s.indexOf('»');

        Attribute attr = Attribute.valueOf(s.substring(0, s.indexOf('Ð')));
        FType filterType = FType.valueOf(s.substring(s.indexOf('Ð')+1, s.indexOf('»')));

        Filter filter = FilterFactory.MakeFilter(filterType);

        String val = s.substring(s.indexOf('»')+1, s.length());

        if (val.equals("null")) {
          filterMap.Put(attr, filter);
          continue;
        }
        switch(filterType) {
          case FType.CONTAINS:
            ((SingleValueFilter)filter).SetValue(val);
            break;

          case FType.EXISTS:
            ((SingleValueFilter)filter).SetValue(Boolean.parseBoolean(val));
            break;

          case FType.EQUALS: 
            if (val.equals("null")) continue;
            Object value = null;
            switch(AttributeDescriber.TypeOf(attr)) {
              case Type.INT: case Type.DECIMAL:
                value = AttributeDescriber.TypeOf(attr) == Type.INT ? Integer.parseInt(val) : new BigDecimal(val);
                break;

              case Type.STRING:
                value = val;
                break;

              case Type.BOOL:
                value = Boolean.parseBoolean(val);
                break;

              case Type.IMAGE:
                break;
            }
            if (value == null) continue;
            ((SingleValueFilter)filter).SetValue(value);
            break;

          case FType.LEQ: case FType.GEQ:
            if (val.equals("null")) continue;
            Object numValue = AttributeDescriber.TypeOf(attr) == Type.INT ? Integer.parseInt(val) : new BigDecimal(val);
            ((SingleValueFilter)filter).SetValue(numValue);
            break;

          case FType.RANGE:
            int rangeDelim = val.indexOf('¦');
            Object min;
            Object max;

            if (AttributeDescriber.TypeOf(attr) == Type.INT) {
              min = Integer.parseInt(val.substring(0,rangeDelim));
              max = Integer.parseInt(val.substring(rangeDelim+1, val.length()));
            } else {
              min = new BigDecimal(val.substring(0,rangeDelim));
              max = new BigDecimal(val.substring(rangeDelim+1, val.length()));
            }

            ((RangeFilter)filter).SetRange(min, max);
            break;
        }
        filterMap.Put(attr, filter);
      }
      out.FilterMap(filterMap);

      loadedPresets.add(out);
    }
    return loadedPresets;
  }
}

