public class LanguageModel {

  private static Language language = Language.DANSK;
  
  // Language center with DkName and EnName of frontend visual text
  public enum Language {
    DANSK,
    ENGLISH
  }

  public static Language GetLanguage() {
    return language;
  }
  public static void SetLanguage(Language l) {
    if (l != null)
      language = l;
  }

  public enum Translated {
    SETTING_SELECTED_PRODUCT_OPENING_TYPES,
    SETTING_SELECTED_PRODUCT_SETTING_LABELNAME,
    INFORMATION_BUTTONSCOUNT_LABELTEXT,
    INFORMATION_LABELSCOUNT_LABELTEXT,
    INFORMATION_BUY_EU_LABELTEXT,
    INFORMATION_BUY_DK_LABELTEXT,
    INFORMATION_SELL_DK_LABELTEXT,
    INFORMATION_SELL_EU_LABELTEXT,
    INFORMATION_BUTTONSCOUNT_FAILTEXT,
    INFORMATION_LABELSCOUNT_FAILTEXT,
    INFORMATION_BUY_EU_FAILTEXT,
    INFORMATION_BUY_DK_FAILTEXT,
    INFORMATION_SELL_DK_FAILTEXT,
    INFORMATION_SELL_EU_FAILTEXT,
    NEWPRODUCT_CONFIRM_LABELTEXT,
    NEWPRODUCT_CREATEPRODUCT_FAILTEXT,
    PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAILTEXT,
    PRODUCTDETAILS_CONFIRM_LABELTEXT,
    PRODUCTDETAILS_UPDATEPRODUCT_FAILTEXT,
    PRODUCTDETAILS_REMOVE_LABELTEXT,
    PRODUCTDETAILS_REMOVE_OPTIONPANE_TEXT,
    HOMEPAGE_PRODUCTCOUNT_FAILTEXT,
    HOMEPAGE_GETPRODUCTS_FAILTEXT,
    HOMEPAGE_CONSTANTCOLUMN_HEADERTEXT,
    HOMEPAGE_PRESETBOX_SAVEBUTTON,
    HOMEPAGE_PRESETBOX_DELETEBUTTON,
    ORDERPAGES_ORDERS_COLUMN_NAMES,
    ORDERPAGES_NO_ORDER_FAILTEXT,
    ORDERPAGES_HEADER_TEXTFIELDS,
    ORDERPAGES_DRAFT_COLUMN_NAMES,
    ORDERPAGES_ORDER_DELETION_FAILTEXT,
    ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAILTEXT,
    ORDERPAGES_CANCEL_ORDER_CONFIRMTEXT,
    ORDERPAGES_DRAFT_CONFIRM_BUTTONTEXT,
    ORDERPAGES_DRAFT_CREATION_FAILTEXT,
    ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTONTEXT,
    ORDERPAGES_DRAFT_SAVE_FAILED,
    ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTONTEXT,
    ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTONTEXT,
    ORDERPAGES_DRAFT_EDITABLE_DELETE_BUTTONTEXT,
  }

  public static String[] GetOrderPagesName(Translated name) {
    switch(language) {
      case Language.DANSK:
        return GetOrderPagesDkName(name);
      case Language.ENGLISH:
        return GetOrderPagesEnName(name);
      default:
        return GetOrderPagesDkName(name);
    }
  }

