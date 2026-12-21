import java.math.*;
import java.util.*;
import java.util.concurrent.*;
import java.time.*;

public class MockData {
  private static final int MOCK_PRODUCT_AMOUNT = 1000000;
  private static final int MOCK_SUPP_ORDER_AMOUNT = 100000;
  private static final int MOCK_SUPP_TRANS_AMOUNT = 100;

  private static final int MOCK_CUST_ORDER_AMOUNT = 100000;
  private static final int MOCK_CUST_TRANS_AMOUNT = 40;

  private static final Random RANDOM = new Random(12345);


  // MOCK DATA CONTENT MADE BY CHATGPT
  private static String[] mock_NAME = {
      "Cotton T-Shirt", "Denim Jeans", "Wool Sweater",
      "Leather Jacket", "Linen Shirt", "Polyester Hoodie"
  }; // NAME
  
  private static String[] mock_MAT_ID = {
      "MAT001", "MAT002", "MAT003", "MAT004", "MAT005", "MAT006"
  }; // MATERIAL_ID
  
  private static String[] mock_COMP = {
      "100% Cotton", "98% Cotton, 2% Elastane", "100% Wool",
      "100% Leather", "100% Linen", "80% Polyester, 20% Cotton"
  }; // COMPOSITION
  
  private static String[] mock_DESC = {
      "Classic everyday cotton t-shirt",
      "Slim fit blue denim jeans",
      "Warm knitted wool sweater",
      "Premium black leather jacket",
      "Lightweight summer linen shirt",
      "Comfortable casual hoodie"
  }; // DESCRIPTION
  
  private static String[] mock_COMM = {
      "Popular item", "New collection", "Winter bestseller",
      "Premium quality", "Summer collection", "Limited stock"
  }; // COMMENTS
  
  private static String[] mock_SIZE = {
      "M", "32/32", "L", "XL", "M", "L"
  }; // SIZE
  
  private static BigDecimal[] mock_BUY_EUR = {
      new BigDecimal("8.50"),
      new BigDecimal("22.00"),
      new BigDecimal("35.00"),
      new BigDecimal("85.00"),
      new BigDecimal("18.50"),
      new BigDecimal("15.00")
  }; // COUNT
  
  private static BigDecimal[] mock_SELL_DKK = {
      new BigDecimal("149.95"),
      new BigDecimal("599.95"),
      new BigDecimal("899.95"),
      new BigDecimal("2499.95"),
      new BigDecimal("449.95"),
      new BigDecimal("399.95")
  }; // BUY_PRICE_EUR
  
  private static String[] mock_CATE = {
      "Clothing", "Clothing", "Clothing",
      "Outerwear", "Clothing", "Sportswear"
  }; // SELL_PRICE_DKK
  
  private static Integer[] mock_LABE = {
      2, 3, 4, 5, 2, 3
  }; // LABEL COST
  
  private static Integer[] mock_BUTT = {
      1, 4, 2, 6, 3, 2
  }; // BUTTON COST
     

  // private static Product[] mockProducts = new Product[MOCK_PRODUCT_AMOUNT];
  // private static CustomerOrder[] mockCustomerOrders = new CustomerOrder[MOCK_CUST_ORDER_AMOUNT];
  // private static SupplierOrder[] mockSupplierOrders = new SupplierOrder[MOCK_SUPP_ORDER_AMOUNT];

