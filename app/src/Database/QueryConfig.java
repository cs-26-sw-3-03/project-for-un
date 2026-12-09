import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Collection;
import java.util.Map;

//QueryConfig is a collection of all search parameters for a query. It has five parts:
//  shown attributes:
//    Show
//    Hide
//    IsHidden
//    ShownCount
//    GetshowList - returns Set<Attribute>
//  sorted attributes:
//    Sort
//    UnSort
//    HasSort
//    IsAscending - returns null if HasSort is false
//    SortCount
//    GetSortMap - returns Map<Attribute, Boolean>
//  filtered attributes:
//    SetFilter
//    RemoveFilter
//    HasFilter
//    GetFilter
//    FilterCount
//    GetAttributeFilterMap - returns AttributeFilterMap
//    GetActiveAttributeFilterMap - returns AttributeFilterMap but only with active filters
//  offset - the number of rows to skip before returning:
//    SetOffset
//    GetOffset
//  limit - the max number of rows to return:
//    SetLimit
//    GetLimit


public class QueryConfig {
    private ArrayList<Attribute> showList;
    private LinkedHashMap<Attribute, Boolean> sortMap;
    private AttributeFilterMap filterMap;
    private int offset;
    private int limit;
    
    private static final int SHOW_LIST_SIZE = 7;
    
    public QueryConfig(int offset, int limit) {
        showList = new ArrayList<Attribute>(SHOW_LIST_SIZE);
        for(int i = 0; i < SHOW_LIST_SIZE; i++)
            showList.add(null);
        sortMap = new LinkedHashMap<Attribute, Boolean>();
        filterMap = new AttributeFilterMap();
        this.offset = offset;
        this.limit = limit;
    }
    
    public void Show(Attribute attribute) {
        for(int i = 0; i < SHOW_LIST_SIZE; i++)
            if(showList.get(i) == null) {
                showList.set(i, attribute);
                return;
            }
    }
    public void ShowAt(int i, Attribute attribute) {showList.set(i, attribute);}
    public void ShowCollection(Collection<Attribute> attributes) {
      showList.clear();
      for(int i = 0; i < SHOW_LIST_SIZE; i++)
            showList.add(null);
      for(Attribute attribute : attributes)
        Show(attribute);
    }
    public void Hide(Attribute attribute) {
        for(int i = 0; i < SHOW_LIST_SIZE; i++)
            if(showList.get(i).equals(attribute)) {
                showList.set(i, null);
                return;
            }
        showList.add(attribute);
    }
    public void HideAt(int i, Attribute attribute) {showList.set(i, null);}
    public boolean IsHidden(Attribute attribute) {return showList.contains(attribute);}
    public Attribute GetShow(int i) {return showList.get(i);}
    public int ShownCount() {return showList.size();}
    public List<Attribute> GetShowList() {
        ArrayList<Attribute> out = new ArrayList<Attribute>(SHOW_LIST_SIZE);
        int i = 0;
        for(Attribute attribute : showList) {
            out.add(attribute);
            i++;
        }
        return out;
    }
    
    
    public void Sort(Attribute attribute, boolean ascending) {sortMap.put(attribute, ascending);}
    public void UnSort(Attribute attribute) {sortMap.remove(attribute);}
    public void SetOnlySort(Attribute attribute, boolean ascending) {sortMap.clear(); Sort(attribute, ascending);}
    public void SortMap(Map<Attribute, Boolean> map) {
        for(Attribute attribute : map.keySet())
            this.sortMap.put(attribute, map.get(attribute));
    }
    public boolean HasSorting(Attribute attribute) {return sortMap.containsKey(attribute);}
    public Boolean IsAscending(Attribute attribute) {return sortMap.get(attribute);}
    public int SortCount() {return sortMap.size();}
    public LinkedHashMap<Attribute, Boolean> GetSortMap() {
        LinkedHashMap<Attribute, Boolean> out = new LinkedHashMap<Attribute, Boolean>();
        for(Map.Entry<Attribute, Boolean> entry : sortMap.entrySet())
            out.put(entry.getKey(), entry.getValue());
        return out;
    }
    
    
    public void SetFilter(Attribute attribute, Filter filter) {filterMap.Put(attribute, filter);}
    public void RemoveFilter(Attribute attribute) {filterMap.Remove(attribute);}
    public void FilterMap(AttributeFilterMap map) {
        for (Attribute attribute : map.GetAttributeSet())
            this.filterMap.Put(attribute, map.Get(attribute));
    }
    public boolean HasFilter(Attribute attribute) {return filterMap.Contains(attribute);}
    public Filter GetFilter(Attribute attribute) {return filterMap.Get(attribute);}
    public int FilterCount() {return filterMap.Size();}
    public int ActiveFilterCount() {return filterMap.ActiveSize();}
    public AttributeFilterMap GetAttributeFilterMap() {return filterMap.Clone();}
    public AttributeFilterMap GetActiveAttributeFilterMap() {return filterMap.CloneActives();}
    
    public void SetOffset(int offset) {this.offset = offset;}
    public int GetOffset() {return offset;}
    
    public void SetLimit(int limit) {this.limit = limit;}
    public int GetLimit() {return limit;}
    
    //Shallow clone
    public QueryConfig Clone() {
        QueryConfig out = new QueryConfig(GetOffset(), GetLimit());
        for (Attribute attribute : showList)
            out.Show(attribute);
        for (Map.Entry<Attribute, Boolean> mapEntry : sortMap.entrySet())
            out.Sort(mapEntry.getKey(), mapEntry.getValue());
        for (Attribute attribute : Attribute.values())
            out.SetFilter(attribute, GetFilter(attribute));
        return out;
    }
}
