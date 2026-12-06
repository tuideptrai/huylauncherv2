package git.artdeell.mojo.fragments;

import static git.artdeell.mojo.Tools.openPath;
import static git.artdeell.mojo.Tools.shareLog;

import android.content.Context;
import android.net.Uri;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import android.content.ContentResolver;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;
import com.kdt.mcgui.mcVersionSpinner;

import git.artdeell.mojo.CustomControlsActivity;
import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.contracts.OpenDocumentWithExtension;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.FileUtils;

import java.io.File;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;

    private final ActivityResultLauncher<Object> mModInstallerLauncher =
            registerForActivityResult(new OpenDocumentWithExtension("jar"), (data)->{
                if(data != null) Tools.launchModInstaller(requireContext(), data);
            });

    private final ActivityResultLauncher<Object> mEzModLauncher =
            registerForActivityResult(new OpenDocumentWithExtension("jar"), this::installModIntoSelectedInstance);

    public MainMenuFragment(){
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mNewsButton = view.findViewById(R.id.news_button);
        Button mDiscordButton = view.findViewById(R.id.social_media_button);
        Button mCustomControlButton = view.findViewById(R.id.custom_control_button);
        Button mInstallJarButton = view.findViewById(R.id.install_jar_button);
        Button ezModButton = view.findViewById(R.id.ez_mod_button);
        Button mShareLogsButton = view.findViewById(R.id.share_logs_button);
        Button mOpenDirectoryButton = view.findViewById(R.id.open_files_button);

        ImageButton mEditProfileButton = view.findViewById(R.id.edit_profile_button);
        Button mPlayButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);

        mNewsButton.setOnClickListener(v -> Tools.openURL(requireActivity(), Tools.URL_HOME));
        mDiscordButton.setOnClickListener(v -> Tools.openURL(requireActivity(), getString(R.string.social_media_invite)));
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation());
        ezModButton.setOnClickListener(v -> mEzModLauncher.launch(null));
        mEditProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));

        mPlayButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));

        mShareLogsButton.setOnClickListener((v) -> shareLog(requireContext()));

        mOpenDirectoryButton.setOnClickListener((v)-> openGameDirectory(v.getContext()));


        mNewsButton.setOnLongClickListener((v)->{
            Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
            return true;
        });
    }


    private void installModIntoSelectedInstance(Uri uri) {
        if(uri == null) return;
        Context context = requireContext().getApplicationContext();
        Instance instance = Instances.loadSelectedInstance();
        if(instance == null) {
            Toast.makeText(context, R.string.huy_mod_no_instance, Toast.LENGTH_LONG).show();
            return;
        }
        String fileName = Tools.getFileName(context, uri);
        if(fileName == null || !fileName.toLowerCase(java.util.Locale.ROOT).endsWith(".jar")) {
            Toast.makeText(context, R.string.huy_mod_invalid_file, Toast.LENGTH_LONG).show();
            return;
        }
        ContentResolver resolver = context.getContentResolver();
        File modsDirectory = new File(instance.getGameDirectory(), "mods");
        MojoApplication.sExecutorService.execute(() -> {
            try {
                if(!modsDirectory.isDirectory() && !modsDirectory.mkdirs())
                    throw new IOException("Could not create mods directory: " + modsDirectory);
                String safeName = new File(fileName).getName();
                File destination = new File(modsDirectory, safeName);
                if(destination.exists()) {
                    String base = safeName.substring(0, safeName.length() - 4);
                    destination = new File(modsDirectory, base + "-" + System.currentTimeMillis() + ".jar");
                }
                try(InputStream input = resolver.openInputStream(uri);
                    OutputStream output = new FileOutputStream(destination)) {
                    if(input == null) throw new IOException("Unable to read selected file");
                    byte[] buffer = new byte[8192];
                    int count;
                    while((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                }
                Tools.runOnUiThread(() -> Toast.makeText(context, R.string.huy_mod_install_success, Toast.LENGTH_LONG).show());
            } catch(Exception e) {
                Tools.showErrorRemote(context.getString(R.string.huy_mod_copy_failed), e);
            }
        });
    }

    private void openGameDirectory(Context context) {
        Instance instance = Instances.loadSelectedInstance();
        if(instance == null) {
            Toast.makeText(context, R.string.no_instance, Toast.LENGTH_LONG).show();
            return;
        }
        File gameDirectory = instance.getGameDirectory();
        if(FileUtils.ensureDirectorySilently(gameDirectory)) {
            openPath(context, gameDirectory, false);
        }else {
            Toast.makeText(context, R.string.gamedir_open_failed, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        ExtraCore.setValue(ExtraConstants.REFRESH_ACCOUNT_SPINNER, true);
    }

    private void runInstallerWithConfirmation() {
        if(!ProgressLayout.ensureNoOngoingTasks(requireContext())) return;
        mModInstallerLauncher.launch(null);
    }
}
