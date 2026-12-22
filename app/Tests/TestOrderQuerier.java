import java.sql.SQLException;
import java.time.LocalDate;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TestOrderQuerier {

    @Test
    void testCustomerOrder() throws SQLException {

        Product product = null;
        Integer orderId = null;

        try {
            AttributeValueMap map = new AttributeValueMap();
            map.Put(Attribute.ID, "OT1");
            map.Put(Attribute.NAME, "order test product");
            map.Put(Attribute.MATERIAL_ID, "test-mat");
            map.Put(Attribute.SIZE, "M");
            map.Put(Attribute.COUNT, 5);
            map.Put(Attribute.HIDDEN, false);
            map.Put(Attribute.CATEGORY, "TEST");

            product = ProductQuerier.MakeProduct(map);

            LocalDate date = LocalDate.now();
            CustomerOrder order = new CustomerOrder(date);

            Transaction transaction1 = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"));

            order.AddTransaction(transaction1);

            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            CustomerOrder created = querier.MakeOrder(order, OrderStatus.ONGOING);
            orderId = created.GetId();

            CustomerOrder fetched = querier.GetOrder(created.GetId());

            // verify that the retrieved order matches the expected values
            assertNotNull(fetched);
            assertEquals(created.GetId(), fetched.GetId());
            assertEquals(OrderStatus.ONGOING, fetched.GetStatus());
            assertEquals(date, fetched.GetDate());

            // verify that the order contains the expected transaction
            assertEquals(1, fetched.GetTransactions().size());

            Transaction fetchedTransaction = fetched.GetTransactions().get(0);

            assertEquals(product.GetId(), fetchedTransaction.GetIntId());
            assertEquals(3, fetchedTransaction.GetCount());
            assertEquals(new BigDecimal("49.95"), fetchedTransaction.GetPrice());
        } finally {
            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            if (orderId != null) {querier.DeleteOrder(orderId);}
            if (product != null) {ProductQuerier.DeleteProduct(product.GetId());}
        }
    }

    @Test
    void testDeleteOrder() throws SQLException {

        Product product = null;
        Integer orderId = null;

        try { 
            AttributeValueMap map = new AttributeValueMap();
            map.Put(Attribute.ID, "OTD1");
            map.Put(Attribute.NAME, "delete test product");
            map.Put(Attribute.MATERIAL_ID, "test-mat");
            map.Put(Attribute.SIZE, "M");
            map.Put(Attribute.COUNT, 5);
            map.Put(Attribute.HIDDEN, false);
            map.Put(Attribute.CATEGORY, "TEST");

            product = ProductQuerier.MakeProduct(map);

            LocalDate date = LocalDate.now();
            CustomerOrder order = new CustomerOrder(date);

            Transaction transaction2 = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"));

            order.AddTransaction(transaction2);

            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            CustomerOrder created = querier.MakeOrder(order, OrderStatus.ONGOING);
            orderId = created.GetId();

            // verify that the order exists before deletion
            assertNotNull(querier.GetOrder(orderId));
            assertEquals(1, querier.GetTransactions(orderId).size());
            int deletedOrderId = orderId;

            querier.DeleteOrder(deletedOrderId);
            orderId = null;

            // verify that the order and its transactions have been deleted
            assertNull(querier.GetOrder(deletedOrderId));
            assertTrue(querier.GetTransactions(deletedOrderId).isEmpty());

        } finally {
            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            if (orderId != null) {querier.DeleteOrder(orderId);}
            if (product != null) {ProductQuerier.DeleteProduct(product.GetId());}
        }
    }

    @Test
    void testGroupedTransactions() throws SQLException {

        Product product = null;
        Integer orderId = null;

        try {
            AttributeValueMap map = new AttributeValueMap();
            map.Put(Attribute.ID, "OTG1");
            map.Put(Attribute.NAME, "grouped test product");
            map.Put(Attribute.MATERIAL_ID, "test-mat");
            map.Put(Attribute.SIZE, "M");
            map.Put(Attribute.COUNT, 5);
            map.Put(Attribute.HIDDEN, false);
            map.Put(Attribute.CATEGORY, "TEST");

            product = ProductQuerier.MakeProduct(map);

            LocalDate date = LocalDate.now();
            CustomerOrder order = new CustomerOrder(date);

            Transaction transaction3 = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 2, new BigDecimal("49.95"));

            Transaction transaction4 = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"));


            order.AddTransaction(transaction3);
            order.AddTransaction(transaction4);

            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            CustomerOrder created = querier.MakeOrder(order, OrderStatus.ONGOING);
            orderId = created.GetId();

            CustomerOrder fetched = querier.GetOrder(created.GetId());

            // verify that the order exists and contains only one grouped transaction
            assertNotNull(fetched);
            assertEquals(1, fetched.GetTransactions().size());

            Transaction groupedTransaction = fetched.GetTransactions().get(0);

            // verify that the grouped transaction contains the expected values
            assertEquals(product.GetId(), groupedTransaction.GetIntId());
            assertEquals(5, groupedTransaction.GetCount());
            assertEquals(new BigDecimal("49.95"), groupedTransaction.GetPrice());
        
        } finally {
            CustomerOrderQuerier querier = new CustomerOrderQuerier();

            if (orderId != null) {querier.DeleteOrder(orderId);}
            if (product != null) {ProductQuerier.DeleteProduct(product.GetId());}
        }
    }
}
