package git.artdeell.mojo;

import git.artdeell.mojo.utils.ThemeManager;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

public class MissingStorageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.apply(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.storage_test_no_sdcard);
    }
}