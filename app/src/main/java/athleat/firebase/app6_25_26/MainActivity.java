package athleat.firebase.app6_25_26;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText firstNumberInput;
    private EditText secondNumberInput;
    private RadioGroup operationGroup;
    private TextView statusText;

    private static final int OPERATION_SUM = R.id.rbSum;
    private static final int OPERATION_SUBTRACT = R.id.rbSubtract;
    private static final int OPERATION_MULTIPLY = R.id.rbMultiply;
    private static final int OPERATION_DIVIDE = R.id.rbDivide;
    private static final int OPERATION_POWER = R.id.rbPower;
    private static final int OPERATION_MOD = R.id.rbMod;
    private static final int OPERATION_COMBINATION = R.id.rbCombination;
    private static final int OPERATION_ROOT = R.id.rbRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        firstNumberInput = findViewById(R.id.etFirstNumber);
        secondNumberInput = findViewById(R.id.etSecondNumber);
        operationGroup = findViewById(R.id.rgOperations);
        statusText = findViewById(R.id.tvStatus);

        Button calculateButton = findViewById(R.id.btnCalculate);
        Button clearButton = findViewById(R.id.btnClearAll);
        Button exitButton = findViewById(R.id.btnExitApp);

        statusText.setText(R.string.message_ready);

        calculateButton.setOnClickListener(v -> calculateOperation());
        clearButton.setOnClickListener(v -> clearAll());
        exitButton.setOnClickListener(v -> finishAffinity());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void calculateOperation() {
        firstNumberInput.setError(null);
        secondNumberInput.setError(null);

        Long firstValue = parseIntegerInput(firstNumberInput, getString(R.string.label_first_number));
        if (firstValue == null) {
            return;
        }

        Long secondValue = parseIntegerInput(secondNumberInput, getString(R.string.label_second_number));
        if (secondValue == null) {
            return;
        }

        int selectedOperation = operationGroup.getCheckedRadioButtonId();
        if (selectedOperation == -1) {
            showError(getString(R.string.error_choose_operation));
            return;
        }

        String displayResult;
        try {
            displayResult = computeResult(firstValue, secondValue, selectedOperation);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        statusText.setText(getString(R.string.message_calculated));

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_RESULT_TEXT, displayResult);
        startActivity(intent);
    }

    private Long parseIntegerInput(EditText input, String label) {
        String raw = input.getText().toString().trim();
        if (raw.isEmpty()) {
            showError(getString(R.string.error_empty_value, label));
            input.requestFocus();
            return null;
        }

        if (!raw.matches("-?\\d{1,5}")) {
            showError(getString(R.string.error_invalid_value, label));
            input.requestFocus();
            return null;
        }

        try {
            long value = Long.parseLong(raw);
            if (value < -99999L || value > 99999L) {
                showError(getString(R.string.error_out_of_range, label));
                input.requestFocus();
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            showError(getString(R.string.error_invalid_value, label));
            input.requestFocus();
            return null;
        }
    }

    private String computeResult(long firstValue, long secondValue, int selectedOperation) {
        BigInteger firstBig = BigInteger.valueOf(firstValue);
        BigInteger secondBig = BigInteger.valueOf(secondValue);

        if (selectedOperation == OPERATION_SUM) {
            return buildExpression(firstValue + " + " + secondValue, firstBig.add(secondBig).toString());
        }

        if (selectedOperation == OPERATION_SUBTRACT) {
            return buildExpression(firstValue + " - " + secondValue, firstBig.subtract(secondBig).toString());
        }

        if (selectedOperation == OPERATION_MULTIPLY) {
            return buildExpression(firstValue + " × " + secondValue, firstBig.multiply(secondBig).toString());
        }

        if (selectedOperation == OPERATION_DIVIDE) {
            if (secondValue == 0L) {
                throw new IllegalArgumentException(getString(R.string.error_division_by_zero));
            }
            BigDecimal division = BigDecimal.valueOf(firstValue)
                    .divide(BigDecimal.valueOf(secondValue), 10, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
            return buildExpression(firstValue + " / " + secondValue, division.toPlainString());
        }

        if (selectedOperation == OPERATION_POWER) {
            String value;
            if (secondValue >= 0L && secondValue <= 1000L) {
                BigInteger power = BigInteger.valueOf(firstValue).pow((int) secondValue);
                value = power.toString();
            } else {
                double pow = Math.pow(firstValue, secondValue);
                if (!Double.isFinite(pow)) {
                    throw new IllegalArgumentException(getString(R.string.error_result_too_large));
                }
                value = formatDouble(pow);
            }
            return buildExpression(firstValue + " ^ " + secondValue, value);
        }

        if (selectedOperation == OPERATION_MOD) {
            if (secondValue == 0L) {
                throw new IllegalArgumentException(getString(R.string.error_mod_by_zero));
            }
            return buildExpression(firstValue + " mod " + secondValue, firstBig.remainder(secondBig).toString());
        }

        if (selectedOperation == OPERATION_COMBINATION) {
            if (firstValue < 0L || secondValue < 0L) {
                throw new IllegalArgumentException(getString(R.string.error_combination_requires_non_negative));
            }
            if (secondValue > firstValue) {
                throw new IllegalArgumentException(getString(R.string.error_combination_order));
            }

            BigInteger combination = combination(BigInteger.valueOf(firstValue), BigInteger.valueOf(secondValue));
            return buildExpression(String.format(Locale.US, "C(%d, %d)", firstValue, secondValue), combination.toString());
        }

        if (selectedOperation == OPERATION_ROOT) {
            if (secondValue == 0L) {
                throw new IllegalArgumentException(getString(R.string.error_zero_root_index));
            }
            if (secondValue < 0L) {
                throw new IllegalArgumentException(getString(R.string.error_negative_root_index));
            }
            if (firstValue < 0L && secondValue % 2L == 0L) {
                throw new IllegalArgumentException(getString(R.string.error_even_root_negative));
            }

            double result = Math.pow(Math.abs((double) firstValue), 1.0d / secondValue);
            if (firstValue < 0L) {
                result = -result;
            }
            if (!Double.isFinite(result)) {
                throw new IllegalArgumentException(getString(R.string.error_result_too_large));
            }
            return buildExpression(String.format(Locale.US, "root(%d, %d)", firstValue, secondValue), formatDouble(result));
        }

        throw new IllegalArgumentException(getString(R.string.error_choose_operation));
    }

    private BigInteger combination(BigInteger n, BigInteger r) {
        BigInteger result = BigInteger.ONE;
        BigInteger effectiveR = r.min(n.subtract(r));

        for (BigInteger i = BigInteger.ONE; i.compareTo(effectiveR) <= 0; i = i.add(BigInteger.ONE)) {
            BigInteger numerator = n.subtract(effectiveR).add(i);
            result = result.multiply(numerator).divide(i);
        }

        return result;
    }

    private String buildExpression(String expression, String value) {
        return expression + " = " + value;
    }

    private String formatDouble(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private void clearAll() {
        firstNumberInput.setText("");
        secondNumberInput.setText("");
        firstNumberInput.setError(null);
        secondNumberInput.setError(null);
        operationGroup.clearCheck();
        statusText.setText(R.string.message_ready);
        firstNumberInput.requestFocus();
    }

    private void showError(String message) {
        statusText.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}