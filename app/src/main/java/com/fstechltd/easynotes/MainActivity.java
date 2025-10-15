package com.fstechltd.easynotes;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    private EditText inputName;
    private Button btnGenerate;
    private CardView inputCard, resultCard;
    private AppCompatButton btnCopy, btnShare, btnReset;
    private TextView textResult, textResultLabel;
    private LinearLayout actionButtons;

    private final String[] coolWords = {
            "mail", "inbox", "cloud", "x", "pro", "zone", "dev", "hub", "team", "net", "star", "vip", "box", "hero", "plus"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputName       = findViewById(R.id.inputName);
        btnGenerate     = findViewById(R.id.btnGenerate);
        inputCard       = findViewById(R.id.inputCard);
        resultCard      = findViewById(R.id.resultCard);
        btnCopy         = findViewById(R.id.btnCopy);
        btnShare        = findViewById(R.id.btnShare);
        btnReset        = findViewById(R.id.btnReset);
        textResult      = findViewById(R.id.textResult);
        textResultLabel = findViewById(R.id.textResultLabel);
        actionButtons   = findViewById(R.id.actionButtons);

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnGenerate.setOnClickListener(v -> {
            String name = inputName.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Please enter your name.", Toast.LENGTH_SHORT).show();
                return;
            }
            List<String> usernames = generateEmailUsernames(name);
            StringBuilder sb = new StringBuilder();
            for (String username : usernames) {
                sb.append(username).append("\n");
            }
            textResult.setText(sb.toString().trim());
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        });

        btnCopy.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Email Username", result);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Email Username Suggestions:\n" + result);
                startActivity(Intent.createChooser(shareIntent, "Share username"));
            }
        });

        btnReset.setOnClickListener(v -> {
            inputName.setText("");
            textResult.setText("");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });
    }

    // Generates a list of cool email username suggestions
    private List<String> generateEmailUsernames(String name) {
        List<String> suggestions = new ArrayList<>();
        Random random = new Random();

        // Basic cleanup
        String base = name.replaceAll("[^a-zA-Z0-9 ]", "").trim();
        String[] parts = base.split("\\s+");
        String first = parts.length > 0 ? parts[0].toLowerCase() : "user";
        String last = parts.length > 1 ? parts[parts.length - 1].toLowerCase() : "";

        String initials = "";
        for (String part : parts) {
            if (!part.isEmpty()) initials += part.substring(0, 1).toLowerCase();
        }

        // Generate 5 suggestions
        for (int i = 0; i < 5; i++) {
            String cool = coolWords[random.nextInt(coolWords.length)];
            int num = random.nextInt(9999);
            switch (i) {
                case 0:
                    suggestions.add(first + "." + last + num);
                    break;
                case 1:
                    suggestions.add(first + "_" + initials + num);
                    break;
                case 2:
                    suggestions.add(first + cool + num);
                    break;
                case 3:
                    suggestions.add(initials + "." + last + num);
                    break;
                default:
                    suggestions.add(first + "_" + cool + "_" + initials + num);
            }
        }
        return suggestions;
    }
}