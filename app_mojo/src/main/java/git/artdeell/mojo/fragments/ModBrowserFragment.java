package git.artdeell.mojo.fragments;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.modding.mods.ModBrowserApi;
import git.artdeell.mojo.utils.DownloadUtils;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Browses Modrinth mods and installs one into the mods folder of the selected profile. */
public class ModBrowserFragment extends Fragment {
    public static final String TAG = "ModBrowserFragment";

    // Matches a Minecraft release such as 1.20.1, but not loader versions like 0.15.7
    private static final Pattern MC_VERSION = Pattern.compile("(?<![\\d.])1\\.\\d+(?:\\.\\d+)?(?![\\d.])");

    private EditText mSearchEdit;
    private TextView mStatus;
    private ProgressBar mProgress;
    private final ModAdapter mAdapter = new ModAdapter();

    private volatile Instance mInstance;
    private volatile String mMcVersion;
    private volatile String mLoader;

    public ModBrowserFragment() {
        super(R.layout.fragment_mod_browser);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable android.os.Bundle savedInstanceState) {
        mSearchEdit = view.findViewById(R.id.mod_browser_search);
        mStatus = view.findViewById(R.id.mod_browser_status);
        mProgress = view.findViewById(R.id.mod_browser_progress);
        RecyclerView list = view.findViewById(R.id.mod_browser_list);

        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(mAdapter);

        mSearchEdit.setOnEditorActionListener((v, actionId, event) -> {
            search();
            return false;
        });
        search();
    }

    private void search() {
        String query = mSearchEdit.getText().toString().trim();
        setBusy(true);
        MojoApplication.sExecutorService.execute(() -> {
            Instance instance = Instances.loadSelectedInstance();
            mInstance = instance;
            String versionId = instance != null && instance.versionId != null ? instance.versionId : "";
            mMcVersion = parseMcVersion(versionId);
            mLoader = parseLoader(versionId);

            JsonArray hits = ModBrowserApi.search(query, mMcVersion, mLoader);
            Tools.runOnUiThread(() -> {
                if (!isAdded()) return;
                setBusy(false);
                mAdapter.setItems(hits);
                if (hits == null) {
                    showStatus(R.string.mod_browser_error);
                } else if (hits.size() == 0) {
                    showStatus(R.string.mod_browser_no_results);
                } else {
                    mStatus.setVisibility(View.GONE);
                }
            });
        });
    }

    private void install(String projectId, String title) {
        Context context = requireContext();
        Instance instance = mInstance;
        if (instance == null) {
            toast(context, R.string.mod_browser_no_profile);
            return;
        }
        String mcVersion = mMcVersion;
        String loader = mLoader;
        MojoApplication.sExecutorService.execute(() -> {
            try {
                JsonObject version = ModBrowserApi.findVersion(projectId, mcVersion, loader);
                ModBrowserApi.ModFile file = version == null ? null : ModBrowserApi.primaryFile(version);
                if (file == null) {
                    toast(context, R.string.mod_browser_no_version);
                    return;
                }
                File modsDir = new File(instance.getGameDirectory(), "mods");
                File target = new File(modsDir, new File(file.filename).getName());
                DownloadUtils.ensureSha1(target, file.sha1, () ->
                        DownloadUtils.downloadFileMonitored(file.url, target, null, (current, max) -> { }));
                Tools.runOnUiThread(() ->
                        Toast.makeText(context, context.getString(R.string.mod_browser_installed, title), Toast.LENGTH_LONG).show());
            } catch (IOException e) {
                Tools.showErrorRemote(context, R.string.mod_browser_failed, e);
            }
        });
    }

    private void setBusy(boolean busy) {
        mProgress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void showStatus(int resId) {
        mStatus.setText(resId);
        mStatus.setVisibility(View.VISIBLE);
    }

    private static void toast(Context context, int resId) {
        Tools.runOnUiThread(() -> Toast.makeText(context, resId, Toast.LENGTH_LONG).show());
    }

    static String parseMcVersion(String versionId) {
        Matcher matcher = MC_VERSION.matcher(versionId);
        return matcher.find() ? matcher.group() : null;
    }

    static String parseLoader(String versionId) {
        String lower = versionId.toLowerCase(Locale.ROOT);
        if (lower.contains("neoforge")) return "neoforge";
        if (lower.contains("fabric")) return "fabric";
        if (lower.contains("quilt")) return "quilt";
        if (lower.contains("forge")) return "forge";
        return null;
    }

    private final class ModAdapter extends RecyclerView.Adapter<ModHolder> {
        private JsonArray mItems = new JsonArray();

        void setItems(JsonArray items) {
            mItems = items == null ? new JsonArray() : items;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ModHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mod_browser, parent, false);
            return new ModHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ModHolder holder, int position) {
            JsonObject hit = mItems.get(position).getAsJsonObject();
            String projectId = hit.get("project_id").getAsString();
            String title = hit.get("title").getAsString();
            holder.title.setText(title);
            holder.description.setText(hit.get("description").getAsString());
            holder.install.setOnClickListener(v -> install(projectId, title));
        }

        @Override
        public int getItemCount() {
            return mItems.size();
        }
    }

    private static final class ModHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView description;
        final Button install;

        ModHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.mod_item_title);
            description = itemView.findViewById(R.id.mod_item_description);
            install = itemView.findViewById(R.id.mod_item_install);
        }
    }
}
