package com.application.backup;

import java.io.IOException;

public interface DriveBackupClient {

	final class RemoteBackupInfo {
		public final String fileId;
		public final String modifiedTime;
		public final long sizeBytes;

		public RemoteBackupInfo(String fileId, String modifiedTime, long sizeBytes) {
			this.fileId = fileId;
			this.modifiedTime = modifiedTime;
			this.sizeBytes = sizeBytes;
		}
	}

	RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) throws IOException;

	String downloadBackup(String accessToken) throws IOException;

	RemoteBackupInfo getBackupInfo(String accessToken) throws IOException;
}
