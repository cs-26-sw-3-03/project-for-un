import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;

class TestProductQuerier {

    @AfterAll
    static void testResult() {
        System.out.println("TestProductQuerier succeeded");
    }

    @Test
    void testProduct() throws SQLException {
        
        AttributeValueMap map = new AttributeValueMap();
        map.Put(Attribute.ID, "test-1");
        map.Put(Attribute.NAME, "test product");
        map.Put(Attribute.FABRIC_ID, "Fabric 1");
        map.Put(Attribute.SIZE, "M");
        map.Put(Attribute.COUNT, 3);
        map.Put(Attribute.HIDDEN, false);

        Product created = ProductQuerier.MakeProduct(map);
        Product fetched = ProductQuerier.GetProduct(created.GetId());

        assertNotNull(fetched);
        assertEquals("test product", fetched.GetString(Attribute.NAME));
        assertEquals("M", fetched.GetString(Attribute.SIZE));
        assertEquals(3, fetched.GetInt(Attribute.COUNT));
        for(Attribute a : Attribute.values()) {
            assertEquals(fetched.GetObject(a), created.GetObject(a));
        }
    }

    @Test 
    void testDeleteProduct() throws SQLException {
        AttributeValueMap map = new AttributeValueMap();
        map.Put(Attribute.ID, "Delete-1");
        map.Put(Attribute.NAME, "Delete product");
        map.Put(Attribute.FABRIC_ID, "Fabric 1");
        map.Put(Attribute.SIZE, "M");
        map.Put(Attribute.COUNT, 5);
        map.Put(Attribute.HIDDEN, false);

        Product product = ProductQuerier.MakeProduct(map);
        int id = product.GetId();

        assertNotNull(ProductQuerier.GetProduct(id));

        ProductQuerier.DeleteProduct(id);

        assertNull(ProductQuerier.GetProduct(id));
        
    }
}