package com.secureelearning.platform.service;

import com.secureelearning.platform.dto.ExamCreateRequest;
import com.secureelearning.platform.dto.ExamResponse;
import com.secureelearning.platform.dto.ExamResultResponse;
import com.secureelearning.platform.dto.ExamSubmissionRequest;
import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.Exam;
import com.secureelearning.platform.entity.ExamAnswer;
import com.secureelearning.platform.entity.ExamResult;
import com.secureelearning.platform.entity.Question;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.repository.CourseRepository;
import com.secureelearning.platform.repository.ExamAnswerRepository;
import com.secureelearning.platform.repository.ExamRepository;
import com.secureelearning.platform.repository.ExamResultRepository;
import com.secureelearning.platform.repository.QuestionRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExamService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamResultRepository examResultRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ActivityLogService activityLogService;

    public ExamService(
        CourseRepository courseRepository,
        ExamRepository examRepository,
        QuestionRepository questionRepository,
        ExamResultRepository examResultRepository,
        ExamAnswerRepository examAnswerRepository,
        ActivityLogService activityLogService
    ) {
        this.courseRepository = courseRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.examResultRepository = examResultRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public ExamResponse createExam(Long courseId, ExamCreateRequest request, User actor, HttpServletRequest httpRequest) {
        if (request.questions() == null || request.questions().isEmpty()) {
            throw new IllegalArgumentException("At least one question is required");
        }
        Course course = courseRepository.findById(courseId).orElseThrow();
        Exam exam = new Exam();
        exam.setCourse(course);
        exam.setTitle(request.title());
        exam.setDurationMinutes(request.durationMinutes());
        exam.setPassingMarks(request.passingMarks());
        exam.setRandomizedQuestions(request.randomizedQuestions());
        int totalMarks = request.questions().stream().mapToInt(com.secureelearning.platform.dto.QuestionRequest::marks).sum();
        exam.setTotalMarks(totalMarks);
        Exam savedExam = examRepository.save(exam);

        request.questions().forEach(questionRequest -> {
            Question question = new Question();
            question.setExam(savedExam);
            question.setQuestionText(questionRequest.questionText());
            question.setOptionA(questionRequest.optionA());
            question.setOptionB(questionRequest.optionB());
            question.setOptionC(questionRequest.optionC());
            question.setOptionD(questionRequest.optionD());
            question.setCorrectOption(questionRequest.correctOption().trim().toUpperCase());
            question.setMarks(questionRequest.marks());
            questionRepository.save(question);
        });

        activityLogService.log(actor, "EXAM_CREATE", "Created exam " + savedExam.getTitle(), httpRequest.getRemoteAddr());
        return getExam(savedExam.getId(), true);
    }

    public ExamResponse getExam(Long examId, boolean includeAnswers) {
        Exam exam = examRepository.findById(examId).orElseThrow();
        List<Question> questions = questionRepository.findByExam(exam);
        if (exam.isRandomizedQuestions()) {
            Collections.shuffle(questions);
        }
        return new ExamResponse(
            exam.getId(),
            exam.getTitle(),
            exam.getDurationMinutes(),
            exam.getTotalMarks(),
            exam.getPassingMarks(),
            exam.isRandomizedQuestions(),
            questions.stream().map(question -> new ExamResponse.QuestionView(
                question.getId(),
                question.getQuestionText(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                question.getMarks()
            )).toList()
        );
    }

    @Transactional
    public ExamResultResponse submitExam(ExamSubmissionRequest request, User student, HttpServletRequest httpRequest) {
        if (request.answers() == null) {
            throw new IllegalArgumentException("Exam answers are required");
        }
        Exam exam = examRepository.findById(request.examId()).orElseThrow();
        List<Question> questions = questionRepository.findByExam(exam);
        Map<Long, Question> questionMap = questions.stream().collect(Collectors.toMap(Question::getId, Function.identity()));

        int score = 0;
        int correctAnswers = 0;
        ExamResult result = new ExamResult();
        result.setExam(exam);
        result.setStudent(student);
        result.setSubmittedAt(LocalDateTime.now());
        result.setTotalQuestions(questions.size());
        examResultRepository.save(result);

        for (ExamSubmissionRequest.AnswerSubmission answerSubmission : request.answers()) {
            Question question = questionMap.get(answerSubmission.questionId());
            if (question == null) {
                continue;
            }
            boolean correct = question.getCorrectOption().equalsIgnoreCase(answerSubmission.selectedOption());
            if (correct) {
                score += question.getMarks();
                correctAnswers++;
            }
            ExamAnswer answer = new ExamAnswer();
            answer.setResult(result);
            answer.setQuestion(question);
            answer.setSelectedOption(answerSubmission.selectedOption().toUpperCase());
            answer.setCorrect(correct);
            examAnswerRepository.save(answer);
        }

        result.setScore(score);
        result.setCorrectAnswers(correctAnswers);
        result.setPercentage(exam.getTotalMarks() == 0 ? 0 : (score * 100.0) / exam.getTotalMarks());
        result.setPassed(score >= exam.getPassingMarks());
        examResultRepository.save(result);
        activityLogService.log(student, "EXAM_SUBMIT", "Submitted exam " + exam.getTitle(), httpRequest.getRemoteAddr());
        return toResponse(result);
    }

    public List<ExamResultResponse> resultsForStudent(User student) {
        return examResultRepository.findByStudent(student).stream().map(this::toResponse).toList();
    }

    private ExamResultResponse toResponse(ExamResult result) {
        return new ExamResultResponse(
            result.getId(),
            result.getExam().getTitle(),
            result.getScore(),
            result.getPercentage(),
            result.isPassed(),
            result.getCorrectAnswers(),
            result.getTotalQuestions(),
            result.getSubmittedAt(),
            examAnswerRepository.findByResult(result).stream()
                .map(answer -> {
                    Question question = answer.getQuestion();
                    return new ExamResultResponse.AnswerFeedback(
                        question.getId(),
                        question.getQuestionText(),
                        answer.getSelectedOption(),
                        optionText(question, answer.getSelectedOption()),
                        question.getCorrectOption(),
                        optionText(question, question.getCorrectOption()),
                        answer.isCorrect(),
                        question.getMarks()
                    );
                })
                .toList()
        );
    }

    private String optionText(Question question, String option) {
        return switch (option == null ? "" : option.toUpperCase()) {
            case "A" -> question.getOptionA();
            case "B" -> question.getOptionB();
            case "C" -> question.getOptionC();
            case "D" -> question.getOptionD();
            default -> "Not answered";
        };
    }
}
