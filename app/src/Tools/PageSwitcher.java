import java.awt.*;
import javax.swing.*;

public class PageSwitcher {
  private static int detailsId;

  public static void switchPage (Pages page) { // Recieves PAGE_NAME
    // System.out.println(page);

    // Remove old page from screen
    Component context = ((BorderLayout)Main.contextPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
    if (context != null) Main.contextPanel.remove(context);

    // Component popup = ((BorderLayout)Main.popupPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
    // if (popup != null) Main.popupPanel.remove(popup);
    Main.popupPanel.removeAll();
    PopupManager.RemoveAll();

    // BorderLayout popupLayout = (BorderLayout)Main.popupPanel.getLayout();
    // Main.popupPanel.remove(popupLayout.getLayoutComponent(BorderLayout.CENTER));
    //
    // Main.contextPanel.remove(Main.contextPanel.getLayout().getLayoutComponent(BorderLayout.CENTER));
    // Main.popupPanel.remove(Main.contextPanel.getLayout().getLayoutComponent(BorderLayout.CENTER));
    //
    // System.out.println(Main.mainPanel.getLayout().getLayoutComponent(BorderLayout.SOUTH));

    // Add new page to screen
    JPanel showedPage = null;
    Main.currentPage = page;
    switch(page) {
      case HOME_PAGE:
       Main.contextPanel.add(HomePage.MakeInstance());
       break;
      // supplier order and customer order are not singletons, since some generic components need to know where they are.
      case SUPPLIER_ORDERS: 
       Main.contextPanel.add(new SupplierOrderPage());
       break;
      case CUSTOMER_ORDERS:
       Main.contextPanel.add(new CustomerOrderPage());
       break;
      case PRODUCT_DETAILS:
       ProductDetailsPage.SetIntId(detailsId);
       Main.contextPanel.add(ProductDetailsPage.MakeInstance());
       break;
      case NEW_PRODUCT:
       Main.contextPanel.add(NewProductPage.MakeInstance());
       break;
      case INFORMATION:
       Main.contextPanel.add(InformationPage.MakeInstance());
       break;

      default:
        System.out.println("ERROR: DEFAULTED PAGE");
        showedPage = HomePage.MakeInstance();
        Main.currentPage = Pages.HOME_PAGE;
       break;
    }

    Main.contextPanel.revalidate();
    Main.contextPanel.repaint();
  }

  public static void setDetailsId(int int_id) {
    detailsId = int_id;
  }

  public static void switchPage(Pages page, int int_id) {
    setDetailsId(int_id);
    switchPage(page);
  }
}
