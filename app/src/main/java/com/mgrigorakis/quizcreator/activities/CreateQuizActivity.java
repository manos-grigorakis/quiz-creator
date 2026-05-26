package com.mgrigorakis.quizcreator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.mgrigorakis.quizcreator.R;
import com.mgrigorakis.quizcreator.adapters.QuestionAdapter;
import com.mgrigorakis.quizcreator.database.entity.QuestionEntity;
import com.mgrigorakis.quizcreator.database.entity.QuizEntity;
import com.mgrigorakis.quizcreator.database.repository.QuizRepository;
import com.mgrigorakis.quizcreator.models.Answer;
import com.mgrigorakis.quizcreator.models.Question;

import java.util.ArrayList;
import java.util.List;

public class CreateQuizActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private QuestionAdapter questionAdapter;
    private final List<Question> questions = new ArrayList<>();
    private QuizRepository quizRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerViewQuestions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        quizRepository = new QuizRepository(this);
        questionAdapter = new QuestionAdapter(questions);
        recyclerView.setAdapter(questionAdapter);

        findViewById(R.id.btnAddQuestion).setOnClickListener(v -> {
            BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
            View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_add_question, null);
            bottomSheet.setContentView(sheetView);

            TextInputEditText etQuestion = sheetView.findViewById(R.id.etQuestion);
            TextInputEditText etAnswer1 = sheetView.findViewById(R.id.etAnswer1);
            TextInputEditText etAnswer2 = sheetView.findViewById(R.id.etAnswer2);
            TextInputEditText etAnswer3 = sheetView.findViewById(R.id.etAnswer3);
            TextInputEditText etAnswer4 = sheetView.findViewById(R.id.etAnswer4);

            bottomSheet.show();

            sheetView.findViewById(R.id.btnSaveQuestion).setOnClickListener(save -> {
                String question = etQuestion.getText().toString().trim();
                String answer1 = etAnswer1.getText().toString().trim();
                String answer2 = etAnswer2.getText().toString().trim();
                String answer3 = etAnswer3.getText().toString().trim();
                String answer4 = etAnswer4.getText().toString().trim();

                // Validation
                if(!isTextEditValid(question, etQuestion, "Question is required")) return;
                if(!isTextEditValid(answer1, etAnswer1, "Answer 1 is required")) return;
                if(!isTextEditValid(answer2, etAnswer2, "Answer 2 is required")) return;
                if(!isTextEditValid(answer3, etAnswer3, "Answer 3 is required")) return;
                if(!isTextEditValid(answer4, etAnswer4, "Answer 4 is required")) return;

                Question q = new Question(
                        etQuestion.getText().toString(),
                        List.of(new Answer(answer1), new Answer(answer2), new Answer(answer3),
                                new Answer(answer4)));

                questions.add(q);
                questionAdapter.notifyItemInserted(questions.size() - 1);
                bottomSheet.dismiss();
            });


        });

        findViewById(R.id.btnSaveQuiz).setOnClickListener(v -> {
            TextInputEditText edTitle = findViewById(R.id.edTitle);
            TextInputEditText edCategory = findViewById(R.id.edCategory);
            TextInputEditText edDescription = findViewById(R.id.edDescription);

            String title = edTitle.getText().toString().trim();
            String category = edCategory.getText().toString().trim();
            String description = edDescription.getText().toString().trim();

            // Validation
            if(!isTextEditValid(title, edTitle, "Title is required")) return;
            if(!isTextEditValid(category, edCategory, "Category is required")) return;

            if(questions.isEmpty()) {
                Toast.makeText(this, "Add at least one question", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate that each question has one correct answer
            for(int i = 0; i < questions.size(); i++) {
                if(questions.get(i).getCorrectAnswerIndex() == -1) {
                    Toast.makeText(this,
                            "Question " + (i + 1) + " has no correct answer selected",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Convert model -> entity
            QuizEntity quizEntity = new QuizEntity();
            quizEntity.title = title;
            quizEntity.category = category;
            quizEntity.description = description;
            quizEntity.questionCount = questions.size();

            Gson gson = new Gson();
            List<QuestionEntity> questionEntities = new ArrayList<>();
            for (Question question : questions) {
                QuestionEntity questionEntity = new QuestionEntity();
                questionEntity.title = question.getTitle();
                questionEntity.answersJson = gson.toJson(question.getAnswers());
                questionEntity.correctAnswerIndex = question.getCorrectAnswerIndex();
                quizEntity.avgTime = quizEntity.questionCount * 60;
                questionEntities.add(questionEntity);
            }

            // Save
            quizRepository.saveQuiz(quizEntity, questionEntities);
            Toast.makeText(this, "Quiz saved!", Toast.LENGTH_SHORT).show();

            // Redirect to main activity
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clear back stack
            startActivity(intent);
            finish();
        });

        // Close btn
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
    }

    private boolean isTextEditValid(String value, TextInputEditText editText , String message) {
        if(value.isEmpty()) {
            editText.setError(message);
            return false;
        }
        return true;
    }
}