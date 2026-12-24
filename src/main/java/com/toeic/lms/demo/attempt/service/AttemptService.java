package com.toeic.lms.demo.attempt.service;

import com.toeic.lms.demo.attempt.dto.AttemptInProgressView;
import com.toeic.lms.demo.attempt.dto.AttemptResultView;
import com.toeic.lms.demo.attempt.dto.AttemptView;
import com.toeic.lms.demo.attempt.dto.SubmitAttemptRequest;
import com.toeic.lms.demo.attempt.entity.Attempt;
import com.toeic.lms.demo.attempt.entity.AttemptAnswer;
import com.toeic.lms.demo.attempt.repository.AttemptAnswerRepository;
import com.toeic.lms.demo.attempt.repository.AttemptRepository;
import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditEntityType;
import com.toeic.lms.demo.audit.service.AuditService;
import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.entity.Student;
import com.toeic.lms.demo.classroom.repository.ClassroomRepository;
import com.toeic.lms.demo.classroom.repository.StudentRepository;
import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.common.error.ConflictException;
import com.toeic.lms.demo.common.error.ErrorResponse.FieldErrorDetail;
import com.toeic.lms.demo.common.error.NotFoundException;
import com.toeic.lms.demo.common.error.ValidationException;
import com.toeic.lms.demo.common.security.AuthPrincipal;
import com.toeic.lms.demo.common.security.Role;
import com.toeic.lms.demo.quiz.dto.QuestionStudentView;
import com.toeic.lms.demo.quiz.entity.Quiz;
import com.toeic.lms.demo.quiz.entity.QuizAssignment;
import com.toeic.lms.demo.quiz.repository.QuizAssignmentRepository;
import com.toeic.lms.demo.quiz.repository.QuizRepository;
import com.toeic.lms.demo.quiz.service.QuestionLoader;
import com.toeic.lms.demo.quiz.service.QuestionWithOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.*;

/**
 * Học sinh làm bài: bắt đầu làm, nộp bài (chấm điểm), xem bài.
 *
 * Luồng:  giáo viên giao quiz cho lớp  ->  học sinh bắt đầu (IN_PROGRESS)  ->  nộp (SUBMITTED, có điểm)
 *
 * Bảo mật đáp án: trước khi nộp, mọi API chỉ trả câu hỏi dạng QuestionStudentView (không có correctIndex).
 */
