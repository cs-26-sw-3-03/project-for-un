public class PageName {

  public static String GetName(Pages page) {
      switch(TranslateModule.GetLanguage()) {
        case TranslateModule.Language.DANSK:
          return GetDkName(page);
        case TranslateModule.Language.ENGLISH:
          return GetEnName(page);
        default:
          return GetDkName(page);
      }
  }

  // Get danish pretty(for frontend visuals) name of pages
  private static String GetDkName(Pages page) {
    switch(page) {
      case Pages.HOME_PAGE:
        return "Produkter";
      case Pages.SUPPLIER_ORDERS:
        return "Leverandørordrer";
      case Pages.CUSTOMER_ORDERS:
        return "Kundeordrer";
      case Pages.PRODUCT_DETAILS:
        return "Produktdetaljer";
      case Pages.NEW_PRODUCT:
        return "Nyt produkt";
      case Pages.INFORMATION:
        return "Information";
    }
    System.out.println("PAGE " + page + " DOESN'T EXIST - NO NAME");
    return "Sidenavn findes ikke";
  }

  private static String GetEnName(Pages page) {
    switch(page) {
      case Pages.HOME_PAGE:
        return "Products";
      case Pages.SUPPLIER_ORDERS:
        return "Supplier Orders";
      case Pages.CUSTOMER_ORDERS:
        return "Customer Orders";
      case Pages.PRODUCT_DETAILS:
        return "Product Details";
      case Pages.NEW_PRODUCT:
        return "New Product";
      case Pages.INFORMATION:
        return "Information";
    }
    System.out.println("PAGE " + page + " DOESN'T EXIST - NO NAME");
    return "PAGE DOESNT EXIST";
  }
}