  public static void makeMockData() {
    Boolean firstLoop = true;
    System.out.println();
    System.out.println();
    System.out.println();
    System.out.println();

    for (int j = 0; j < 10; j++) {
      System.out.println();
      System.out.print("INSERT INTO Product(int_id, string_id, \"name\", material_id, composition, description, \"comments\", size, count, buy_price_eur, sell_price_dkk, category, labels, buttons, hidden) VALUES ");

      for (int i = 0+(int)(j*MOCK_PRODUCT_AMOUNT/10); i < (int)(MOCK_PRODUCT_AMOUNT/10)+(int)(j*MOCK_PRODUCT_AMOUNT/10); i++) {
        AttributeValueMap mockMap = new AttributeValueMap();
        mockMap.Put(Attribute.ID,             "Mock_" + i);
        mockMap.Put(Attribute.NAME,           mock_NAME[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.MATERIAL_ID,    mock_MAT_ID[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.COMPOSITION,    mock_COMP[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.DESCRIPTION,    mock_DESC[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.COMMENTS,       mock_COMM[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.SIZE,           mock_SIZE[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.COUNT,          RANDOM.nextInt(6));
        mockMap.Put(Attribute.BUY_PRICE_EUR,  mock_BUY_EUR[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.SELL_PRICE_DKK, mock_SELL_DKK[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.CATEGORY,       mock_CATE[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.LABEL_COST,     mock_LABE[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.BUTTON_COST,    mock_BUTT[RANDOM.nextInt(6)]);
        mockMap.Put(Attribute.HIDDEN, false);
        Product p = new Product(i, mockMap);
        // mockProducts[i] = p;
        
        if (i > 0) System.out.print(",");
        System.out.print("(" + p.GetId());
        for (Attribute a : Attribute.values()) {
          if (AttributeDescriber.Generated(a))
            continue;
          System.out.print("," + (AttributeDescriber.TypeOf(a) == Type.STRING ? ("'" + p.GetObject(a) + "'" ) : p.GetObject(a)));
        }
        System.out.print(")");
      }
      System.out.print(";");
    }
  }

  //   for (int i = 0; i < MOCK_SUPP_ORDER_AMOUNT; i++) {
  //     SupplierOrder mockOrder = new SupplierOrder(i, RandomDate(LocalDate.of(2020,1,1), LocalDate.now()), true);
  //
  //     HashSet<Integer> usedProducts = new HashSet<Integer>();
  //
  //     for (int j = 0; j < MOCK_SUPP_TRANS_AMOUNT; j++) {
  //       int id;
  //
  //       do {
  //         id = (int)(Math.random()*1000);
  //       } while (!usedProducts.add(id));
  //
  //       mockOrder.AddTransaction(new Transaction(
  //           id,
  //           "Mock_" + id,
  //           mockProducts[id].GetString(Attribute.NAME),
  //           (int)(Math.random()*5),
  //           mockProducts[id].GetDecimal(Attribute.BUY_PRICE_EUR)
  //         ));
  //     }
  //     mockSupplierOrders[i] = mockOrder;
  //   }
  //
  //
  //   for (int i = 0; i < MOCK_CUST_ORDER_AMOUNT; i++) {
  //     CustomerOrder mockOrder = new CustomerOrder(i, RandomDate(LocalDate.of(2020,1,1), LocalDate.now()), true);
  //
  //     HashSet<Integer> usedProducts = new HashSet<Integer>();
  //
  //     for (int j = 0; j < MOCK_CUST_TRANS_AMOUNT; j++) {
  //       int id;
  //
  //       do {
  //         id = (int)(Math.random()*1000);
  //       } while (!usedProducts.add(id));
  //
  //       mockOrder.AddTransaction(new Transaction(
  //           id,
  //           "Mock_" + id,
  //           mockProducts[id].GetString(Attribute.NAME),
  //           (int)(Math.random()*5),
  //           mockProducts[id].GetDecimal(Attribute.SELL_PRICE_DKK)
  //         ));
  //     }
  //     mockCustomerOrders[i] = mockOrder;
  //   }
  //   System.out.println();
  //   System.out.println();
  //   System.out.println();
  //
  //   Boolean firstLoop = true;
  //   // String productSQL = "INSERT INTO Product(int_id, string_id, \"name\", material_id, composition, description, \"comments\", size, count, buy_price_eur, sell_price_dkk, category, labels, buttons, hidden) VALUES ";
  //   System.out.print("INSERT INTO Product(int_id, string_id, \"name\", material_id, composition, description, \"comments\", size, count, buy_price_eur, sell_price_dkk, category, labels, buttons, hidden) VALUES ");
  //   for (Product p : mockProducts) {
  //     if (!firstLoop) System.out.print(",");
  //     // productSQL += "(" + p.GetId();
  //     System.out.print("(" + p.GetId());
  //     for (Attribute a : Attribute.values()) {
  //       if (AttributeDescriber.Generated(a))
  //         continue;
  //       // productSQL += "," + (AttributeDescriber.TypeOf(a) == Type.STRING ? ("'" + p.GetObject(a) + "'" ) : p.GetObject(a));
  //       System.out.print("," + (AttributeDescriber.TypeOf(a) == Type.STRING ? ("'" + p.GetObject(a) + "'" ) : p.GetObject(a)));
  //     }
  //     // productSQL += "),";
  //     System.out.print(")");
  //   }
  //   productSQL = productSQL.substring(0, productSQL.length()-1) + ";";
  //
  //   String supplierSQL = "INSERT INTO SupplierOrder(supplier_order_id, date, finished) VALUES ";
  //   for (SupplierOrder o : mockSupplierOrders) {
  //     supplierSQL += "(" + o.GetId();
  //     supplierSQL += "," + "'" + o.GetDate().toString() + "'";
  //     supplierSQL += ",1";
  //     supplierSQL += "),";
  //   }
  //   supplierSQL = supplierSQL.substring(0, supplierSQL.length()-1) + ";";
  //
  //   String supplierTransactionSQL = "INSERT INTO SupplierTransaction(supplier_order_id, product_id, count, price) VALUES ";
  //   for (SupplierOrder o : mockSupplierOrders) {
  //     for (Transaction t : o.GetTransactions()) {
  //       supplierTransactionSQL += "(" + o.GetId();
  //       supplierTransactionSQL += "," + t.GetIntId();
  //       supplierTransactionSQL += "," + t.GetCount();
  //       supplierTransactionSQL += "," + t.GetPrice().toString().replace(",",".") + "),";
  //     }
  //   }
  //   supplierTransactionSQL = supplierTransactionSQL.substring(0, supplierTransactionSQL.length()-1) + ";";
  //
  //   String customerSQL = "INSERT INTO CustomerOrder(customer_order_id, date, finished) VALUES ";
  //   for (CustomerOrder o : mockCustomerOrders) {
  //     customerSQL += "(" + o.GetId();
  //     customerSQL += "," + "'" + o.GetDate().toString() + "'";
  //     customerSQL += ",1";
  //     customerSQL += "),";
  //   }
  //   customerSQL = customerSQL.substring(0, customerSQL.length()-1) + ";";
  //
  //   String customerTransactionSQL = "INSERT INTO CustomerTransaction(customer_order_id, product_id, count, price) VALUES ";
  //   for (CustomerOrder o : mockCustomerOrders) {
  //     for (Transaction t : o.GetTransactions()) {
  //       customerTransactionSQL += "(" + o.GetId();
  //       customerTransactionSQL += "," + t.GetIntId();
  //       customerTransactionSQL += "," + t.GetCount();
  //       customerTransactionSQL += "," + t.GetPrice().toString().replace(",",".") + "),";
  //     }
  //   }
  //   customerTransactionSQL = customerTransactionSQL.substring(0, customerTransactionSQL.length()-1) + ";";
  //
  //
  //
  //   System.out.println(customerSQL);
  //   System.out.println(customerTransactionSQL);
  //   System.out.println(supplierSQL);
  //   System.out.println(supplierTransactionSQL);
  //   System.out.println(productSQL);
  // }
  //
  // // function from chatgpt
  // private static LocalDate RandomDate(LocalDate start, LocalDate end) {
  //     return LocalDate.ofEpochDay(
  //         RANDOM.nextLong(start.toEpochDay(), (long)(end.toEpochDay()) + 1)
  //     );
  // }
}
