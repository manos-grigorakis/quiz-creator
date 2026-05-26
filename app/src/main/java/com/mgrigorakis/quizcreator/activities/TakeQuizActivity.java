package com.mgrigorakis.quizcreator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mgrigorakis.quizcreator.R;
import com.mgrigorakis.quizcreator.database.entity.QuestionEntity;
import com.mgrigorakis.quizcreator.database.repository.QuizRepository;
import com.mgrigorakis.quizcreator.models.Answer;

import org.w3c.dom.Text;

import java.util.List;

public class TakeQuizActivity extends AppCompatActivity {
    private List<QuestionEntity> questions;
    private int currentIndex = 0;
    private int[] userAnswers;

    private long startTimeMillis;

    private QuizRepository quizRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_take_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        long quizId = getIntent().getLongExtra("quiz_id", -1);
        if(quizId == -1) {
            finish();
            return;
        }

        quizRepository = new QuizRepository(this);
        quizRepository.getQuizWithQuestions(quizId, questionEntities -> {
            questions = questionEntities;
            userAnswers = new int[questions.size()];
            loadQuestion(0);

            startTimeMillis = System.currentTimeMillis();
        });

        // Buttons
        findViewById(R.id.btnQuit).setOnClickListener(v -> finish());
        findViewById(R.id.btnQuitText).setOnClickListener(v -> finish());
    }

    private RadioGroup getRadioGroup() {
        return findViewById(R.id.radioGroup);
    }

    private void loadQuestion(int index) {
        QuestionEntity question = questions.get(index);
        TextView txtViewQuizTitle = findViewById(R.id.txtQuizTitle);
        TextView txtViewProgress = findViewById(R.id.txtProgress);
        LinearProgressIndicator progressBar = findViewById(R.id.progressBar);
        TextView txtViewTitle = findViewById(R.id.txtViewTitle);
        RadioGroup radioGroup = getRadioGroup();
        RadioButton radioBtnOne = findViewById(R.id.radioBtnAnswerOne);
        RadioButton radioBtnTwo = findViewById(R.id.radioBtnAnswerTwo);
        RadioButton radioBtnThree = findViewById(R.id.radioBtnAnswerThree);
        RadioButton radioBtnFour = findViewById(R.id.radioBtnAnswerFour);

        // Update UI
        txtViewQuizTitle.setText(getIntent().getStringExtra("quiz_title"));
        txtViewProgress.setText("Question " + (index + 1) + " of " + questions.size());
        progressBar.setProgressCompat((index + 1) * 100 / questions.size(), true);
        txtViewTitle.setText(question.title);

        Gson gson = new Gson();
        List<Answer> answers = gson.fromJson(question.answersJson,
                new TypeToken<List<Answer>>(){}.getType());

        radioGroup.clearCheck();
        radioBtnOne.setText(answers.get(0).getText());
        radioBtnTwo.setText(answers.get(1).getText());
        radioBtnThree.setText(answers.get(2).getText());
        radioBtnFour.setText(answers.get(3).getText());

        // Next question btn
        findViewById(R.id.btnNextQuestion).setOnClickListener(v -> {
            int selected = getSelectedAnswer();
            if(selected == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }
            userAnswers[currentIndex] = getSelectedAnswer();

            if(currentIndex + 1 < questions.size()) {
                currentIndex++;
                loadQuestion(currentIndex);
            } else {
                showResults();
                finish();
            }
        });
    }

    private int getSelectedAnswer() {
        RadioGroup radioGroup = getRadioGroup();
        int checkedId = radioGroup.getCheckedRadioButtonId();

        if(checkedId == R.id.radioBtnAnswerOne) return 0;
        if(checkedId == R.id.radioBtnAnswerTwo) return 1;
        if(checkedId == R.id.radioBtnAnswerThree) return 2;
        if(checkedId == R.id.radioBtnAnswerFour) return 3;
        return -1;
    }

    private void showResults() {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if(userAnswers[i] == questions.get(i).correctAnswerIndex) {
                correct++;
            }
        }

        int wrong = questions.size() - correct;
        long elapsedSeconds = (System.currentTimeMillis() - startTimeMillis) / 1000;

        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra("quiz_id", getIntent().getLongExtra("quiz_id", -1));
        intent.putExtra("user_answers", userAnswers);
        intent.putExtra("quiz_title", getIntent().getStringExtra("quiz_title"));
        intent.putExtra("correct", correct);
        intent.putExtra("wrong", wrong);
        intent.putExtra("total", questions.size());
        intent.putExtra("elapsed_seconds", elapsedSeconds);
        startActivity(intent);
    }
}