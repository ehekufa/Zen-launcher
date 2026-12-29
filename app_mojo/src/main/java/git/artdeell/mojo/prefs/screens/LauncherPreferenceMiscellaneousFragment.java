package git.artdeell.mojo.prefs.screens;

import android.Manifest;
import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.R;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.authenticator.accounts.SkinManager;
import git.artdeell.mojo.authenticator.accounts.SkinUploader;

import git.artdeell.mojo.LauncherActivity;
import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.tasks.DataMigrator;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

public class LauncherPreferenceMiscellaneousFragment extends LauncherPreferenceFragment {

    private final ActivityResultLauncher<Uri> mMigrateLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocumentTree(), (uri) -> {
                if(uri != null) {
                    new AlertDialog.Builder(getLauncherActivity())
                            .setTitle(R.string.migration_progress_warning_title)
                            .setMessage(R.string.migration_progress_warning_summary)
                            .setPositiveButton(android.R.string.ok, (d, w) -> new DataMigrator(getLauncherActivity(), uri).migrateData())
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                }
            }
    );

    private final ActivityResultLauncher<String[]> mPickSkinLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), (uri) -> {
                if(uri != null) importSkin(uri);
            }
    );

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        mVisibilityUpdater = this::updateVisibility;
        addPreferencesFromResource(R.xml.pref_misc);
        Preference importPreference = findPreference("runDataMigration");
        if(importPreference != null) importPreference.setOnPreferenceClickListener(preference -> {
            if(!ProgressLayout.ensureNoOngoingTasks(getContext())) return true;
            mMigrateLauncher.launch(null);
            return true;
        });
        setupCacheClearPreference();
        setupMicrophoneRequestPreference();
        setupSkinPreferences();
        updateVisibility();
    }

    private void setupSkinPreferences() {
        Preference pick = findPreference("skinPickPreference");
        if(pick != null) pick.setOnPreferenceClickListener(preference -> {
            mPickSkinLauncher.launch(new String[]{"image/png"});
            return true;
        });
        Preference upload = findPreference("skinUploadPreference");
        if(upload != null) upload.setOnPreferenceClickListener(preference -> {
            uploadSkin();
            return true;
        });
    }

    private void importSkin(Uri uri) {
        Account account = Accounts.getCurrent();
        if(account == null) {
            Toast.makeText(getLauncherActivity(), R.string.skin_pick_first, Toast.LENGTH_LONG).show();
            return;
        }
        MojoApplication.sExecutorService.execute(() -> {
            try {
                SkinManager.importSkin(getLauncherActivity().getContentResolver(), uri, account);
                showToast(R.string.skin_saved);
            } catch (SkinManager.InvalidSkinException e) {
                showToast(R.string.skin_invalid);
            } catch (IOException e) {
                Tools.showErrorRemote(getLauncherActivity(), R.string.skin_import_failed, e);
            }
        });
    }

    private void uploadSkin() {
        Account account = Accounts.getCurrent();
        if(account == null || account.isLocal()) {
            Toast.makeText(getLauncherActivity(), R.string.skin_upload_local_only, Toast.LENGTH_LONG).show();
            return;
        }
        if(!account.hasCustomSkin()) {
            Toast.makeText(getLauncherActivity(), R.string.skin_pick_first, Toast.LENGTH_LONG).show();
            return;
        }
        MojoApplication.sExecutorService.execute(() -> {
            try {
                SkinUploader.upload(account, account.getSkinFile());
                showToast(R.string.skin_uploaded);
            } catch (IOException e) {
                Tools.showErrorRemote(getLauncherActivity(), R.string.skin_upload_failed, e);
            }
        });
    }

    private void showToast(int resId) {
        Tools.runOnUiThread(() -> Toast.makeText(getLauncherActivity(), resId, Toast.LENGTH_LONG).show());
    }

    private void updateVisibility(){
        requirePreference("microphoneAccessRequest").setVisible(!getLauncherActivity().checkForPermissionRationale(33, Manifest.permission.RECORD_AUDIO));
        Preference clearCache = findPreference("clearMetadataCache");
        if(clearCache != null) clearCache.setVisible(new File(Tools.DIR_CACHE, "string_cache").exists());
        Preference upload = findPreference("skinUploadPreference");
        if(upload != null) {
            Account account = Accounts.getCurrent();
            upload.setVisible(account != null && !account.isLocal());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void setupMicrophoneRequestPreference() {
        Preference mRequestMicrophonePermissionPreference = requirePreference("microphoneAccessRequest");
        Activity activity = getActivity();
        if(activity instanceof LauncherActivity) {
            mRequestMicrophonePermissionPreference.setOnPreferenceClickListener(preference -> {
                ((LauncherActivity) activity).askForPermission(23, Manifest.permission.RECORD_AUDIO);
                return true;
            });
        } else {
            mRequestMicrophonePermissionPreference.setVisible(false);
        }
    }
    private void setupCacheClearPreference() {
        Preference clearPreference = findPreference("clearMetadataCache");
        if(clearPreference == null) return;
        clearPreference.setOnPreferenceClickListener(preference -> {
            if(!ProgressLayout.ensureNoOngoingTasks(getContext())) return true;
            MojoApplication.sExecutorService.submit(() -> {
                try {
                    FileUtils.deleteDirectory(new File(Tools.DIR_CACHE, "string_cache"));
                } catch (IOException e) {
                    Tools.showErrorRemote(getLauncherActivity(), R.string.preference_metadata_clear_fail, e);
                    return;
                }
                Tools.runOnUiThread(() -> {
                    Toast.makeText(getLauncherActivity(), R.string.preference_metadata_clear_complete, Toast.LENGTH_LONG).show();
                    updateVisibility();
                });
            });
            return true;
        });
    }
}
