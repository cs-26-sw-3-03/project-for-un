import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;

class TestFilterSystems {
    @AfterAll
    static void testResult() {
        System.out.println("TestFilterSystems succeeded");
    }

    private AttributeValueMap testFilterProduct() {
        AttributeValueMap map = new AttributeValueMap();
        map.Put(Attribute.ID, "Product 1");
        map.Put(Attribute.NAME, "Product filter");
        map.Put(Attribute.FABRIC_ID, "Fabric 1");
        map.Put(Attribute.COUNT, 5);
        map.Put(Attribute.SIZE, "S");
        map.Put(Attribute.HIDDEN, false);
        map.Put(Attribute.SELL_PRICE, new BigDecimal ("149.95"));
        map.Put(Attribute.BUY_PRICE, new BigDecimal ("299.95"));
        return map;
    }

    @Test
    void testEqualsFilter() throws SQLException {
        Product created = ProductQuerier.MakeProduct(testFilterProduct());

        QueryConfig config = new QueryConfig(0, 10);
        config.Show(Attribute.NAME);
        config.Show(Attribute.SIZE);
        config.SetFilter(Attribute.ID, new EqualsFilter("Product 1"));

        Product[] result = ProductQuerier.GetProducts(config);

        assertNotNull(result[0]);
        assertEquals("Product filter", result[0].GetString(Attribute.NAME));
        assertEquals("S", result[0].GetString(Attribute.SIZE));

        ProductQuerier.DeleteProduct(created.GetId());
    }

    @Test
    void testExistFilter() throws SQLException {
        Product created = ProductQuerier.MakeProduct(testFilterProduct());

        //Product exist
        QueryConfig config = new QueryConfig(0, 10);
        config.Show(Attribute.NAME);
        config.SetFilter(Attribute.ID, new EqualsFilter("Product 1"));
        config.SetFilter(Attribute.NAME, new ExistsFilter(true));

        Product[] found = ProductQuerier.GetProducts(config);

        assertNotNull(found[0]);
        assertEquals("Product filter", found[0].GetString(Attribute.NAME));

        //Product does not exist
        config.SetFilter(Attribute.NAME, new ExistsFilter(false));

        found = ProductQuerier.GetProducts(config);

        assertNull(found[0]);

        ProductQuerier.DeleteProduct(created.GetId());
    }
}