import java.util.Collection;
import java.util.Arrays;

public class AttributeDescriber {
    // Returns the variable type of attributes (String, Int, Decimal(java.math.BigDecimal), Bool, Image(not yet implemented).
    static Type TypeOf(Attribute a) {
        switch(a) {
            case ID: case Attribute.NAME: case Attribute.MATERIAL_ID: case Attribute.COMPOSITION: case Attribute.COMMENTS: case Attribute.SIZE: case Attribute.CATEGORY: case Attribute.DESCRIPTION:
                return Type.STRING;
            case Attribute.COUNT: case Attribute.LABEL_COST: case Attribute.BUTTON_COST:
                return Type.INT;
            case Attribute.SELL_PRICE_DKK: case Attribute.BUY_PRICE_DKK: case Attribute.SELL_PRICE_EUR: case Attribute.BUY_PRICE_EUR:
                return Type.DECIMAL;
            case Attribute.HIDDEN:
                return Type.BOOL;
            // case Attribute.MATERIAL:
            //     return Type.IMAGE;
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }
    public static String NameOf(Attribute a) {
      switch(LanguageModel.GetLanguage()) {
        case LanguageModel.Language.DANSK:
          return DkNameOf(a);
        case LanguageModel.Language.ENGLISH:
          return EnNameOf(a);
        default:
          return DkNameOf(a);
      }
    }
    
    // Returns the danish pretty(for frontend) names of attributes.
    private static String DkNameOf(Attribute a) {
        switch(a) {
            case ID:
                return "ID";
            case Attribute.NAME:
                return "Navn";
            case Attribute.MATERIAL_ID:
                return "Materiale-ID";
            case Attribute.COMPOSITION:
                return "Komposition";
            case Attribute.DESCRIPTION:
                return "Beskrivelse";
            case Attribute.COMMENTS:
                return "Kommentarer";
            case Attribute.SIZE:
                return "Størrelse";
            case Attribute.COUNT:
                return "Antal";
            case Attribute.SELL_PRICE_DKK:
                return "Salgspris, DKK";
            case Attribute.BUY_PRICE_EUR:
                return "Købspris, EUR";
            case Attribute.SELL_PRICE_EUR:
                return "Salgspris, EUR";
            case Attribute.BUY_PRICE_DKK:
                return "Købspris, DKK";
            case Attribute.CATEGORY:
                return "Kategori";
            case Attribute.LABEL_COST:
                return "Etiketter pr. vare";
            case Attribute.BUTTON_COST:
                return "Knapper pr. vare";
            case Attribute.HIDDEN:
                return "Skjult";
            // case Attribute.MATERIAL:
            //     return "Materiale";
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }
    
    // Returns the englsih pretty(for frontend) names of attributes.
    private static String EnNameOf(Attribute a) {
        switch(a) {
            case ID:
                return "ID";
            case Attribute.NAME:
                return "Name";
            case Attribute.MATERIAL_ID:
                return "Material ID";
            case Attribute.COMPOSITION:
                return "Composition";
            case Attribute.DESCRIPTION:
                return "Description";
            case Attribute.COMMENTS:
                return "Comments";
            case Attribute.SIZE:
                return "Size";
            case Attribute.COUNT:
                return "Count";
            case Attribute.SELL_PRICE_DKK:
                return "Sell Price, DKK";
            case Attribute.BUY_PRICE_EUR:
                return "Purchase Price, EUR";
            case Attribute.SELL_PRICE_EUR:
                return "Sell Price, EUR";
            case Attribute.BUY_PRICE_DKK:
                return "Purchase Price, DKK";
            case Attribute.CATEGORY:
                return "Category";
            case Attribute.LABEL_COST:
                return "Labels";
            case Attribute.BUTTON_COST:
                return "Buttons";
            case Attribute.HIDDEN:
                return "Hidden";
            // case Attribute.MATERIAL:
            //     return "Material";
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }
    
    // Returns the database names of attributes.
    static String DbNameOf(Attribute a) {
        switch(a) {
            case ID:
                return "string_id";
            case Attribute.NAME:
                return "name";
            case Attribute.MATERIAL_ID:
                return "material_id";
            case Attribute.COMPOSITION:
                return "composition";
            case Attribute.DESCRIPTION:
                return "description";
            case Attribute.COMMENTS:
                return "comments";
            case Attribute.SIZE:
                return "size";
            case Attribute.COUNT:
                return "count";
            case Attribute.SELL_PRICE_DKK:
                return "sell_price_dkk";
            case Attribute.BUY_PRICE_DKK:
                return "buy_price_dkk";
            case Attribute.SELL_PRICE_EUR:
                return "sell_price_eur";
            case Attribute.BUY_PRICE_EUR:
                return "buy_price_eur";
            case Attribute.CATEGORY:
                return "category";
            case Attribute.LABEL_COST:
                return "labels";
            case Attribute.BUTTON_COST:
                return "buttons";
            case Attribute.HIDDEN:
                return "hidden";
            // case Attribute.MATERIAL:
            //     return "material";
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }
    
    // Returns true or false if the inputted attribute is required by the database (not null in db).
    // The required attributes are:
    // Name, Material Id, Size, Count, Category & Hidden(archived)
    static boolean Required(Attribute a) {
        switch(a) {
            case ID: case Attribute.NAME: case Attribute.MATERIAL_ID: case Attribute.SIZE: case Attribute.COUNT: case Attribute.HIDDEN: case Attribute.CATEGORY:
                return true;
            case Attribute.COMPOSITION: case Attribute.COMMENTS: case Attribute.DESCRIPTION: /*case Attribute.MATERIAL: */case Attribute.SELL_PRICE_DKK: case Attribute.BUY_PRICE_DKK: case Attribute.SELL_PRICE_EUR: case Attribute.BUY_PRICE_EUR: case Attribute.LABEL_COST: case Attribute.BUTTON_COST:
                return false;
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }

    static Collection<Attribute> GetRequiredList() {
      return Arrays.asList(Attribute.ID, Attribute.NAME, Attribute.MATERIAL_ID, Attribute.SIZE, Attribute.COUNT, Attribute.HIDDEN, Attribute.CATEGORY);
    }
    
    // Returns true or false if the inutted attribute is generated by the database (not to be inputted)
    // The generated attributes are:
    // Buy price(dkk) & Sell price(eur)
    static boolean Generated(Attribute a) {
        switch(a) {
            case ID: case Attribute.NAME: case Attribute.MATERIAL_ID: case Attribute.SIZE: case Attribute.COUNT: case Attribute.HIDDEN: case Attribute.CATEGORY: case Attribute.COMPOSITION: case Attribute.COMMENTS: case Attribute.DESCRIPTION: /*case Attribute.MATERIAL: */case Attribute.SELL_PRICE_DKK: case Attribute.BUY_PRICE_EUR: case Attribute.LABEL_COST: case Attribute.BUTTON_COST:
                return false;
            case Attribute.BUY_PRICE_DKK: case Attribute.SELL_PRICE_EUR:
                return true;
            case null:
                throw new NullPointerException("Attribute is null");
        }
    }

    static Collection<Attribute> GetGeneratedList() {
      return Arrays.asList(Attribute.BUY_PRICE_DKK, Attribute.SELL_PRICE_EUR);
    }
}
