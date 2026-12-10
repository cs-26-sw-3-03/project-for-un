public class RangeFilter extends Filter {
    private Object min;
    private Object max;
    
    public RangeFilter() {
        Deactivate();
    }
    
    public RangeFilter(Object min, Object max) {
        SetMin(min);
        SetMax(max);
    }
    
    public void SetMin(Object min) {SetActive(min != null); this.min = min;}
    public void SetMax(Object max) {SetActive(max != null); this.max = max;}
    public void SetRange(Object min, Object max) {SetMin(min); SetMax(max);}
    public Object GetMin() {return this.min;}
    public Object GetMax() {return this.max;}
    
    public void Deactivate() {min = null; max = null; active = false;}
    
    public boolean AttributeAllowed(Attribute attribute) {
        switch(AttributeDescriber.TypeOf(attribute)) {
            case Type.INT: case Type.DECIMAL:
                return true;
            case Type.STRING: case Type.BOOL: case Type.IMAGE:
                return false;
            case null:
                throw new NullPointerException();
        }
    }
    
    public String ToSQL() {return "BETWEEN ? AND ?";}
    
    public RangeFilter Clone() {
        return new RangeFilter(min, max);
    }
    
    public FType GetFType() {
        return FType.RANGE;
    }
    
    public <T, E extends Throwable> T Accept(IFilterVisitor<T, E> visitor) throws E {
        return visitor.CaseRange(this);
    }

    public String ToSaveString() {
        if(!IsActive())
            return GetFType() + FilterManager.ENTRY_META_VALUE_DELIM_S + FilterManager.ENTRY_VALUE_DELIM_S;
        return GetFType() + FilterManager.ENTRY_META_VALUE_DELIM_S + this.min + FilterManager.ENTRY_VALUE_DELIM_S + this.max;
    }
}
