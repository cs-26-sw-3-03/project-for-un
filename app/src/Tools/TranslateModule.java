public class TranslateModule {

  private static Language language;
  
  // Language center with DkName and EnName of frontend visual text
  public enum Language {
    DANSK,
    ENGLISH
  }
  
  public static void Load() {
    try {
      language = Language.valueOf(Settings.GetSetting("LANGUAGE"));
    } catch (java.lang.IllegalArgumentException e) {
      language = Language.ENGLISH;
    }
  }

  public static Language GetLanguage() {
    return language;
  }
  public static void SetLanguage(Language l) {
    if (l != null)
      language = l;
  }

  public enum Text {
    SETTING_SELECTED_PRODUCT_OPENING_TYPES,
    SETTING_SELECTED_PRODUCT_SETTING_LABELNAME,
    SETTING_LANGUAGE_LABELNAME,
    SETTING_LANGUAGE_OPTIONS,

    INFORMATION_BUTTONSCOUNT_LABEL,
    INFORMATION_LABELSCOUNT_LABEL,
    INFORMATION_BUY_EU_LABEL,
    INFORMATION_BUY_DK_LABEL,
    INFORMATION_SELL_DK_LABEL,
    INFORMATION_SELL_EU_LABEL,
    INFORMATION_BUTTONSCOUNT_FAIL,
    INFORMATION_LABELSCOUNT_FAIL,
    INFORMATION_BUY_EU_FAIL,
    INFORMATION_BUY_DK_FAIL,
    INFORMATION_SELL_DK_FAIL,
    INFORMATION_SELL_EU_FAIL,
    INFORMATION_BUTTONSADD_BUTTON,
    INFORMATION_BUTTONSRESET_BUTTON,
    INFORMATION_LABELSADD_BUTTON,
    INFORMATION_LABELSRESET_BUTTON,
    INFORMATION_LABELSCOUNT_RESET_OPTIONS,
    INFORMATION_BUTTONSCOUNT_RESET_OPTIONS,

    NEWPRODUCT_CONFIRM_LABEL,
    NEWPRODUCT_CREATEPRODUCT_FAIL,

    PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAIL,
    PRODUCTDETAILS_CONFIRM_LABEL,
    PRODUCTDETAILS_UPDATEPRODUCT_FAIL,
    PRODUCTDETAILS_REMOVE_LABEL,
    PRODUCTDETAILS_REMOVE_OPTIONPANE_OPTIONS,

    HOMEPAGE_PRODUCTCOUNT_FAIL,
    HOMEPAGE_GETPRODUCTS_FAIL,
    HOMEPAGE_CONSTANTCOLUMN_HEADER,
    HOMEPAGE_PRESETBOX_SAVEBUTTON,
    HOMEPAGE_PRESETBOX_DELETEBUTTON,

    ORDERPAGES_ORDERS_COLUMN_NAMES,
    ORDERPAGES_NO_ORDER_FAIL,
    ORDERPAGES_HEADER_FIELDS,
    ORDERPAGES_DRAFT_COLUMN_NAMES,
    ORDERPAGES_ORDER_DELETION_FAIL,
    ORDERPAGES_ORDER_COMPLETION_FAIL,
    ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAIL,
    ORDERPAGES_CANCEL_ORDER_CONFIRM,
    ORDERPAGES_DRAFT_CONFIRM_BUTTON,
    ORDERPAGES_DRAFT_CREATION_FAIL,
    ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTON,
    ORDERPAGES_DRAFT_SAVE_FAILED,
    ORDERPAGES_DRAFT_CANCEL_BUTTON,
    ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTON,
    ORDERPAGES_ONGOING_COMPLETE_BUTTON,
    ORDERPAGES_EDITABLE_DELETE_BUTTON,
    ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTON,
    ORDERPAGES_UPDATE_DELIVERY_DATE_FAIL,

    MARKEDLIST_NO_MARKED_FAIL,
    MARKEDLIST_RETURN,
    MARKEDLIST_ADD_CUSTOMERORDER,
    MARKEDLIST_ADD_SUPPLIERORDER
  }

  public static String[] GetTranslatedString(Text name) {
    switch(language) {
      case Language.DANSK:
        return GetTranslatedDkString(name);
      case Language.ENGLISH:
        return GetTranslatedEnString(name);
      default:
        return GetTranslatedDkString(name);
    }
  }

  // Usage:
  // String[] someText = LanguageModel.GetOrderPagesName(LanguageModel.Translated.CONSTANT);
  private static String[] GetTranslatedDkString(Text name) {
    switch(name) {
      case Text.ORDERPAGES_ORDERS_COLUMN_NAMES:
        return new String[] {"Status", "ID", "Ordredato", "Leveringsdato"};
      case Text.ORDERPAGES_NO_ORDER_FAIL:
        return new String[] {"Kunne ikke hente ordren", "Fejl"};
      case Text.ORDERPAGES_HEADER_FIELDS:
        return new String[] {"Ordrenummer: ", "Ordredato: ", "Leveringsdato: "};
      case Text.ORDERPAGES_DRAFT_COLUMN_NAMES:
        return new String[] {"Fjern", "Produkt-id", "Produktnavn", "Antal"};
      case Text.ORDERPAGES_ORDER_DELETION_FAIL:
        return new String[] {"Der opstod en fejl med at slette ordren:\r\n", "Fejl"};
      case Text.ORDERPAGES_ORDER_COMPLETION_FAIL:
        return new String[] {"Der opstod en fejl med at gennemføre ordren:\r\n", "Fejl"};
      case Text.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAIL:
        return new String[] {"Tilføj mindst én vare til ordren"};
      case Text.ORDERPAGES_CANCEL_ORDER_CONFIRM:
        return new String[] {"Er du sikker på, at du vil annullere?\nOrdren vil vende tilbage til den tilstand den var i sidst den blev gemt.", "Annuler"};
      case Text.ORDERPAGES_DRAFT_CONFIRM_BUTTON:
        return new String[] {"Lav Ordre"};
      case Text.ORDERPAGES_DRAFT_CREATION_FAIL:
        return new String[] {"Der opstod en fejl med at oprette ordren:\r\n", "Fejl"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTON:
        return new String[] {"Gem"};
      case Text.ORDERPAGES_DRAFT_SAVE_FAILED:
        return new String[] {"Der opstod en fejl med at gemme ordren:\r\n", "Fejl"};
      case Text.ORDERPAGES_DRAFT_CANCEL_BUTTON:
        return new String[] {"Annuler"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTON:
        return new String[] {"Rediger"};
      case Text.ORDERPAGES_ONGOING_COMPLETE_BUTTON:
        return new String[] {"Gennemfør ordre"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTON:
        return new String[] {"Annuler ordre"};
      case Text.ORDERPAGES_EDITABLE_DELETE_BUTTON:
        return new String[] {"Slet ordre"};
      case Text.ORDERPAGES_UPDATE_DELIVERY_DATE_FAIL:
        return new String[] {"Kunne ikke gemme leveringsdatoen i databasen. Tjek evt. formateringen.", "Fejl"};


      case Text.HOMEPAGE_PRODUCTCOUNT_FAIL:
        return new String[] {"Databasen fejlede med at tælle produkter."};
      case Text.HOMEPAGE_GETPRODUCTS_FAIL:
        return new String[] {"Databasen fejlede med at finde produkterne.\nTjek evt. dine filtre."};
      case Text.HOMEPAGE_CONSTANTCOLUMN_HEADER:
        return new String[] {"Markér", "Detaljer"};
      case Text.HOMEPAGE_PRESETBOX_SAVEBUTTON:
        return new String[] {"Gem"};
      case Text.HOMEPAGE_PRESETBOX_DELETEBUTTON:
        return new String[] {"Slet"};


      case Text.NEWPRODUCT_CONFIRM_LABEL:
        return new String[] {"Lav Produkt"};
      case Text.NEWPRODUCT_CREATEPRODUCT_FAIL: case Text.PRODUCTDETAILS_UPDATEPRODUCT_FAIL:
        return new String[] {"Alle påkrævede attributter er ikke udfyldt."};


      case Text.PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAIL:
        return new String[] {"Tryk på '...' på 'Produkter'-siden eller listen af 'Markerede Produkter' for at se dets detaljer"};
      case Text.PRODUCTDETAILS_CONFIRM_LABEL:
        return new String[] {"Gem Ændringer"};
      case Text.PRODUCTDETAILS_REMOVE_LABEL:
        return new String[] {"Fjern Produkt"};
      case Text.PRODUCTDETAILS_REMOVE_OPTIONPANE_OPTIONS:
        return new String[] {"Ja", "Nej", "Er du sikker på, at du vil fjerne produktet?", "Bekræft"};


      case Text.SETTING_SELECTED_PRODUCT_OPENING_TYPES:
        return new String[] {"Skift", "Hold"};
      case Text.SETTING_SELECTED_PRODUCT_SETTING_LABELNAME:
        return new String[] {"'Markerede Produkter'-listeaktiveringstilstand"};
      case Text.SETTING_LANGUAGE_LABELNAME:
        return new String[] {"Vælg sprog"};
      case Text.SETTING_LANGUAGE_OPTIONS:
        return new String[] {"DANSK", "ENGLISH"};


      case Text.INFORMATION_BUTTONSCOUNT_LABEL:
        return new String[] {"Leverandørens forventede mængde knapper"};
      case Text.INFORMATION_LABELSCOUNT_LABEL:
        return new String[] {"Leverandørens forventede mængde etiketter"};
      case Text.INFORMATION_BUY_EU_LABEL:
        return new String[] {"Total Lager Værdi (Købspris), EUR"};
      case Text.INFORMATION_BUY_DK_LABEL:
        return new String[] {"Total Lager Værdi (Købspris), DKK"};
      case Text.INFORMATION_SELL_DK_LABEL:
        return new String[] {"Total Lager Værdi (Salgspris), DKK"};
      case Text.INFORMATION_SELL_EU_LABEL:
        return new String[] {"Total Lager Værdi (Salgspris), EUR"};
      case Text.INFORMATION_BUTTONSCOUNT_FAIL:
        return new String[] {"Fejl i optælling af databasen."};
      case Text.INFORMATION_LABELSCOUNT_FAIL:
          return new String[] {"Fejl i optælling af databasen."};
      case Text.INFORMATION_BUY_EU_FAIL: case Text.INFORMATION_BUY_DK_FAIL:
        return new String[] {"Fejl i optælling af databasen"};
      case Text.INFORMATION_SELL_EU_FAIL: case Text.INFORMATION_SELL_DK_FAIL:
        return new String[] {"Fejl i optælling af databasen"};
      case Text.INFORMATION_BUTTONSADD_BUTTON:
        return new String[] {"Tilføj"};
      case Text.INFORMATION_LABELSADD_BUTTON:
        return new String[] {"Tilføj"};
      case Text.INFORMATION_BUTTONSRESET_BUTTON:
        return new String[] {"Nulstil"};
      case Text.INFORMATION_LABELSRESET_BUTTON:
        return new String[] {"Nulstil"};
      case INFORMATION_BUTTONSCOUNT_RESET_OPTIONS:
        return new String[] {"Ja", "Nej", "Er du sikker på, at du vil nulstille antal knapper for leverandøren?", "Bekræftelse"};
      case INFORMATION_LABELSCOUNT_RESET_OPTIONS:
        return new String[] {"Ja", "Nej", "Er du sikker på, at du vil nulstille antal etiketter for leverandøren?", "Bekræftelse"};
      case Text.MARKEDLIST_NO_MARKED_FAIL:
        return new String [] {"Tilføj produker ved at bruge makerknappen i venstre side af 'Produker'-siden"};
      case Text.MARKEDLIST_RETURN:
        return new String [] {"Tilbage"};
      case Text.MARKEDLIST_ADD_CUSTOMERORDER:
        return new String [] {"Tilføj til en kunde-ordre"};
      case Text.MARKEDLIST_ADD_SUPPLIERORDER:
        return new String [] {"Tilføj til en leverandør-ordre"};  
      default:
        return new String[] {"DIALOG EKSISTERER IKKE"};
    }
  }

  private static String[] GetTranslatedEnString(Text name) {
    switch(name) {
      case Text.ORDERPAGES_ORDERS_COLUMN_NAMES:
        return new String[] {"Status", "ID", "Order Date", "Delivery Date"};
      case Text.ORDERPAGES_NO_ORDER_FAIL:
        return new String[] {"Couldn't fetch the order.", "Error window"};
      case Text.ORDERPAGES_HEADER_FIELDS:
        return new String[] {"Order number: ", "Order date: ", "Delivery date: "};
      case Text.ORDERPAGES_DRAFT_COLUMN_NAMES:
        return new String[] {"Remove", "Product-id", "Product name", "Count"};
      case Text.ORDERPAGES_ORDER_DELETION_FAIL:
        return new String[] {"An error occurred while deleting the order:\r\n", "Error window"};
      case Text.ORDERPAGES_ORDER_COMPLETION_FAIL:
        return new String[] {"An error occurred while confirming the order:\r\n", "Error window"};
      case Text.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAIL:
        return new String[] {"Please add at least 1 product to the order"};
      case Text.ORDERPAGES_CANCEL_ORDER_CONFIRM:
        return new String[] {"Are you sure you want to cancel?\nThe order will return back to what it was last save.", "Cancel"};
      case Text.ORDERPAGES_DRAFT_CONFIRM_BUTTON:
        return new String[] {"Make Order"};
      case Text.ORDERPAGES_DRAFT_CREATION_FAIL:
        return new String[] {"An error occurred while creating the order:\r\n", "Error window"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTON:
        return new String[] {"Save"};
      case Text.ORDERPAGES_DRAFT_SAVE_FAILED:
        return new String[] {"An error occurred while saving the order:\r\n", "Error window"};
      case Text.ORDERPAGES_DRAFT_CANCEL_BUTTON:
        return new String[] {"Cancel"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTON:
        return new String[] {"Edit"};
      case Text.ORDERPAGES_ONGOING_COMPLETE_BUTTON:
        return new String[] {"Complete order"};
      case Text.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTON:
        return new String[] {"Annuler ordre"};
      case Text.ORDERPAGES_EDITABLE_DELETE_BUTTON:
        return new String[] {"Delete Order"};
      case Text.ORDERPAGES_UPDATE_DELIVERY_DATE_FAIL:
        return new String[] {"Could not save the delivery date to the database. Try checking the formatting of the date.", "Error window"};


      case Text.HOMEPAGE_PRODUCTCOUNT_FAIL:
        return new String[] {"The database failed counting the products."};
      case Text.HOMEPAGE_GETPRODUCTS_FAIL:
        return new String[] {"The database couldn't find the products.\nTry checking your filters."};
      case Text.HOMEPAGE_CONSTANTCOLUMN_HEADER:
        return new String[] {"Mark", "Details"};
      case Text.HOMEPAGE_PRESETBOX_SAVEBUTTON:
        return new String[] {"Save"};
      case Text.HOMEPAGE_PRESETBOX_DELETEBUTTON:
        return new String[] {"Delete"};


      case Text.NEWPRODUCT_CONFIRM_LABEL:
        return new String[] {"Make Product"};
      case Text.NEWPRODUCT_CREATEPRODUCT_FAIL: case Text.PRODUCTDETAILS_UPDATEPRODUCT_FAIL:
        return new String[] {"All required attributes are not filled."};


      case Text.PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAIL:
        return new String[] {"Press '...' on the 'Products' page or the 'Marked Products' popup to see its' details."};
      case Text.PRODUCTDETAILS_CONFIRM_LABEL:
        return new String[] {"Save Changes"};
      case Text.PRODUCTDETAILS_REMOVE_LABEL:
        return new String[] {"Delete Product"};
      case Text.PRODUCTDETAILS_REMOVE_OPTIONPANE_OPTIONS:
        return new String[] {"Yes", "No", "Are you sure, you want to delete the product?", "Confirm window"};


      case Text.SETTING_SELECTED_PRODUCT_OPENING_TYPES:
        return new String[] {"Toggle", "Hold"};
      case Text.SETTING_SELECTED_PRODUCT_SETTING_LABELNAME:
        return new String[] {"'Marked Products' activation mode"};
      case Text.SETTING_LANGUAGE_LABELNAME:
        return new String[] {"Choose Language"};
      case Text.SETTING_LANGUAGE_OPTIONS:
        return new String[] {"DANSK", "ENGLISH"};


      case Text.INFORMATION_BUTTONSCOUNT_LABEL:
        return new String[] {"Amount of buttons supplier is expected to have."};
      case Text.INFORMATION_LABELSCOUNT_LABEL:
        return new String[] {"Amount of labels supplier is expected to have."};
      case Text.INFORMATION_BUY_EU_LABEL:
        return new String[] {"Inventory Value (As Bought), EUR"};
      case Text.INFORMATION_BUY_DK_LABEL:
        return new String[] {"Inventory Value (As Bought), DKK"};
      case Text.INFORMATION_SELL_DK_LABEL:
        return new String[] {"Inventory Value (As Sold), DKK"};
      case Text.INFORMATION_SELL_EU_LABEL:
        return new String[] {"Inventory Value (As Sold), EUR"};
      case Text.INFORMATION_BUTTONSCOUNT_FAIL:
        return new String[] {"Error in counting in database."};
      case Text.INFORMATION_LABELSCOUNT_FAIL:
        return new String[] {"Error in counting in database."};
      case Text.INFORMATION_BUY_EU_FAIL: case Text.INFORMATION_BUY_DK_FAIL:
        return new String[] {"No products with a buy price", "Error in counting in database."};
      case Text.INFORMATION_SELL_DK_FAIL: case Text.INFORMATION_SELL_EU_FAIL:
        return new String[] {"No products with a sell price", "Error in counting in database."};
      case Text.INFORMATION_BUTTONSADD_BUTTON:
        return new String[] {"Add"};
      case Text.INFORMATION_LABELSADD_BUTTON:
        return new String[] {"Add"};
      case Text.INFORMATION_BUTTONSRESET_BUTTON:
        return new String[] {"Reset"};
      case Text.INFORMATION_LABELSRESET_BUTTON:
        return new String[] {"Reset"};
      case INFORMATION_BUTTONSCOUNT_RESET_OPTIONS:
        return new String[] {"Yes", "No", "Are you sure you want to reset buttons count for the supplier?", "Confirmation"};
      case INFORMATION_LABELSCOUNT_RESET_OPTIONS:
        return new String[] {"Yes", "No", "Are you sure you want to reset labels count for the supplier?", "Confirmation"};
      case Text.MARKEDLIST_NO_MARKED_FAIL:
        return new String [] {"Add products by marking them on the 'Products' page"};
      case Text.MARKEDLIST_RETURN:
        return new String [] {"Back"};
      case Text.MARKEDLIST_ADD_CUSTOMERORDER:
        return new String [] {"Add to a customer order"};
      case Text.MARKEDLIST_ADD_SUPPLIERORDER:
        return new String [] {"Add to a supplier order"};  
      default:
        return new String[] {"DIALOG DOESN'T EXIST"};
    }
  }
}