  // Usage:
  // String[] someText = LanguageModel.GetOrderPagesName(LanguageModel.Translated.CONSTANT);
  private static String[] GetOrderPagesDkName(Translated name) {
    switch(name) {
      case Translated.ORDERPAGES_ORDERS_COLUMN_NAMES:
        return new String[] {"Status", "ID", "Ordredato", "Leveringsdato"};
      case Translated.ORDERPAGES_NO_ORDER_FAILTEXT:
        return new String[] {"Kunne ikke hente ordren", "Fejl"};
      case Translated.ORDERPAGES_HEADER_TEXTFIELDS:
        return new String[] {"Ordrenummer: ", "Ordredato: ", "Leveringsdato: "};
      case Translated.ORDERPAGES_DRAFT_COLUMN_NAMES:
        return new String[] {"Fjern", "Produkt-id", "Produktnavn", "Antal"};
      case Translated.ORDERPAGES_ORDER_DELETION_FAILTEXT:
        return new String[] {"Der opstod en fejl med at slette ordren:\r\n", "Fejl"};
      case Translated.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAILTEXT:
        return new String[] {"Tilføj mindst én vare til ordren"};
      case Translated.ORDERPAGES_CANCEL_ORDER_CONFIRMTEXT:
        return new String[] {"Er du sikker på, at du vil annullere?\nOrdren vil vende tilbage til den tilstand den var i sidst den blev gemt.", "Annuler"};
      case Translated.ORDERPAGES_DRAFT_CONFIRM_BUTTONTEXT:
        return new String[] {"Lav Ordre"};
      case Translated.ORDERPAGES_DRAFT_CREATION_FAILTEXT:
        return new String[] {"Der opstod en fejl med at oprette ordren:\r\n", "Fejl"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTONTEXT:
        return new String[] {"Gem"};
      case Translated.ORDERPAGES_DRAFT_SAVE_FAILED:
        return new String[] {"Der opstod en fejl med at gemme ordren:\r\n", "Fejl"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTONTEXT:
        return new String[] {"Annuler"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTONTEXT:
        return new String[] {"Rediger"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_DELETE_BUTTONTEXT:
        return new String[] {"Slet ordre"};
      default:
        return new String[] {"DIALOG EKSISTERER IKKE"};
    }
  }

  private static String[] GetOrderPagesEnName(Translated name) {
    switch(name) {
      case Translated.ORDERPAGES_ORDERS_COLUMN_NAMES:
        return new String[] {"Status", "ID", "Order Date", "Delivery Date"};
      case Translated.ORDERPAGES_NO_ORDER_FAILTEXT:
        return new String[] {"Couldn't fetch the order.", "Error window"};
      case Translated.ORDERPAGES_HEADER_TEXTFIELDS:
        return new String[] {"Order number: ", "Order date: ", "Delivery date: "};
      case Translated.ORDERPAGES_DRAFT_COLUMN_NAMES:
        return new String[] {"Remove", "Product-id", "Product name", "Count"};
      case Translated.ORDERPAGES_ORDER_DELETION_FAILTEXT:
        return new String[] {"An error occurred while deleting the order:\r\n", "Error window"};
      case Translated.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAILTEXT:
        return new String[] {"Please add at least 1 product to the order"};
      case Translated.ORDERPAGES_CANCEL_ORDER_CONFIRMTEXT:
        return new String[] {"Are you sure you want to cancel?\nThe order will return back to what it was last save.", "Cancel"};
      case Translated.ORDERPAGES_DRAFT_CONFIRM_BUTTONTEXT:
        return new String[] {"Make Order"};
      case Translated.ORDERPAGES_DRAFT_CREATION_FAILTEXT:
        return new String[] {"An error occurred while creating the order:\r\n", "Error window"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTONTEXT:
        return new String[] {"Save"};
      case Translated.ORDERPAGES_DRAFT_SAVE_FAILED:
        return new String[] {"An error occurred while saving the order:\r\n", "Error window"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTONTEXT:
        return new String[] {"Cancel"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTONTEXT:
        return new String[] {"Edit"};
      case Translated.ORDERPAGES_DRAFT_EDITABLE_DELETE_BUTTONTEXT:
        return new String[] {"Delete Order"};
      default:
        return new String[] {"DIALOG DOESN'T EXIST"};
    }
  }

  // Usage:
  // String[] someText = LanguageModel.GetHomePageName(LanguageModel.Translated.CONSTANT);
  public static String[] GetHomePageName(Translated name) {
    switch(language) {
      case Language.DANSK:
        return GetHomePageDkName(name);
      case Language.ENGLISH:
        return GetHomePageEnName(name);
      default:
        return GetHomePageDkName(name);
    }
  }

  private static String[] GetHomePageDkName(Translated name) {
    switch(name) {
      case Translated.HOMEPAGE_PRODUCTCOUNT_FAILTEXT:
        return new String[] {"Databasen fejlede med at tælle produkter."};
      case Translated.HOMEPAGE_GETPRODUCTS_FAILTEXT:
        return new String[] {"Databasen fejlede med at finde produkterne.\nTjek evt. dine filtre."};
      case Translated.HOMEPAGE_CONSTANTCOLUMN_HEADERTEXT:
        return new String[] {"Markér", "Detaljer"};
      case Translated.HOMEPAGE_PRESETBOX_SAVEBUTTON:
        return new String[] {"Gem"};
      case Translated.HOMEPAGE_PRESETBOX_DELETEBUTTON:
        return new String[] {"Slet"};
      default:
        return new String[] {"DIALOG EKSISTERER IKKE"};
    }
  }
  private static String[] GetHomePageEnName(Translated name) {
    switch(name) {
      case Translated.HOMEPAGE_PRODUCTCOUNT_FAILTEXT:
        return new String[] {"The database failed counting the products."};
      case Translated.HOMEPAGE_GETPRODUCTS_FAILTEXT:
        return new String[] {"The database couldn't find the products.\nTry checking your filters."};
      case Translated.HOMEPAGE_CONSTANTCOLUMN_HEADERTEXT:
        return new String[] {"Mark", "Details"};
      case Translated.HOMEPAGE_PRESETBOX_SAVEBUTTON:
        return new String[] {"Save"};
      case Translated.HOMEPAGE_PRESETBOX_DELETEBUTTON:
        return new String[] {"Delete"};
      default:
        return new String[] {"DIALOG DOESN'T EXIST"};
    }
  }

  // Usage:
  // String[] someText = LanguageModel.GetProductPagesName(LanguageModel.Translated.CONSTANT);
  public static String[] GetProductPagesName(Translated name) {
    switch(language) {
      case Language.DANSK:
        return GetProductPagesDkName(name);
      case Language.ENGLISH:
        return GetProductPagesEnName(name);
      default:
        return GetProductPagesDkName(name);
    }
  }

  private static String[] GetProductPagesDkName(Translated name) {
    switch(name) {
      case Translated.NEWPRODUCT_CONFIRM_LABELTEXT:
        return new String[] {"Lav Produkt"};
      case Translated.NEWPRODUCT_CREATEPRODUCT_FAILTEXT: case Translated.PRODUCTDETAILS_UPDATEPRODUCT_FAILTEXT:
        return new String[] {"Alle påkrævede attributter er ikke udfyldt."};
      case Translated.PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAILTEXT:
        return new String[] {"Tryk på '...' på 'Produkter' siden eller 'Markerede Produkter' popup for at se dets detaljer"};
      case Translated.PRODUCTDETAILS_CONFIRM_LABELTEXT:
        return new String[] {"Gem Ændringer"};
      case Translated.PRODUCTDETAILS_REMOVE_LABELTEXT:
        return new String[] {"Fjern Produkt"};
      case Translated.PRODUCTDETAILS_REMOVE_OPTIONPANE_TEXT:
        return new String[] {"Ja", "Nej", "Er du sikker på, at du vil fjerne produktet?", "Bekræft"};
      default:
        return new String[] {"DIALOG EKSISTERER IKKE"};
    }
  }

  private static String[] GetProductPagesEnName(Translated name) {
    switch(name) {
      case Translated.NEWPRODUCT_CONFIRM_LABELTEXT:
        return new String[] {"Make Product"};
      case Translated.NEWPRODUCT_CREATEPRODUCT_FAILTEXT: case Translated.PRODUCTDETAILS_UPDATEPRODUCT_FAILTEXT:
        return new String[] {"All required attributes are not filled."};
      case Translated.PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAILTEXT:
        return new String[] {"Press '...' on 'Products' page or 'Marked Products' popup to see its' details."};
      case Translated.PRODUCTDETAILS_CONFIRM_LABELTEXT:
        return new String[] {"Save Changes"};
      case Translated.PRODUCTDETAILS_REMOVE_LABELTEXT:
        return new String[] {"Delete Product"};
      case Translated.PRODUCTDETAILS_REMOVE_OPTIONPANE_TEXT:
        return new String[] {"Yes", "No", "Are you sure, you want to delete the product?", "Confirm window"};
      default:
        return new String[] {"DIALOG DOESN'T EXIST"};
    }
  }

  // Usage:
  // String[] someText = LanguageModel.GetInformationName(LanguageModel.Translated.CONSTANT);
  public static String[] GetInformationName(Translated name) {
    switch(language) {
      case Language.DANSK:
        return GetInformationDkName(name);
      case Language.ENGLISH:
        return GetInformationEnName(name);
      default:
        return GetInformationDkName(name);
    }
  }
  private static String[] GetInformationDkName(Translated name) {
    switch(name) {
      case Translated.SETTING_SELECTED_PRODUCT_OPENING_TYPES:
        return new String[] {"Skift", "Hold"};
      case Translated.SETTING_SELECTED_PRODUCT_SETTING_LABELNAME:
        return new String[] {"'Markerede Produkter'-listeaktiveringstilstand"};
      case Translated.INFORMATION_BUTTONSCOUNT_LABELTEXT:
        return new String[] {"Total mængde af knapper"};
      case Translated.INFORMATION_LABELSCOUNT_LABELTEXT:
        return new String[] {"Total mængde af etiketter"};
      case Translated.INFORMATION_BUY_EU_LABELTEXT:
        return new String[] {"Total Lager Værdi (Købspris), EUR"};
      case Translated.INFORMATION_BUY_DK_LABELTEXT:
        return new String[] {"Total Lager Værdi (Købspris), DKK"};
      case Translated.INFORMATION_SELL_DK_LABELTEXT:
        return new String[] {"Total Lager Værdi (Salgspris), DKK"};
      case Translated.INFORMATION_SELL_EU_LABELTEXT:
        return new String[] {"Total Lager Værdi (Salgspris), EUR"};

      case Translated.INFORMATION_BUTTONSCOUNT_FAILTEXT:
        return new String[] {"Ingen produkter kræver knapper eller fejl i optælling af databasen"};
      case Translated.INFORMATION_LABELSCOUNT_FAILTEXT:
        return new String[] {"Ingen produkter kræver etiketter eller fejl i optælling af databasen"};
      case Translated.INFORMATION_BUY_EU_FAILTEXT:
        return new String[] {"Ingen produkter med købspris eller fejl i optælling af databasen"};
      case Translated.INFORMATION_BUY_DK_FAILTEXT:
        return new String[] {"Ingen produkter med købspris eller fejl i optælling af databasen"};
      case Translated.INFORMATION_SELL_DK_FAILTEXT:
        return new String[] {"Ingen produkter med salgspris eller fejl i optælling af databasen"};
      case Translated.INFORMATION_SELL_EU_FAILTEXT:
        return new String[] {"Ingen produkter med salgspris eller fejl i optælling af databasen"};

      default:
        return new String[] {"DIALOG EKSISTERER IKKE"};
    }
  }

  private static String[] GetInformationEnName(Translated name) {
    switch(name) {
      case Translated.SETTING_SELECTED_PRODUCT_OPENING_TYPES:
        return new String[] {"Toggle", "Hold"};
      case Translated.SETTING_SELECTED_PRODUCT_SETTING_LABELNAME:
        return new String[] {"'Marked Products' activation mode"};
      case Translated.INFORMATION_BUTTONSCOUNT_LABELTEXT:
        return new String[] {"Total amount of buttons"};
      case Translated.INFORMATION_LABELSCOUNT_LABELTEXT:
        return new String[] {"Total amount of labels"};
      case Translated.INFORMATION_BUY_EU_LABELTEXT:
        return new String[] {"Inventory Value (As Bought), EUR"};
      case Translated.INFORMATION_BUY_DK_LABELTEXT:
        return new String[] {"Inventory Value (As Bought), DKK"};
      case Translated.INFORMATION_SELL_DK_LABELTEXT:
        return new String[] {"Inventory Value (As Sold), DKK"};
      case Translated.INFORMATION_SELL_EU_LABELTEXT:
        return new String[] {"Inventory Value (As Sold), EUR"};

      case Translated.INFORMATION_BUTTONSCOUNT_FAILTEXT:
        return new String[] {"No products require buttons, or error in counting in database."};
      case Translated.INFORMATION_LABELSCOUNT_FAILTEXT:
        return new String[] {"No products require labels, or error in counting in database."};
      case Translated.INFORMATION_BUY_EU_FAILTEXT: case Translated.INFORMATION_BUY_DK_FAILTEXT:
        return new String[] {"No products with a buy price or error in counting in database."};
      case Translated.INFORMATION_SELL_DK_FAILTEXT: case Translated.INFORMATION_SELL_EU_FAILTEXT:
        return new String[] {"No products with a sell price or error in counting in database."};

      default:
        return new String[] {"DIALOG DOESN'T EXIST"};
    }
  }
}
