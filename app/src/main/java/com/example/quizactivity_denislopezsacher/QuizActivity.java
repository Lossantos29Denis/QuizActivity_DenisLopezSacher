package com.example.quizactivity_denislopezsacher;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class QuizActivity extends AppCompatActivity {

    private static final String KEY_INDEX = "index";
    private static final String KEY_USER_ANSWERS = "user_answers";

    private TextView mQuestionTextView;
    private ImageView mQuestionImageView; // nueva referencia
    private Button mTrueButton;
    private Button mFalseButton;

    private final ArrayList<Question> mQuestionBank = new ArrayList<>(Arrays.asList(
            new Question(R.string.question_australia, true, R.drawable.australia),
            new Question(R.string.question_oceans, true, R.drawable.oceans),
            new Question(R.string.question_mideast, false, R.drawable.suez),
            new Question(R.string.question_africa, false, R.drawable.nile_source),
            new Question(R.string.question_americas, true, R.drawable.amazon),
            new Question(R.string.question_asia, true, R.drawable.baikal)
    ));

    private int mCurrentIndex = 0;
    private ArrayList<Boolean> mUserAnswers; // almacena las respuestas del usuario (true/false) o null si no ha respondido

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        mQuestionTextView = findViewById(R.id.question_text_view);
        mQuestionImageView = findViewById(R.id.question_image_view);

        // Inicializar mUserAnswers (si venimos de una restauración, restauramos)
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            Object saved = savedInstanceState.getSerializable(KEY_USER_ANSWERS);
            if (saved instanceof ArrayList) {
                //noinspection unchecked
                mUserAnswers = (ArrayList<Boolean>) saved;
            }
        }

        if (mUserAnswers == null) {
            // inicializar con nulls para indicar "sin responder" en cada posición
            mUserAnswers = new ArrayList<>(Collections.nCopies(mQuestionBank.size(), null));
        }

        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        Button prevButton = findViewById(R.id.prev_button);
        Button nextButton = findViewById(R.id.next_button);

        mTrueButton.setOnClickListener(v -> {
            mUserAnswers.set(mCurrentIndex, Boolean.TRUE);
            checkAnswer(true);
            disableAnswerButtons();
        });

        mFalseButton.setOnClickListener(v -> {
            mUserAnswers.set(mCurrentIndex, Boolean.FALSE);
            checkAnswer(false);
            disableAnswerButtons();
        });

        prevButton.setOnClickListener(v -> {
            if (mCurrentIndex > 0) {
                mCurrentIndex--;
                updateQuestion();
            }
        });

        nextButton.setOnClickListener(v -> {
            if (mCurrentIndex < mQuestionBank.size() - 1) {
                mCurrentIndex++;
                updateQuestion();
            } else {
                // Última pregunta -> mostrar pantalla de resultados
                int correct = calculateCorrectCount();
                int total = mQuestionBank.size();
                Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
                intent.putExtra("correct", correct);
                intent.putExtra("total", total);
                startActivity(intent);
            }
        });

        updateQuestion();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_INDEX, mCurrentIndex);
        outState.putSerializable(KEY_USER_ANSWERS, mUserAnswers);
    }

    private void updateQuestion() {
        int question = mQuestionBank.get(mCurrentIndex).getTextResId();
        mQuestionTextView.setText(question);
        int imageRes = mQuestionBank.get(mCurrentIndex).getImageResId();
        if (imageRes != 0 && mQuestionImageView != null) {
            mQuestionImageView.setImageResource(imageRes);
            mQuestionImageView.setVisibility(android.view.View.VISIBLE);
        } else if (mQuestionImageView != null) {
            mQuestionImageView.setVisibility(android.view.View.GONE);
        }

        // Habilitar o deshabilitar botones según si ya se respondió
        updateAnswerButtonsState();
    }

    private void updateAnswerButtonsState() {
        Boolean currentAnswer = mUserAnswers.get(mCurrentIndex);
        if (currentAnswer != null) {
            // Ya se respondió esta pregunta, deshabilitar botones
            disableAnswerButtons();
        } else {
            // No se ha respondido, habilitar botones
            enableAnswerButtons();
        }
    }

    private void disableAnswerButtons() {
        mTrueButton.setEnabled(false);
        mFalseButton.setEnabled(false);
    }

    private void enableAnswerButtons() {
        mTrueButton.setEnabled(true);
        mFalseButton.setEnabled(true);
    }

    private void checkAnswer(boolean userPressedTrue) {
        boolean answerIsTrue = mQuestionBank.get(mCurrentIndex).isAnswerTrue();
        int messageResId;
        if (userPressedTrue == answerIsTrue) {
            messageResId = R.string.correct_toast;
        } else {
            messageResId = R.string.incorrect_toast;
        }
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }

    private int calculateCorrectCount() {
        int correct = 0;
        for (int i = 0; i < mQuestionBank.size(); i++) {
            Boolean userAns = mUserAnswers.get(i);
            if (userAns != null && userAns == mQuestionBank.get(i).isAnswerTrue()) {
                correct++;
            }
        }
        return correct;
    }
}
