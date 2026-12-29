package git.artdeell.mojo.authenticator.accounts;

import android.content.ContentResolver;
import android.graphics.BitmapFactory;
import android.net.Uri;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.utils.FileUtils;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Imports a PNG chosen by the user as the skin of an account. */
public final class SkinManager {
    private SkinManager() {}

    public static class InvalidSkinException extends IOException {
        public InvalidSkinException() {
            super("Skin must be a 64x64 or 64x32 PNG");
        }
    }

    /**
     * Copies the picked PNG into the launcher, checks its size and applies it to the account.
     * Works for every account type; Microsoft and Ely.by accounts can also upload it with {@link SkinUploader}.
     */
    public static void importSkin(ContentResolver resolver, Uri uri, Account account) throws IOException {
        File temp = new File(Tools.DIR_CACHE, "skin-import.png");
        FileUtils.ensureParentDirectory(temp);
        try (InputStream in = resolver.openInputStream(uri)) {
            if(in == null) throw new IOException("Cannot open the selected file");
            try (FileOutputStream out = new FileOutputStream(temp)) {
                IOUtils.copy(in, out);
            }
        }
        try {
            if(!isValidSkin(temp)) throw new InvalidSkinException();
            File target = account.getSkinFile();
            FileUtils.ensureParentDirectory(target);
            org.apache.commons.io.FileUtils.copyFile(temp, target);
            account.applySkinFile(target);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
        }
    }

    private static boolean isValidSkin(File png) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(png.getAbsolutePath(), options);
        return options.outWidth == 64 && (options.outHeight == 64 || options.outHeight == 32);
    }
}
