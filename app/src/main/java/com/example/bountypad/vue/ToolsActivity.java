package com.example.bountypad.vue;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bountypad.R;
import com.example.bountypad.model.Encoder;

/** Boite a outils : encodage URL / Base64 / hexadecimal et empreintes. */
public class ToolsActivity extends BaseActivity {

    private AutoCompleteTextView ddOp;
    private EditText etInput;
    private TextView tvOutput;
    private int op = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tools);
        setTitle("Boîte à outils");
        enableBack();

        ddOp = findViewById(R.id.ddOp);
        etInput = findViewById(R.id.etInput);
        tvOutput = findViewById(R.id.tvOutput);
        Ui.dropdown(this, ddOp, Encoder.OPERATIONS, 0);
        ddOp.setOnItemClickListener((parent, view, position, id) -> { op = position; compute(); });
        Ui.onChange(etInput, this::compute);

        findViewById(R.id.btnCopyOut).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("resultat", tvOutput.getText()));
            Toast.makeText(this, "Résultat copié", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnSwap).setOnClickListener(v -> {
            etInput.setText(tvOutput.getText());
            etInput.setSelection(etInput.getText().length());
        });
        compute();
    }

    private void compute() {
        String in = etInput.getText().toString();
        tvOutput.setText(in.isEmpty() ? "" : Encoder.run(op, in));
    }
}
