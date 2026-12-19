import java.awt.*;
import javax.swing.*;

public class PageSwitcher {
  private static int detailsId;

  // Switches the page
  public static void switchPage (Pages page) { // Recieves PAGE_NAME

    // Remove old page from screen
    Component context = ((BorderLayout)Main.GetContextPanel().getLayout()).getLayoutComponent(BorderLayout.CENTER);
    if (context != null) Main.GetContextPanel().remove(context);

    // Old code to remove component in popupPanel's BorderLayout.CENTER
    // Component popup = ((BorderLayout)Main.popupPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
    // if (popup != null) Main.popupPanel.remove(popup);

    // Removes all popups
    Main.GetPopupPanel().removeAll();
    PopupManager.RemoveAll();

    // Add new page to screen
    JPanel showedPage = null;
    Main.SetCurrentPage(page);
    switch(page) {
      case HOME_PAGE:
       Main.GetContextPanel().add(HomePage.MakeInstance());
       break;
      case SUPPLIER_ORDERS:
        Main.GetContextPanel().add(SupplierOrderPage.GetInstance());
       break;
      case CUSTOMER_ORDERS:
        Main.GetContextPanel().add(CustomerOrderPage.GetInstance());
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

    Main.ReloadWindow();
  }

  // Set int id for product details
  public static void setDetailsId(int int_id) {
    detailsId = int_id;
  }

  // switchPage overload with an int_id
  public static void switchPage(Pages page, int int_id) {
    setDetailsId(int_id);
    switchPage(page);
  }
}
