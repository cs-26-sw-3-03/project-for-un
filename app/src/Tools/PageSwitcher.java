import java.awt.*;
import javax.swing.*;

public class PageSwitcher {
  private static int detailsId;

  public static void switchPage (Pages page) { // Recieves PAGE_NAME
    // System.out.println(page);

    // Remove old page from screen
    Component context = ((BorderLayout)Main.GetContextPanel().getLayout()).getLayoutComponent(BorderLayout.CENTER);
    if (context != null) Main.GetContextPanel().remove(context);

    // Component popup = ((BorderLayout)Main.popupPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
    // if (popup != null) Main.popupPanel.remove(popup);
    Main.GetPopupPanel().removeAll();
    PopupManager.RemoveAll();

    // Add new page to screen
    JPanel showedPage = null;
    Main.SetCurrentPage(page);
    switch(page) {
      case HOME_PAGE:
       Main.GetContextPanel().add(HomePage.MakeInstance());
       break;
      // supplier order and customer order are not singletons, since some generic components need to know where they are.
      case SUPPLIER_ORDERS: 
       Main.GetContextPanel().add(new SupplierOrderPage());
       break;
      case CUSTOMER_ORDERS:
       Main.GetContextPanel().add(new CustomerOrderPage());
       break;
      case PRODUCT_DETAILS:
       ProductDetailsPage.SetIntId(detailsId);
       Main.GetContextPanel().add(ProductDetailsPage.MakeInstance());
       break;
      case NEW_PRODUCT:
       Main.GetContextPanel().add(NewProductPage.MakeInstance());
       break;
      case INFORMATION:
       Main.GetContextPanel().add(InformationPage.MakeInstance());
       break;

      default:
        System.out.println("ERROR: DEFAULTED PAGE");
        showedPage = HomePage.MakeInstance();
        Main.SetCurrentPage(Pages.HOME_PAGE);
       break;
    }

    Main.GetContextPanel().revalidate();
    Main.GetContextPanel().repaint();
  }

  public static void setDetailsId(int int_id) {
    detailsId = int_id;
  }

  public static void switchPage(Pages page, int int_id) {
    setDetailsId(int_id);
    switchPage(page);
  }
}
