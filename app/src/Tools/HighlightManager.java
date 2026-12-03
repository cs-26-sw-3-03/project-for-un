import java.util.*;

public class HighlightManager {
	
	/* productAmountMap
	productAmountMap	=	<stringId, amount>
	*/
	private static HashMap<String, Integer> productAmountMap = new HashMap<String, Integer>();

	/* AddProduct
	Adds or overides a product in the hashmap, and gives it the chosen amount.
	*/
	public static void AddProduct(String id, Integer amount){
			productAmountMap.put(id, amount);
	}

	/* RemoveProduct
	Removes a product from hashMap with the given row
	*/
	public static void RemoveProduct(String id){
		productAmountMap.remove(id);
	}

	/* Exists
	Checks if the given stringId is contained in the hashmap.
	Returns true, if true, false if false.
	*/
	public static boolean Exists(String id){
    return productAmountMap.containsKey(id);
	}
					
	/* GetAmount
	Returns the amount of a product associated with the given stringId.
	*/
	public static Integer GetAmount(String id){
		return productAmountMap.get(id);
	}
										
	/* Size
	Returns the size of the hashmap.
	*/
	public static int Size(){
		return productAmountMap.size();
	}
												
	/* GetProducts
	Returns the stringIds contained in the hashMap as an array of strings.
	*/
	public static String[] GetProducts(){
		String[] arr = new String[productAmountMap.size()];

		int i = 0;
		for (String product : productAmountMap.keySet()){
			arr[i] = product;
			i++;
		}
		return arr;
	}
	
	/* ToIntId
		Returns the intId associated with the given stringId
	*/
	public static int ToIntId(String id){
		return IdLinker.idMap.get(id);
	}

	/* ProductsDebug
	Debug function, prints out all the stringIds contained in the hashMap
	*/
	public static void ProductsDebug(){
		System.out.println(" ");
		for (String i : productAmountMap.keySet()){
			System.out.println(i);
		}
		System.out.println("/");
	}
}
