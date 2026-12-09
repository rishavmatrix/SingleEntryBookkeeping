package com.application.backup;

import java.security.GeneralSecurityException;
import java.util.List;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;
import com.application.backend.Transaction;
import com.application.db.SQLOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class BackupManager {

	public static final int PAYLOAD_VERSION = 1;

	public static final class RestoreResult {
		public final int partnerCount;
		public final int transactionCount;
		public final long restoredAtMillis;

		public RestoreResult(int partnerCount, int transactionCount, long restoredAtMillis) {
			this.partnerCount = partnerCount;
			this.transactionCount = transactionCount;
			this.restoredAtMillis = restoredAtMillis;
		}
	}

	private BackupManager() {
	}

	public static String exportDatabaseToJson(Context context) throws JSONException {
		if (context == null) {
			throw new IllegalArgumentException("Context cannot be null");
		}
		SEBPASSWORD sebPassword = new SEBPASSWORD(context);
		String storedPassword = sebPassword.getStoredPassword();
		List<BusinessPartner> partners = BusinessPartner.getAllBusinessPartners(context);

		JSONObject root = new JSONObject();
		root.put("version", PAYLOAD_VERSION);
		root.put("exportedAt", System.currentTimeMillis());
		if (storedPassword != null) {
			root.put("password", storedPassword);
		}

		JSONArray bpArray = new JSONArray();
		JSONArray txArray = new JSONArray();

		for (BusinessPartner bp : partners) {
			JSONObject bpObj = new JSONObject();
			bpObj.put(BusinessPartner.field_bpnumber, bp.getBpnumber());
			bpObj.put(BusinessPartner.field_name, bp.getName() != null ? bp.getName() : "");
			bpObj.put(BusinessPartner.field_city, bp.getCity() != null ? bp.getCity() : "");
			bpObj.put(BusinessPartner.field_comment, bp.getComment() != null ? bp.getComment() : "");
			bpArray.put(bpObj);

			List<Transaction> transactions = Transaction.returnBPTransaction(bp.getBpnumber(), context);
			for (Transaction tx : transactions) {
				JSONObject txObj = new JSONObject();
				txObj.put(Transaction.field_Transaction, tx.gettNumber());
				txObj.put(Transaction.field_BPNUMBER, tx.getBpNumber());
				txObj.put(Transaction.field_type, tx.getTtype() != null ? tx.getTtype().getValue() : 1);
				txObj.put(Transaction.field_amount, tx.getAmount() != null ? tx.getAmount().toPlainString() : "0");
				txObj.put(Transaction.field_timestamp, tx.getTimestampString() != null ? tx.getTimestampString() : "");
				txObj.put(Transaction.field_comment, tx.getComment() != null ? tx.getComment() : "");
				txArray.put(txObj);
			}
		}

		root.put("businessPartners", bpArray);
		root.put("transactions", txArray);
		return root.toString();
	}

	public static String createEncryptedBackupWithStoredPassword(Context context)
			throws GeneralSecurityException, JSONException {
		if (context == null) {
			throw new IllegalArgumentException("Context cannot be null");
		}
		String storedPassword = new SEBPASSWORD(context).getStoredPassword();
		if (storedPassword == null || storedPassword.isEmpty()) {
			throw new IllegalStateException("App password must be configured before creating a backup");
		}
		return createEncryptedBackup(context, storedPassword);
	}

	public static String createEncryptedBackup(Context context, String password)
			throws GeneralSecurityException, JSONException {
		if (context == null) {
			throw new IllegalArgumentException("Context cannot be null");
		}
		SEBPASSWORD sebPassword = new SEBPASSWORD(context);
		if (sebPassword.hasPassword() && sebPassword.validatePassword(password) != 0) {
			throw new SecurityException("Incorrect app password");
		}
		String payload = exportDatabaseToJson(context);
		return BackupCrypto.encrypt(payload, password);
	}

	public static RestoreResult restoreFromEncryptedBackup(Context context, String encryptedEnvelope, String password)
			throws GeneralSecurityException, JSONException {
		if (context == null) {
			throw new IllegalArgumentException("Context cannot be null");
		}
		if (password == null || password.isEmpty()) {
			throw new SecurityException("Password is required to restore backup");
		}
		SEBPASSWORD sebPassword = new SEBPASSWORD(context);
		if (sebPassword.hasPassword() && sebPassword.validatePassword(password) != 0) {
			throw new SecurityException("Incorrect password");
		}

		String decryptedJson = BackupCrypto.decrypt(encryptedEnvelope, password);
		return applyJsonRestore(context, decryptedJson, password);
	}

	static RestoreResult applyJsonRestore(Context context, String payloadJson, String verifiedPassword)
			throws JSONException {
		JSONObject root = new JSONObject(payloadJson);
		JSONArray bpArray = root.optJSONArray("businessPartners");
		JSONArray txArray = root.optJSONArray("transactions");
		if (bpArray == null) {
			bpArray = new JSONArray();
		}
		if (txArray == null) {
			txArray = new JSONArray();
		}

		SQLOpenHelper helper = new SQLOpenHelper(context);
		SQLiteDatabase db = helper.getWritableDatabase();
		db.beginTransaction();
		try {
			db.delete(SQLOpenHelper.TRANSACTION, null, null);
			db.delete(SQLOpenHelper.BUSINESSPARTNER, null, null);

			String backupPassword = root.optString("password", verifiedPassword);
			if (backupPassword != null && !backupPassword.isEmpty()) {
				db.delete(SQLOpenHelper.SEBPASS, null, null);
				ContentValues pwValues = new ContentValues();
				pwValues.put(SEBPASSWORD.field_password, backupPassword);
				db.insert(SQLOpenHelper.SEBPASS, null, pwValues);
			}

			for (int i = 0; i < bpArray.length(); i++) {
				JSONObject bp = bpArray.getJSONObject(i);
				ContentValues cv = new ContentValues();
				cv.put(BusinessPartner.field_bpnumber, bp.getInt(BusinessPartner.field_bpnumber));
				cv.put(BusinessPartner.field_name, bp.getString(BusinessPartner.field_name));
				cv.put(BusinessPartner.field_city, bp.optString(BusinessPartner.field_city, ""));
				cv.put(BusinessPartner.field_comment, bp.optString(BusinessPartner.field_comment, ""));
				db.insertOrThrow(SQLOpenHelper.BUSINESSPARTNER, null, cv);
			}

			for (int i = 0; i < txArray.length(); i++) {
				JSONObject tx = txArray.getJSONObject(i);
				ContentValues cv = new ContentValues();
				cv.put(Transaction.field_Transaction, tx.getInt(Transaction.field_Transaction));
				cv.put(Transaction.field_BPNUMBER, tx.getInt(Transaction.field_BPNUMBER));
				cv.put(Transaction.field_type, tx.getInt(Transaction.field_type));
				cv.put(Transaction.field_amount, tx.getString(Transaction.field_amount));
				cv.put(Transaction.field_timestamp, tx.getString(Transaction.field_timestamp));
				cv.put(Transaction.field_comment, tx.optString(Transaction.field_comment, ""));
				db.insertOrThrow(SQLOpenHelper.TRANSACTION, null, cv);
			}

			db.setTransactionSuccessful();
			return new RestoreResult(bpArray.length(), txArray.length(), System.currentTimeMillis());
		} finally {
			db.endTransaction();
			db.close();
			helper.close();
		}
	}
}
