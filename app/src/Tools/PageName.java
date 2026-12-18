public class PageName {
  // Get danish pretty(for frontend visuals) name of pages
  public static String GetDkName(Pages page) {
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
}