@Service
@RequiredArgsConstructor
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;
    private final QuizAssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;
    private final StudentRepository studentRepository;
    private final ClassroomRepository classroomRepository;
    private final QuestionLoader questionLoader;
    private final AuditService auditService;
    private final Clock clock;

    // ------------------------------------------------------------------
    // Bắt đầu làm bài
    // ------------------------------------------------------------------

    @Transactional
    public AttemptInProgressView startAttempt(AuthPrincipal student, Long quizId) {
        // 1. Học sinh còn tồn tại (lớp có thể đã bị giáo viên xóa trong khi token còn hạn)
        studentRepository.findById(student.studentId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy học sinh"));

        // 2. Quiz phải đã được giao cho lớp của học sinh. Không thì 404 (giống như quiz không tồn tại).
        QuizAssignment assignment = assignmentRepository.findByQuizIdAndClassroomId(quizId, student.classId())
                .orElseThrow(() -> new NotFoundException("Quiz này chưa được giao cho lớp của bạn"));

        // 3. Không được bắt đầu khi đã quá hạn
        Instant now = clock.instant();
        if (assignment.isOverdue(now)) {
            throw new BusinessRuleException("DUE_DATE_PASSED", "Đã quá hạn làm bài");
        }

        // 4. Mỗi học sinh chỉ làm một lần
        if (attemptRepository.existsByQuizIdAndStudentId(quizId, student.studentId())) {
            throw new ConflictException("Bạn đã làm quiz này rồi");
        }

        // 5. Tạo bài làm. Ràng buộc unique (quiz_id, student_id) chặn trường hợp bấm 2 lần cùng lúc.
        Attempt attempt;
        try {
            attempt = attemptRepository.saveAndFlush(new Attempt(quizId, student.studentId(), now));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Bạn đã làm quiz này rồi");
        }

        return buildInProgressView(attempt);
    }

    // ------------------------------------------------------------------
    // Nộp bài và chấm điểm
    // ------------------------------------------------------------------

    /**
     * Cả việc lưu câu trả lời, tính điểm, đổi trạng thái và ghi nhật ký nằm trong MỘT transaction:
     * lỗi ở bất kỳ bước nào thì không có gì được lưu, học sinh có thể nộp lại.
     */
    @Transactional
    public AttemptResultView submitAttempt(AuthPrincipal student, Long attemptId, SubmitAttemptRequest request) {
        // 1. Chỉ chủ bài làm được nộp. Bài của người khác => 404.
        Attempt attempt = attemptRepository.findByIdAndStudentId(attemptId, student.studentId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy bài làm"));

        // 2. Không nộp 2 lần
        if (attempt.isSubmitted()) {
            throw new ConflictException("Bài này đã được nộp");
        }

        // 3. Kiểm tra câu trả lời: questionId phải thuộc quiz này, không trả lời 2 lần cho một câu
        List<QuestionWithOptions> questions = questionLoader.loadAllOfQuiz(attempt.getQuizId());
        Map<Long, Integer> chosenByQuestion = validateAnswers(request.answers(), questions);

        // 4. Chấm điểm (AttemptGrader chỉ tính toán, không đụng DB)
        AttemptGrader.GradingResult grading = AttemptGrader.grade(questions, chosenByQuestion);

        // 5. Lưu câu trả lời của từng câu, cập nhật điểm và trạng thái
        List<AttemptAnswer> answers = new ArrayList<>();
        for (AttemptGrader.GradedAnswer graded : grading.answers()) {
            answers.add(new AttemptAnswer(attempt.getId(), graded.questionId(), graded.chosenIndex(), graded.correct()));
        }
        attemptAnswerRepository.saveAll(answers);
        attempt.markSubmitted(grading.score(), clock.instant());

        // 6. Ghi nhật ký. Chủ dữ liệu là giáo viên của lớp, dù người thao tác là học sinh.
        Long ownerTeacherId = findTeacherOfStudent(attempt.getStudentId());
        auditService.record(AuditAction.ATTEMPT_SUBMITTED, AuditEntityType.ATTEMPT, attempt.getId(), ownerTeacherId,
                null, Map.of("quizId", attempt.getQuizId(), "studentId", attempt.getStudentId(),
                        "score", grading.score(), "totalQuestions", questions.size()));

        return buildResultView(attempt, questions, grading.answers());
    }

    // ------------------------------------------------------------------
    // Xem bài làm
    // ------------------------------------------------------------------

    /** Học sinh chủ bài, hoặc giáo viên sở hữu lớp của học sinh, được xem. Người khác nhận 404. */
    @Transactional(readOnly = true)
    public AttemptView getAttempt(AuthPrincipal viewer, Long attemptId) {
        // 1. Tìm bài làm theo đúng quyền của người xem
        Optional<Attempt> found = (viewer.role() == Role.STUDENT)
                ? attemptRepository.findByIdAndStudentId(attemptId, viewer.studentId())
                : attemptRepository.findOwnedByTeacher(attemptId, viewer.teacherId());
        Attempt attempt = found.orElseThrow(() -> new NotFoundException("Không tìm thấy bài làm"));

        // 2. Chưa nộp: không có đáp án. Đã nộp: có đáp án đúng và kết quả từng câu.
        if (!attempt.isSubmitted()) {
            return buildInProgressView(attempt);
        }
        List<QuestionWithOptions> questions = questionLoader.loadAllOfQuiz(attempt.getQuizId());
        List<AttemptGrader.GradedAnswer> savedAnswers = attemptAnswerRepository.findByAttemptId(attempt.getId()).stream()
                .map(a -> new AttemptGrader.GradedAnswer(a.getQuestionId(), a.getChosenIndex(), a.isCorrect()))
                .toList();
        return buildResultView(attempt, questions, savedAnswers);
    }

    // ------------------------------------------------------------------
    // Hàm phụ
    // ------------------------------------------------------------------

    /**
     * Đổi danh sách câu trả lời thành map questionId -> chosenIndex, đồng thời kiểm tra:
     * - questionId phải là câu của quiz này (không thì 400)
     * - mỗi câu chỉ trả lời một lần (không thì 400)
     * (chosenIndex 0..3 đã được @Valid kiểm tra ở controller)
     */
    private Map<Long, Integer> validateAnswers(List<SubmitAttemptRequest.Answer> answers,
                                               List<QuestionWithOptions> questions) {
        Set<Long> questionIdsOfQuiz = new HashSet<>();
        for (QuestionWithOptions q : questions) {
            questionIdsOfQuiz.add(q.question().getId());
        }

        Map<Long, Integer> chosenByQuestion = new HashMap<>();
        for (int i = 0; i < answers.size(); i++) {
            SubmitAttemptRequest.Answer answer = answers.get(i);
            String field = "answers[" + i + "].questionId";

            if (!questionIdsOfQuiz.contains(answer.questionId())) {
                throw new ValidationException("Dữ liệu không hợp lệ",
                        List.of(new FieldErrorDetail(field, "câu hỏi không thuộc quiz này")));
            }
            if (chosenByQuestion.containsKey(answer.questionId())) {
                throw new ValidationException("Dữ liệu không hợp lệ",
                        List.of(new FieldErrorDetail(field, "câu hỏi bị trả lời 2 lần")));
            }
            chosenByQuestion.put(answer.questionId(), answer.chosenIndex());
        }
        return chosenByQuestion;
    }

    private Long findTeacherOfStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy học sinh"));
        Classroom classroom = classroomRepository.findById(student.getClassroomId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy lớp"));
        return classroom.getTeacherId();
    }

    private String quizTitle(Long quizId) {
        return quizRepository.findById(quizId).map(Quiz::getTitle).orElse("");
    }

    private AttemptInProgressView buildInProgressView(Attempt attempt) {
        List<QuestionStudentView> questions = questionLoader.loadAllOfQuiz(attempt.getQuizId()).stream()
                .map(QuestionWithOptions::toStudentView) // KHÔNG có correctIndex
                .toList();
        return new AttemptInProgressView(attempt.getId(), attempt.getQuizId(), quizTitle(attempt.getQuizId()),
                attempt.getStatus(), attempt.getStartedAt(), questions);
    }

    private AttemptResultView buildResultView(Attempt attempt, List<QuestionWithOptions> questions,
                                              List<AttemptGrader.GradedAnswer> answers) {
        Map<Long, AttemptGrader.GradedAnswer> answerByQuestion = new HashMap<>();
        for (AttemptGrader.GradedAnswer answer : answers) {
            answerByQuestion.put(answer.questionId(), answer);
        }

        List<AttemptResultView.AnsweredQuestion> answered = new ArrayList<>();
        for (QuestionWithOptions q : questions) {
            AttemptGrader.GradedAnswer answer = answerByQuestion.get(q.question().getId());
            Integer chosenIndex = answer == null ? null : answer.chosenIndex();
            boolean isCorrect = answer != null && answer.correct();
            answered.add(new AttemptResultView.AnsweredQuestion(q.question().getId(), q.question().getPosition(),
                    q.question().getType(), q.question().getPrompt(), q.options(), q.correctIndex(),
                    chosenIndex, isCorrect));
        }

        return new AttemptResultView(attempt.getId(), attempt.getQuizId(), quizTitle(attempt.getQuizId()),
                attempt.getStatus(), attempt.getStartedAt(), attempt.getSubmittedAt(),
                attempt.getScore(), questions.size(), answered);
    }
}
