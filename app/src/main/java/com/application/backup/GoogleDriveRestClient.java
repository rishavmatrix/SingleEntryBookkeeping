package com.application.backup;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class GoogleDriveRestClient implements DriveBackupClient {

	public static final String BACKUP_FILE_NAME = "seb_backup.enc";
	private static final String DEFAULT_API_BASE = "https://www.googleapis.com/drive/v3/files";
	private static final String DEFAULT_UPLOAD_BASE = "https://www.googleapis.com/upload/drive/v3/files";

	private final String apiBaseUrl;
	private final String uploadBaseUrl;

	public GoogleDriveRestClient() {
		this(DEFAULT_API_BASE, DEFAULT_UPLOAD_BASE);
	}

	public GoogleDriveRestClient(String apiBaseUrl, String uploadBaseUrl) {
		this.apiBaseUrl = apiBaseUrl;
		this.uploadBaseUrl = uploadBaseUrl;
	}

	@Override
	public RemoteBackupInfo getBackupInfo(String accessToken) throws IOException {
		if (accessToken == null || accessToken.trim().isEmpty()) {
			throw new IllegalArgumentException("Google Drive access token is missing");
		}
		String query = URLEncoder.encode(
				"name='" + BACKUP_FILE_NAME + "' and trashed=false",
				"UTF-8"
		);
		String urlStr = apiBaseUrl
				+ "?spaces=appDataFolder&q=" + query
				+ "&fields=" + URLEncoder.encode("files(id,name,modifiedTime,size)", "UTF-8")
				+ "&orderBy=modifiedTime%20desc&pageSize=1";

		HttpURLConnection conn = openConnection(urlStr, "GET", accessToken);
		try {
			int code = conn.getResponseCode();
			String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (code < 200 || code >= 300) {
				throw new IOException("Drive metadata query failed (" + code + "): " + body);
			}
			JSONObject json = new JSONObject(body);
			JSONArray files = json.optJSONArray("files");
			if (files == null || files.length() == 0) {
				return null;
			}
			JSONObject file = files.getJSONObject(0);
			return new RemoteBackupInfo(
					file.getString("id"),
					file.optString("modifiedTime", ""),
					file.optLong("size", 0L)
			);
		} catch (JSONException e) {
			throw new IOException("Invalid Drive metadata response", e);
		} finally {
			conn.disconnect();
		}
	}

	@Override
	public RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) throws IOException {
		if (encryptedPayload == null || encryptedPayload.isEmpty()) {
			throw new IllegalArgumentException("Encrypted backup payload is empty");
		}
		RemoteBackupInfo existing = getBackupInfo(accessToken);
		if (existing != null) {
			return updateExistingFile(accessToken, existing.fileId, encryptedPayload);
		}
		return createNewFile(accessToken, encryptedPayload);
	}

	@Override
	public String downloadBackup(String accessToken) throws IOException {
		RemoteBackupInfo existing = getBackupInfo(accessToken);
		if (existing == null) {
			throw new IOException("No backup found in Google Drive");
		}
		String urlStr = apiBaseUrl + "/" + existing.fileId + "?alt=media";
		HttpURLConnection conn = openConnection(urlStr, "GET", accessToken);
		try {
			int code = conn.getResponseCode();
			String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (code < 200 || code >= 300) {
				throw new IOException("Drive download failed (" + code + "): " + body);
			}
			return body;
		} finally {
			conn.disconnect();
		}
	}

	private RemoteBackupInfo createNewFile(String accessToken, String encryptedPayload) throws IOException {
		String boundary = "seb_boundary_" + System.currentTimeMillis();
		String urlStr = uploadBaseUrl + "?uploadType=multipart&fields=id,modifiedTime,size";
		HttpURLConnection conn = openConnection(urlStr, "POST", accessToken);
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", "multipart/related; boundary=" + boundary);

		try {
			JSONObject metadata = new JSONObject();
			metadata.put("name", BACKUP_FILE_NAME);
			JSONArray parents = new JSONArray();
			parents.put("appDataFolder");
			metadata.put("parents", parents);

			String multipartBody = "--" + boundary + "\r\n"
					+ "Content-Type: application/json; charset=UTF-8\r\n\r\n"
					+ metadata.toString() + "\r\n"
					+ "--" + boundary + "\r\n"
					+ "Content-Type: application/json; charset=UTF-8\r\n\r\n"
					+ encryptedPayload + "\r\n"
					+ "--" + boundary + "--";

			byte[] bytes = multipartBody.getBytes(StandardCharsets.UTF_8);
			conn.setFixedLengthStreamingMode(bytes.length);
			try (OutputStream os = conn.getOutputStream()) {
				os.write(bytes);
			}
			int code = conn.getResponseCode();
			String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (code < 200 || code >= 300) {
				throw new IOException("Drive create failed (" + code + "): " + body);
			}
			JSONObject created = new JSONObject(body);
			return new RemoteBackupInfo(
					created.getString("id"),
					created.optString("modifiedTime", ""),
					created.optLong("size", encryptedPayload.length())
			);
		} catch (JSONException e) {
			throw new IOException("Invalid Drive create response", e);
		} finally {
			conn.disconnect();
		}
	}

	private RemoteBackupInfo updateExistingFile(String accessToken, String fileId, String encryptedPayload)
			throws IOException {
		String urlStr = uploadBaseUrl + "/" + fileId + "?uploadType=media&fields=id,modifiedTime,size";
		HttpURLConnection conn = openConnection(urlStr, "PATCH", accessToken);
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
		try {
			byte[] bytes = encryptedPayload.getBytes(StandardCharsets.UTF_8);
			conn.setFixedLengthStreamingMode(bytes.length);
			try (OutputStream os = conn.getOutputStream()) {
				os.write(bytes);
			}
			int code = conn.getResponseCode();
			String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (code < 200 || code >= 300) {
				throw new IOException("Drive update failed (" + code + "): " + body);
			}
			JSONObject updated = new JSONObject(body);
			return new RemoteBackupInfo(
					updated.getString("id"),
					updated.optString("modifiedTime", ""),
					updated.optLong("size", encryptedPayload.length())
			);
		} catch (JSONException e) {
			throw new IOException("Invalid Drive update response", e);
		} finally {
			conn.disconnect();
		}
	}

	protected HttpURLConnection openConnection(String urlStr, String method, String accessToken) throws IOException {
		HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
		conn.setRequestMethod(method);
		conn.setConnectTimeout(15000);
		conn.setReadTimeout(20000);
		conn.setRequestProperty("Authorization", "Bearer " + accessToken);
		return conn;
	}

	private static String readStream(InputStream is) throws IOException {
		if (is == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				sb.append(line);
			}
		}
		return sb.toString();
	}
}
