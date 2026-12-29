package git.artdeell.mojo.authenticator.accounts;

import git.artdeell.mojo.authenticator.AuthType;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Uploads the saved skin PNG of a Microsoft or Ely.by account to the account's profile. */
public final class SkinUploader {
    private static final String MICROSOFT_SKIN_URL = "https://api.minecraftservices.com/minecraft/profile/skins";
    private static final String ELY_BY_SKIN_URL = "https://authserver.ely.by/api/user/profile/%s/skin";

    private SkinUploader() {}

    public static void upload(Account account, File skinPng) throws IOException {
        String url;
        String fileField;
        String[][] textFields;
        if(account.authType == AuthType.MICROSOFT) {
            url = MICROSOFT_SKIN_URL;
            fileField = "file";
            textFields = new String[][]{{"variant", "classic"}};
        } else if(account.authType == AuthType.ELY_BY) {
            url = String.format(ELY_BY_SKIN_URL, account.profileId);
            fileField = "skin";
            textFields = new String[][]{{"model", "default"}};
        } else {
            throw new IOException("This account type cannot upload skins");
        }

        String boundary = "----ZenSkin" + System.currentTimeMillis();
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setUseCaches(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Authorization", "Bearer " + account.accessToken);
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            try (OutputStream out = conn.getOutputStream()) {
                for(String[] field : textFields) {
                    writeText(out, boundary, field[0], field[1]);
                }
                writeFile(out, boundary, fileField, skinPng);
                out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            if(code < 200 || code >= 300) {
                throw new IOException("Skin upload failed, HTTP " + code);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static void writeText(OutputStream out, String boundary, String name, String value) throws IOException {
        String part = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n";
        out.write(part.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeFile(OutputStream out, String boundary, String name, File file) throws IOException {
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"; filename=\"skin.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }
}
