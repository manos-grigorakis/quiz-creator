package com.mgrigorakis.quizcreator.database.repository;

import android.content.Context;
import android.os.Looper;

import com.mgrigorakis.quizcreator.database.AppDatabase;
import com.mgrigorakis.quizcreator.database.dao.QuestionDao;
import com.mgrigorakis.quizcreator.database.dao.QuizDao;
import com.mgrigorakis.quizcreator.database.entity.QuestionEntity;
import com.mgrigorakis.quizcreator.database.entity.QuizEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import android.os.Handler;

public class QuizRepository {
    private final QuizDao quizDao;
    private final QuestionDao questionDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public QuizRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        quizDao = db.quizDao();
        questionDao = db.questionDao();
    }

    public void saveQuiz(QuizEntity quiz, List<QuestionEntity> questions) {
        executorService.execute(() -> {
            long quizId = quizDao.insertQuiz(quiz);

            for (QuestionEntity question : questions) {
                question.quizId = quizId;
                questionDao.insertQuestion(question);
            }
        });
    }

    public void getQuizById(long quizId, Consumer<QuizEntity> callback) {
        executorService.execute(() -> {
            QuizEntity quiz = quizDao.getQuizById(quizId);
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(quiz));
        });
    }

    public void getAllQuizzes(Consumer<List<QuizEntity>> callback) {
        executorService.execute(() -> {
            List<QuizEntity> quizzes = quizDao.getAllQuizzes();
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(quizzes));
        });
    }

    public void getQuizWithQuestions(long quizId, Consumer<List<QuestionEntity>> callback) {
        executorService.execute(() -> {
            List<QuestionEntity> questions = questionDao.getQuestionByQuizId(quizId);
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(questions));
        });
    }

    public void deleteQuiz(QuizEntity quiz) {
        executorService.execute(() -> quizDao.deleteQuiz(quiz));
    }

    public void seedIfEmpty(Context context) {
        executorService.execute(() -> {
            List<QuizEntity> existing = quizDao.getAllQuizzes();
            if(!existing.isEmpty()) return;

            // Quiz 1
            QuizEntity quizEntity1 = new QuizEntity();
            quizEntity1.title = "World Capitals";
            quizEntity1.category = "Geography";
            quizEntity1.description = "Test your knowledge of world capitals";
            quizEntity1.questionCount = 4;
            quizEntity1.avgTime = quizEntity1.questionCount * 60;

            long quiz1Id = quizDao.insertQuiz(quizEntity1);

            // Quiz 1 Questions
            QuestionEntity questionEntity1 = new QuestionEntity();
            questionEntity1.quizId = quiz1Id;
            questionEntity1.title = "What is the capital of Iceland?";
            questionEntity1.answersJson = "[{\"text\":\"Reykjavik\",\"correct\":false},{\"text\":\"Oslo\",\"correct\":false},{\"text\":\"Helsinki\",\"correct\":false},{\"text\":\"Copenhagen\",\"correct\":false}]";
            questionEntity1.correctAnswerIndex = 0;
            questionDao.insertQuestion(questionEntity1);

            QuestionEntity questionEntity2 = new QuestionEntity();
            questionEntity2.quizId = quiz1Id;
            questionEntity2.title = "What is the capital of Australia?";
            questionEntity2.answersJson = "[{\"text\":\"Sydney\",\"correct\":false},{\"text\":\"Melbourne\",\"correct\":false},{\"text\":\"Canberra\",\"correct\":false},{\"text\":\"Brisbane\",\"correct\":false}]";            questionEntity2.correctAnswerIndex = 0;
            questionDao.insertQuestion(questionEntity2);

            QuestionEntity questionEntity3 = new QuestionEntity();
            questionEntity3.quizId = quiz1Id;
            questionEntity3.title = "What is the capital of Greece?";
            questionEntity3.answersJson = "[{\"text\":\"Sofia\",\"correct\":false},{\"text\":\"Athens\",\"correct\":false},{\"text\":\"Vienna\",\"correct\":false},{\"text\":\"Tirana\",\"correct\":false}]";            questionEntity3.correctAnswerIndex = 1;
            questionDao.insertQuestion(questionEntity3);

            QuestionEntity questionEntity4 = new QuestionEntity();
            questionEntity4.quizId = quiz1Id;
            questionEntity4.title = "What is the capital of Denmark?";
            questionEntity4.answersJson = "[{\"text\":\"Tallinn\",\"correct\":false},{\"text\":\"Paris\",\"correct\":false},{\"text\":\"Madrid\",\"correct\":false},{\"text\":\"Copenhagen\",\"correct\":false}]";            questionEntity4.correctAnswerIndex = 3;
            questionDao.insertQuestion(questionEntity4);

            // Quiz 2
            QuizEntity quizEntity2 = new QuizEntity();
            quizEntity2.title = "Science Basics";
            quizEntity2.category = "Science";
            quizEntity2.description = "Basic science questions for everyone";
            quizEntity2.questionCount = 2;
            quizEntity2.avgTime = quizEntity2.questionCount * 60;

            long quiz2Id = quizDao.insertQuiz(quizEntity2);

            QuestionEntity q2e1 = new QuestionEntity();
            q2e1.quizId = quiz2Id;
            q2e1.title = "What is the chemical symbol for water?";
            q2e1.answersJson = "[{\"text\":\"H2O\",\"correct\":false},{\"text\":\"CO2\",\"correct\":false},{\"text\":\"O2\",\"correct\":false},{\"text\":\"NaCl\",\"correct\":false}]";
            q2e1.correctAnswerIndex = 0;
            questionDao.insertQuestion(q2e1);

            QuestionEntity q2e2 = new QuestionEntity();
            q2e2.quizId = quiz2Id;
            q2e2.title = "How many planets are in our solar system?";
            q2e2.answersJson = "[{\"text\":\"7\",\"correct\":false},{\"text\":\"8\",\"correct\":false},{\"text\":\"9\",\"correct\":false},{\"text\":\"10\",\"correct\":false}]";
            q2e2.correctAnswerIndex = 1;
            questionDao.insertQuestion(q2e2);
        });
    }
}
