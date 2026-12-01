import java.util.*;

public class HighlightManager {

	static final Integer STARTING_AMOUNT = 0;

	private static HashMap<Integer, Object> hash = new HashMap<Integer, Object>();
	private static HashMap<Object, Integer> hashReverse = new HashMap<Object, Integer>();
	private static HashMap<Object, Integer> hashAmount = new HashMap<Object, Integer>();

	public static void AddProduct(Integer row, Object id){
			if(ProductBool(id)){
				hash.remove(hashReverse.get(id));
			}
			if(RowBool(row)){
				hashReverse.remove(hash.get(row));
			}
			
			hashAmount.remove(id);
			hashReverse.remove(hash.get(id));
			hash.remove(row); //failsafe

			hash.put(row, id);
			hashReverse.put(id, row);
			hashAmount.put(id, STARTING_AMOUNT);
	}

	public static void AddProduct(Integer row, Object id, Integer amount){
			if(ProductBool(id)){
				hash.remove(hashReverse.get(id));
			}
			if(RowBool(row)){
				hashReverse.remove(hash.get(row));
			}

			hashAmount.remove(id);
			hashReverse.remove(hash.get(id));
			hash.remove(row); //failsafe

			hash.put(row, id);
			hashReverse.put(id, row);
			hashAmount.put(id, amount);
	}

	public static void RemoveProduct(Integer row){
		hashReverse.remove(GetProduct(row));
		hashAmount.remove(GetProduct(row));				//since hashmap does nothing if no key with this value is found
		hash.remove(row);													//there is no reason to care for failsafes in this case.
	}

	public static Boolean ProductBool(Object id){
    return hash.containsValue(id);
	}

	public static Boolean RowBool(Integer row){
    return hashReverse.containsValue(row);
	}

	public static Boolean Exists(Integer row, Object id){
		if(hash.get(row) == id && hashReverse.get(id) == row) return true;
		return false;
	}

	public static Object GetProduct(Integer row){
		return hash.get(row);
	}

	public static Integer GetRow(Object id){
		return hashReverse.get(id);
	}

	public static Integer GetAmountRow(Integer row){
		return hashAmount.get(hash.get(row));
	}

	public static Integer GetAmountProduct(Object id){
		return hashAmount.get(id);
	}
	
	public static void SetAmount(Object id, Integer amount){
		hashAmount.put(id, amount);
	}

	public static Integer HashSize(){
		return hash.size();
	}

	public static Object[] GetProductsObject(){
		Object[] arr = new Object[hash.size()];

		int num = 0;

		for (Object i : hash.values()){
			arr[num] = i;
			num++;
		}

		return arr;
	}

	public static String[] GetProductsString(){
		String[] arr = new String[hash.size()];

		int num = 0;

		for (Object i : hash.values()){
			arr[num] = i.toString();
			num++;
		}

		for (int j = 0; j < arr.length; j++){
			System.out.println(arr[j]);
		}
		System.out.println("/");

		return arr;
	}

	public static void ProductsDebug(){
		System.out.println(" ");
		for (Object i : hash.values()){
			System.out.println(i);
		}
		System.out.println("/");
	}
}
