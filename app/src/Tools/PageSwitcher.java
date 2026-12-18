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

    // BorderLayout popupLayout = (BorderLayout)Main.popupPanel.getLayout();
    // Main.popupPanel.remove(popupLayout.getLayoutComponent(BorderLayout.CENTER));
    //
    // Main.contextpanel.remove(Main.contextPanel.getLayout().getLayoutComponent(BorderLayout.CENTER));
    // Main.popupPanel.remove(Main.contextPanel.getLayout().getLayoutComponent(BorderLayout.CENTER));
    //
    // System.out.println(Main.mainPanel.getLayout().getLayoutComponent(BorderLayout.SOUTH));

    // Add new page to screen
    JPanel showedPage = null;
    Main.SetCurrentPage(page);
    switch(page) {
      case HOME_PAGE:
        Main.GetContextPanel().add(HomePage.MakeInstance());
       break;
      case SUPPLIER_ORDERS:
        Main.GetContextPanel().add(new SupplierOrderPage());
       break;
      case CUSTOMER_ORDERS:
        Main.GetContextPanel().add(new CustomerOrderPage());
       break;
      case PRODUCT_DETAILS:
        Main.GetContextPanel().add(new ProductDetailsPage(detailsId));
       break;
      case NEW_PRODUCT:
        Main.GetContextPanel().add(new NewProductPage());
       break;
      case INFORMATION:
        Main.GetContextPanel().add(new InformationPage());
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
