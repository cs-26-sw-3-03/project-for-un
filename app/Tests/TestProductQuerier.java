import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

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
        map.Put(Attribute.MATERIAL_ID, "Fabric 1");
        map.Put(Attribute.SIZE, "M");
        map.Put(Attribute.COUNT, 3);
        map.Put(Attribute.HIDDEN, false);
        map.Put(Attribute.CATEGORY, "Tests");
        map.Put(Attribute.LABEL_COST, 0);
        map.Put(Attribute.BUTTON_COST, 0);

        Product created = ProductQuerier.MakeProduct(map);
        try {
            Product fetched = ProductQuerier.GetProduct(created.GetId());
    
            assertNotNull(fetched);
            assertEquals("test product", fetched.GetString(Attribute.NAME));
            assertEquals("M", fetched.GetString(Attribute.SIZE));
            assertEquals(3, fetched.GetInt(Attribute.COUNT));
            for(Attribute a : Attribute.values()) {
                assertEquals(fetched.GetObject(a), created.GetObject(a));
            }
        } 
        finally {
            ProductQuerier.DeleteProduct(created.GetId());
        }
    }

    @Test 
    void testDeleteProduct() throws SQLException {
        AttributeValueMap map = new AttributeValueMap();
        map.Put(Attribute.ID, "Delete-1");
        map.Put(Attribute.NAME, "Delete product");
        map.Put(Attribute.MATERIAL_ID, "Fabric 1");
        map.Put(Attribute.SIZE, "M");
        map.Put(Attribute.COUNT, 5);
        map.Put(Attribute.HIDDEN, false);
        map.Put(Attribute.CATEGORY, "Tests");

        Product product = ProductQuerier.MakeProduct(map);
        int id = product.GetId();

        assertNotNull(ProductQuerier.GetProduct(id));

        ProductQuerier.DeleteProduct(id);

        assertNull(ProductQuerier.GetProduct(id));
        
    }
}