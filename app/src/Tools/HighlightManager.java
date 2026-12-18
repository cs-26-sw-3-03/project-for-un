import java.util.*;

public class HighlightManager {
	
	/* productAmountMap
	productAmountMap	=	<intId, amount>
	*/
	private static HashMap<Integer, Integer> productAmountMap = new HashMap<Integer, Integer>();

	/* AddProduct
	Adds or overides a product in the hashmap, and gives it the chosen amount.
	*/
	public static void AddProduct(Integer id, Integer amount){
			productAmountMap.put(id, amount);
	}

	/* RemoveProduct
	Removes a product from hashMap with the given row
	*/
	public static void RemoveProduct(Integer id){
		productAmountMap.remove(id);
	}

	/* Exists
	Checks if the given intId is contained in the hashmap.
	Returns true, if true, false if false.
	*/
	public static boolean Exists(Integer id){
    return productAmountMap.containsKey(id);
	}
					
	/* GetAmount
	Returns the amount of a product associated with the given intId.
	*/
	public static Integer GetAmount(Integer id){
		return productAmountMap.get(id);
	}
										
	/* Size
	Returns the size of the hashmap.
	*/
	public static int Size(){
		return productAmountMap.size();
	}
												
	/* GetStringIds
	Takes the intIds contained in the hashMap and returns them as an array of stringIds.
	*/
	public static String[] GetStringIds(){
		String[] arr = new String[productAmountMap.size()];

		int i = 0;
		for (Integer product : productAmountMap.keySet()){
			arr[i] = ToStringId(product);
			i++;
		}
		return arr;
	}

	/* GetIntIds
	Returns the IntIds contained in the Hashmap as an array of IntIds.
	*/
	public static Integer[] GetIntIds(){
		Integer[] arr = new Integer[productAmountMap.size()];

		int i = 0;
		for (Integer product : productAmountMap.keySet()){
			arr[i] = product;
			i++;
		}
		return arr;
	}
	
	/* ToStringId
		Returns the intId associated with the given intId
	*/
	public static String ToStringId(Integer product){
		HashSet<Attribute> set = new HashSet<Attribute>();
		set.add(Attribute.ID);

		try {
				return ProductQuerier.GetProduct(product, set).GetString(Attribute.ID);
    } catch (java.sql.SQLException e) {
        System.out.println(e);
        ErrorManager.ShowError("Databasen fejlede med at give productets stringId.");

				return null;
    }
	}

	/* getAmounts
	Returns the IntIds contained in the Hashmap as an array of IntIds.
	*/
	public static Integer[] GetAmounts(){
		Integer[] arr = new Integer[productAmountMap.size()];

		int i = 0;
		for (Integer amount : productAmountMap.values()){
			arr[i] = amount;
			i++;
		}
		return arr;
	}

	/* ProductsDebug
	Debug function, prints out all the intIds contained in the hashMap
	*/
	public static void ProductsDebug(){
		System.out.println(" ");
		for (Integer i : productAmountMap.keySet()){
			System.out.println(i);
		}
		System.out.println("/");
	}
}
